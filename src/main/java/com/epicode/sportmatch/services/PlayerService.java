package com.epicode.sportmatch.services;

import com.epicode.sportmatch.dto.PlayerRankingDto;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.MatchStatus;
import com.epicode.sportmatch.exceptions.BadRequestException;
import com.epicode.sportmatch.projections.PlayerScore;
import com.epicode.sportmatch.repositories.PlayerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlayerService {

	private final PlayerRepository playerRepository;
	private final LocationService locationService;

	public PlayerService(PlayerRepository playerRepository, LocationService locationService) {
		this.playerRepository = playerRepository;
		this.locationService = locationService;
	}

	@Transactional(readOnly = true)
	public List<PlayerRankingDto> findRanking(User user, String sport, Integer radiusKm, int size) {
		if (radiusKm != null && user.getLocation() == null) {
			throw new BadRequestException("Set your location first to find players near you");
		}
		List<PlayerScore> scores = playerRepository.findScores(MatchStatus.COMPLETED, sport.trim().toLowerCase())
				.stream()
				.filter(score -> radiusKm == null || isNearby(score, user.getLocation(), radiusKm))
				.limit(size)
				.toList();
		return assignPositions(scores);
	}

	private boolean isNearby(PlayerScore score, Location location, int radiusKm) {
		return score.getLatitude() != null && locationService.distanceInKm(location.getLatitude(),
				location.getLongitude(), score.getLatitude(), score.getLongitude()) <= radiusKm;
	}

	private List<PlayerRankingDto> assignPositions(List<PlayerScore> scores) {
		List<PlayerRankingDto> ranking = new ArrayList<>();
		int position = 1;
		for (int i = 0; i < scores.size(); i++) {
			if (i > 0 && scores.get(i).getPoints() < scores.get(i - 1).getPoints()) {
				position = i + 1;
			}
			ranking.add(PlayerRankingDto.from(position, scores.get(i)));
		}
		return ranking;
	}
}
