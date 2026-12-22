package com.epicode.sportmatch.restcontrollers;

import com.epicode.sportmatch.dto.SaveSportDto;
import com.epicode.sportmatch.dto.SaveSportFormatDto;
import com.epicode.sportmatch.dto.SportDto;
import com.epicode.sportmatch.dto.SportFormatDto;
import com.epicode.sportmatch.services.SportService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/sports")
public class SportRestController {

	private final SportService sportService;

	public SportRestController(SportService sportService) {
		this.sportService = sportService;
	}

	@GetMapping
	public ResponseEntity<List<SportDto>> findAll() {
		return ResponseEntity.ok(sportService.findAll());
	}

	@GetMapping("/{sportId}")
	public ResponseEntity<SportDto> findById(@PathVariable UUID sportId) {
		return ResponseEntity.ok(sportService.findById(sportId));
	}

	@PostMapping
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<SportDto> create(@RequestBody @Validated SaveSportDto dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(sportService.create(dto));
	}

	@PutMapping("/{sportId}")
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<SportDto> update(@PathVariable UUID sportId, @RequestBody @Validated SaveSportDto dto) {
		return ResponseEntity.ok(sportService.update(sportId, dto));
	}

	@DeleteMapping("/{sportId}")
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable UUID sportId) {
		sportService.delete(sportId);
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{sportId}/formats")
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<SportFormatDto> createFormat(@PathVariable UUID sportId,
			@RequestBody @Validated SaveSportFormatDto dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(sportService.createFormat(sportId, dto));
	}

	@PutMapping("/{sportId}/formats/{formatId}")
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<SportFormatDto> updateFormat(@PathVariable UUID sportId, @PathVariable UUID formatId,
			@RequestBody @Validated SaveSportFormatDto dto) {
		return ResponseEntity.ok(sportService.updateFormat(sportId, formatId, dto));
	}

	@DeleteMapping("/{sportId}/formats/{formatId}")
	@PreAuthorize("hasAuthority('ADMIN')")
	public ResponseEntity<Void> deleteFormat(@PathVariable UUID sportId, @PathVariable UUID formatId) {
		sportService.deleteFormat(sportId, formatId);
		return ResponseEntity.noContent().build();
	}
}
