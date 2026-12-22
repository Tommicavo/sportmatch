package com.epicode.sportmatch.restcontrollers;

import com.epicode.sportmatch.dto.PageDto;
import com.epicode.sportmatch.dto.PitchDto;
import com.epicode.sportmatch.dto.SavePitchDto;
import com.epicode.sportmatch.entities.PitchManager;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.services.PitchService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.UUID;

@RestController
@RequestMapping("/pitches")
public class PitchRestController {

	private final PitchService pitchService;

	public PitchRestController(PitchService pitchService) {
		this.pitchService = pitchService;
	}

	@GetMapping
	public ResponseEntity<PageDto<PitchDto>> search(
			@RequestParam(defaultValue = "") String sport,
			@RequestParam(defaultValue = "") String city,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
		return ResponseEntity.ok(pitchService.search(sport, city, page, size));
	}

	@GetMapping("/{pitchId}")
	public ResponseEntity<PitchDto> findById(@PathVariable UUID pitchId) {
		return ResponseEntity.ok(pitchService.findById(pitchId));
	}

	@PostMapping
	@PreAuthorize("hasAuthority('MANAGER')")
	public ResponseEntity<PitchDto> create(@AuthenticationPrincipal PitchManager manager,
			@RequestBody @Validated SavePitchDto dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(pitchService.create(manager, dto));
	}

	@PutMapping("/{pitchId}")
	@PreAuthorize("hasAnyAuthority('MANAGER', 'ADMIN')")
	public ResponseEntity<PitchDto> update(@PathVariable UUID pitchId, @AuthenticationPrincipal User user,
			@RequestBody @Validated SavePitchDto dto) {
		return ResponseEntity.ok(pitchService.update(pitchId, user, dto));
	}

	@DeleteMapping("/{pitchId}")
	@PreAuthorize("hasAnyAuthority('MANAGER', 'ADMIN')")
	public ResponseEntity<Void> delete(@PathVariable UUID pitchId, @AuthenticationPrincipal User user) {
		pitchService.delete(pitchId, user);
		return ResponseEntity.noContent().build();
	}
}
