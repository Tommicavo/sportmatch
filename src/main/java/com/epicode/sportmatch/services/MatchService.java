package com.epicode.sportmatch.services;

import com.epicode.sportmatch.dto.CreateCompetitiveMatchDto;
import com.epicode.sportmatch.dto.CreateFriendlyMatchDto;
import com.epicode.sportmatch.dto.MatchDto;
import com.epicode.sportmatch.dto.NearbyMatchDto;
import com.epicode.sportmatch.dto.PageDto;
import com.epicode.sportmatch.dto.SubmitResultDto;
import com.epicode.sportmatch.dto.UpdateMatchDto;
import com.epicode.sportmatch.entities.CompetitiveMatch;
import com.epicode.sportmatch.entities.FriendlyMatch;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.entities.Match;
import com.epicode.sportmatch.entities.Pitch;
import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.entities.SportFormat;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.MatchStatus;
import com.epicode.sportmatch.enums.RoleName;
import com.epicode.sportmatch.enums.Team;
import com.epicode.sportmatch.exceptions.BadRequestException;
import com.epicode.sportmatch.exceptions.ConflictException;
import com.epicode.sportmatch.exceptions.ForbiddenException;
import com.epicode.sportmatch.exceptions.NotFoundException;
import com.epicode.sportmatch.repositories.MatchRepository;
import com.epicode.sportmatch.repositories.PitchRepository;
import com.epicode.sportmatch.repositories.PlayerRepository;
import com.epicode.sportmatch.repositories.SportFormatRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class MatchService {

	private final MatchRepository matchRepository;
	private final PitchRepository pitchRepository;
	private final SportFormatRepository sportFormatRepository;
	private final PlayerRepository playerRepository;
	private final LocationService locationService;
	private final NotificationService notificationService;

	public MatchService(MatchRepository matchRepository, PitchRepository pitchRepository,
			SportFormatRepository sportFormatRepository, PlayerRepository playerRepository,
			LocationService locationService, NotificationService notificationService) {
		this.matchRepository = matchRepository;
		this.pitchRepository = pitchRepository;
		this.sportFormatRepository = sportFormatRepository;
		this.playerRepository = playerRepository;
		this.locationService = locationService;
		this.notificationService = notificationService;
	}

	@Transactional(readOnly = true)
	public PageDto<MatchDto> findOpen(int page, int size) {
		return PageDto.from(matchRepository
				.findByStatusAfter(MatchStatus.OPEN, LocalDateTime.now(), PageRequest.of(page, size))
				.map(MatchDto::from));
	}

	@Transactional(readOnly = true)
	public MatchDto findById(UUID matchId) {
		return matchRepository.findByIdWithDetails(matchId)
				.map(MatchDto::from)
				.orElseThrow(() -> new NotFoundException("Match not found"));
	}

	@Transactional(readOnly = true)
	public List<NearbyMatchDto> findNearby(Player player, String sport, int radiusKm, int size) {
		if (player.getLocation() == null) {
			throw new BadRequestException("Set your location first to find matches near you");
		}
		List<Match> matches = matchRepository.findNotJoined(player.getId(), MatchStatus.OPEN, LocalDateTime.now(),
				sport.trim().toLowerCase());
		return matches.stream()
				.filter(match -> match.canBeJoinedBy(player))
				.map(match -> new NearbyMatchDto(distanceInKm(player, match), MatchDto.from(match)))
				.filter(nearby -> nearby.distanceKm() <= radiusKm)
				.sorted(Comparator.comparingDouble(NearbyMatchDto::distanceKm))
				.limit(size)
				.toList();
	}

	@Transactional
	public MatchDto createFriendly(UUID playerId, CreateFriendlyMatchDto dto) {
		return create(new FriendlyMatch(findPlayer(playerId), lockPitch(dto.pitchId()), findFormat(dto.formatId()),
				dto.dateTime(), dto.durationMinutes()));
	}

	@Transactional
	public MatchDto createCompetitive(UUID playerId, CreateCompetitiveMatchDto dto) {
		return create(new CompetitiveMatch(findPlayer(playerId), lockPitch(dto.pitchId()), findFormat(dto.formatId()),
				dto.dateTime(), dto.durationMinutes(), dto.minimumRanking()));
	}

	@Transactional
	public MatchDto update(UUID matchId, UUID playerId, UpdateMatchDto dto) {
		Match match = lockMatch(matchId);
		if (!match.isCreatedBy(playerId)) {
			throw new ForbiddenException("Only the creator can change this match");
		}
		checkIsUpcoming(match);
		if (match.getMatchPlayers().size() > 1) {
			throw new ConflictException("The match can't change after other players have joined");
		}

		lockPitch(match.getPitch().getId());
		match.schedule(dto.dateTime(), dto.durationMinutes());
		if (matchRepository.existsByPitchIdAndStatusNotAndDateTimeBeforeAndEndDateTimeAfterAndIdNot(
				match.getPitch().getId(), MatchStatus.CANCELLED, match.getEndDateTime(), match.getDateTime(), matchId)) {
			throw new ConflictException("The pitch is already booked at this time");
		}
		return MatchDto.from(match);
	}

	@Transactional
	public void cancel(UUID matchId, User user) {
		Match match = lockMatch(matchId);
		boolean isPitchManager = match.getPitch().getManager().getId().equals(user.getId());
		if (!match.isCreatedBy(user.getId()) && !isPitchManager && !user.hasRole(RoleName.ADMIN)) {
			throw new ForbiddenException("Only the creator, the pitch manager or an admin can cancel this match");
		}
		if (!match.isActive()) {
			throw new ConflictException("The match is already completed or cancelled");
		}
		match.cancel();
		notificationService.notifyMatchCancelled(match);
	}

	@Transactional
	public MatchDto join(UUID matchId, UUID playerId, Team requestedTeam) {
		Match match = lockMatch(matchId);
		checkIsUpcoming(match);
		if (match.hasPlayer(playerId)) {
			throw new ConflictException("You already joined this match");
		}
		if (match.getStatus() == MatchStatus.FULL) {
			throw new ConflictException("The match is full");
		}

		Player player = findPlayer(playerId);
		checkCanJoin(match, player);

		Team team = requestedTeam != null ? requestedTeam : smallestTeam(match);
		if (match.countPlayers(team) >= match.getFormat().getPlayersPerTeam()) {
			throw new ConflictException("Team " + team + " is full");
		}
		match.addPlayer(player, team);
		if (match.getStatus() == MatchStatus.FULL) {
			notificationService.notifyMatchFull(match);
		}
		return MatchDto.from(match);
	}

	@Transactional
	public void leave(UUID matchId, UUID playerId) {
		Match match = lockMatch(matchId);
		checkIsUpcoming(match);
		if (!match.hasPlayer(playerId)) {
			throw new ConflictException("You haven't joined this match");
		}
		if (match.isCreatedBy(playerId)) {
			throw new ConflictException("The creator can't leave the match, but can cancel it");
		}
		match.removePlayer(playerId);
	}

	@Transactional
	public MatchDto submitResult(UUID matchId, UUID managerId, SubmitResultDto dto) {
		Match match = lockMatch(matchId);
		if (!match.getPitch().getManager().getId().equals(managerId)) {
			throw new ForbiddenException("Only the manager of the pitch can submit the result");
		}
		if (match.getStatus() != MatchStatus.FULL) {
			throw new ConflictException("The result can be submitted only once, and only for a full match");
		}
		if (dto.scoreA().equals(dto.scoreB()) && !match.getFormat().isDrawAllowed()) {
			throw new BadRequestException("This format doesn't allow draws");
		}
		match.complete(dto.scoreA(), dto.scoreB());
		playerRepository.addMatchPoints(matchId);
		return findById(matchId);
	}

	private MatchDto create(Match match) {
		Pitch pitch = match.getPitch();
		if (!match.getFormat().getSport().getId().equals(pitch.getSport().getId())) {
			throw new BadRequestException("This format doesn't belong to the sport of the pitch");
		}
		checkCanJoin(match, match.getCreator());
		if (matchRepository.existsByPitchIdAndStatusNotAndDateTimeBeforeAndEndDateTimeAfter(
				pitch.getId(), MatchStatus.CANCELLED, match.getEndDateTime(), match.getDateTime())) {
			throw new ConflictException("The pitch is already booked at this time");
		}
		match.addPlayer(match.getCreator(), Team.A);
		return MatchDto.from(matchRepository.save(match));
	}

	private double distanceInKm(Player player, Match match) {
		Location from = player.getLocation();
		Location to = match.getPitch().getLocation();
		double distance = locationService.distanceInKm(from.getLatitude(), from.getLongitude(),
				to.getLatitude(), to.getLongitude());
		return Math.round(distance * 100) / 100.0;
	}

	private void checkCanJoin(Match match, Player player) {
		if (!match.canBeJoinedBy(player)) {
			throw new ForbiddenException("You don't have enough ranking points for this match");
		}
	}

	private void checkIsUpcoming(Match match) {
		if (!match.isActive() || !match.getDateTime().isAfter(LocalDateTime.now())) {
			throw new ConflictException("The match is already started, completed or cancelled");
		}
	}

	private Team smallestTeam(Match match) {
		return match.countPlayers(Team.A) <= match.countPlayers(Team.B) ? Team.A : Team.B;
	}

	private Match lockMatch(UUID matchId) {
		return matchRepository.findByIdForUpdate(matchId)
				.orElseThrow(() -> new NotFoundException("Match not found"));
	}

	private Pitch lockPitch(UUID pitchId) {
		return pitchRepository.findByIdForUpdate(pitchId)
				.orElseThrow(() -> new NotFoundException("Pitch not found"));
	}

	private SportFormat findFormat(UUID formatId) {
		return sportFormatRepository.findById(formatId)
				.orElseThrow(() -> new NotFoundException("Format not found"));
	}

	private Player findPlayer(UUID playerId) {
		return playerRepository.findById(playerId)
				.orElseThrow(() -> new NotFoundException("Player not found"));
	}
}
