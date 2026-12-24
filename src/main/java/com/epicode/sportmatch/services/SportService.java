package com.epicode.sportmatch.services;

import com.epicode.sportmatch.dto.SaveSportDto;
import com.epicode.sportmatch.dto.SaveSportFormatDto;
import com.epicode.sportmatch.dto.SportDto;
import com.epicode.sportmatch.dto.SportFormatDto;
import com.epicode.sportmatch.entities.Sport;
import com.epicode.sportmatch.entities.SportFormat;
import com.epicode.sportmatch.exceptions.ConflictException;
import com.epicode.sportmatch.exceptions.NotFoundException;
import com.epicode.sportmatch.repositories.MatchRepository;
import com.epicode.sportmatch.repositories.SportFormatRepository;
import com.epicode.sportmatch.repositories.SportRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class SportService {

	private final SportRepository sportRepository;
	private final SportFormatRepository sportFormatRepository;
	private final MatchRepository matchRepository;

	public SportService(SportRepository sportRepository, SportFormatRepository sportFormatRepository,
			MatchRepository matchRepository) {
		this.sportRepository = sportRepository;
		this.sportFormatRepository = sportFormatRepository;
		this.matchRepository = matchRepository;
	}

	@Transactional(readOnly = true)
	public List<SportDto> findAll() {
		return sportRepository.findAllWithFormats().stream()
				.map(SportDto::from)
				.toList();
	}

	@Transactional(readOnly = true)
	public SportDto findById(UUID sportId) {
		return SportDto.from(findSport(sportId));
	}

	@Transactional
	public SportDto create(SaveSportDto dto) {
		String label = dto.label().trim();
		if (sportRepository.existsByLabelIgnoreCase(label)) {
			throw new ConflictException("This sport already exists");
		}
		return SportDto.from(sportRepository.save(new Sport(label)));
	}

	@Transactional
	public SportDto update(UUID sportId, SaveSportDto dto) {
		Sport sport = findSport(sportId);
		String label = dto.label().trim();
		if (sportRepository.existsByLabelIgnoreCaseAndIdNot(label, sportId)) {
			throw new ConflictException("This sport already exists");
		}
		sport.setLabel(label);
		return SportDto.from(sport);
	}

	@Transactional
	public void delete(UUID sportId) {
		sportRepository.delete(findSport(sportId));
	}

	@Transactional
	public SportFormatDto createFormat(UUID sportId, SaveSportFormatDto dto) {
		Sport sport = findSport(sportId);
		String label = dto.label().trim();
		if (sportFormatRepository.existsBySportIdAndLabelIgnoreCase(sportId, label)) {
			throw new ConflictException("This sport already has a format with this label");
		}
		SportFormat format = new SportFormat(label, dto.playersPerTeam(), dto.drawAllowed(), sport);
		return SportFormatDto.from(sportFormatRepository.save(format));
	}

	@Transactional
	public SportFormatDto updateFormat(UUID sportId, UUID formatId, SaveSportFormatDto dto) {
		SportFormat format = findFormat(sportId, formatId);
		String label = dto.label().trim();
		if (sportFormatRepository.existsBySportIdAndLabelIgnoreCaseAndIdNot(sportId, label, formatId)) {
			throw new ConflictException("This sport already has a format with this label");
		}
		if (format.getPlayersPerTeam() != dto.playersPerTeam() && matchRepository.existsByFormatId(formatId)) {
			throw new ConflictException("The team size can't change because this format already has matches");
		}
		format.setLabel(label);
		format.setPlayersPerTeam(dto.playersPerTeam());
		format.setDrawAllowed(dto.drawAllowed());
		return SportFormatDto.from(format);
	}

	@Transactional
	public void deleteFormat(UUID sportId, UUID formatId) {
		sportFormatRepository.delete(findFormat(sportId, formatId));
	}

	private Sport findSport(UUID sportId) {
		return sportRepository.findByIdWithFormats(sportId)
				.orElseThrow(() -> new NotFoundException("Sport not found"));
	}

	private SportFormat findFormat(UUID sportId, UUID formatId) {
		return sportFormatRepository.findByIdAndSportId(formatId, sportId)
				.orElseThrow(() -> new NotFoundException("Format not found for this sport"));
	}
}
