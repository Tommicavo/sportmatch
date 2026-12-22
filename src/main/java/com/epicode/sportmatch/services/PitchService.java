package com.epicode.sportmatch.services;

import com.epicode.sportmatch.dto.PageDto;
import com.epicode.sportmatch.dto.PitchDto;
import com.epicode.sportmatch.dto.SavePitchDto;
import com.epicode.sportmatch.entities.Location;
import com.epicode.sportmatch.entities.Pitch;
import com.epicode.sportmatch.entities.PitchManager;
import com.epicode.sportmatch.entities.Sport;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.RoleName;
import com.epicode.sportmatch.exceptions.ConflictException;
import com.epicode.sportmatch.exceptions.NotFoundException;
import com.epicode.sportmatch.repositories.MatchRepository;
import com.epicode.sportmatch.repositories.PitchRepository;
import com.epicode.sportmatch.repositories.SportRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class PitchService {

	private final PitchRepository pitchRepository;
	private final SportRepository sportRepository;
	private final MatchRepository matchRepository;
	private final LocationService locationService;

	public PitchService(PitchRepository pitchRepository, SportRepository sportRepository,
			MatchRepository matchRepository, LocationService locationService) {
		this.pitchRepository = pitchRepository;
		this.sportRepository = sportRepository;
		this.matchRepository = matchRepository;
		this.locationService = locationService;
	}

	@Transactional(readOnly = true)
	public PageDto<PitchDto> search(String sport, String city, int page, int size) {
		return PageDto.from(pitchRepository
				.search(sport.trim().toLowerCase(), city.trim().toLowerCase(), PageRequest.of(page, size))
				.map(PitchDto::from));
	}

	@Transactional(readOnly = true)
	public PitchDto findById(UUID pitchId) {
		return PitchDto.from(findPitch(pitchId));
	}

	public PitchDto create(PitchManager manager, SavePitchDto dto) {
		Sport sport = findSport(dto.sportId());
		Location location = locationService.findOrCreate(dto.city(), dto.address());
		Pitch pitch = new Pitch(dto.name().trim(), manager, location, sport);
		return PitchDto.from(pitchRepository.save(pitch));
	}

	public PitchDto update(UUID pitchId, User user, SavePitchDto dto) {
		Pitch pitch = findPitch(pitchId);
		checkCanEdit(pitch, user);
		Sport sport = findSport(dto.sportId());
		if (!pitch.getSport().getId().equals(sport.getId()) && matchRepository.existsByPitchId(pitchId)) {
			throw new ConflictException("The sport can't change because this pitch already has matches");
		}
		Location location = locationService.findOrCreate(dto.city(), dto.address());
		pitch.setName(dto.name().trim());
		pitch.setSport(sport);
		pitch.setLocation(location);
		pitchRepository.save(pitch);
		return PitchDto.from(pitch);
	}

	@Transactional
	public void delete(UUID pitchId, User user) {
		Pitch pitch = findPitch(pitchId);
		checkCanEdit(pitch, user);
		pitchRepository.delete(pitch);
	}

	private void checkCanEdit(Pitch pitch, User user) {
		boolean isItsManager = pitch.getManager().getId().equals(user.getId());
		if (!isItsManager && !user.hasRole(RoleName.ADMIN)) {
			throw new AccessDeniedException("Only the manager of this pitch or an admin can change it");
		}
	}

	private Pitch findPitch(UUID pitchId) {
		return pitchRepository.findByIdWithDetails(pitchId)
				.orElseThrow(() -> new NotFoundException("Pitch not found"));
	}

	private Sport findSport(UUID sportId) {
		return sportRepository.findById(sportId)
				.orElseThrow(() -> new NotFoundException("Sport not found"));
	}
}
