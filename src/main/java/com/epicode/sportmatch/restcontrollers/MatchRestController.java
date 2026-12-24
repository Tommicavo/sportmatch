package com.epicode.sportmatch.restcontrollers;

import com.epicode.sportmatch.dto.CreateCompetitiveMatchDto;
import com.epicode.sportmatch.dto.CreateFriendlyMatchDto;
import com.epicode.sportmatch.dto.MatchDto;
import com.epicode.sportmatch.dto.NearbyMatchDto;
import com.epicode.sportmatch.dto.PageDto;
import com.epicode.sportmatch.dto.SubmitResultDto;
import com.epicode.sportmatch.dto.UpdateMatchDto;
import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.Team;
import com.epicode.sportmatch.services.MatchService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/matches")
public class MatchRestController {

	private final MatchService matchService;

	public MatchRestController(MatchService matchService) {
		this.matchService = matchService;
	}

	@GetMapping
	public ResponseEntity<PageDto<MatchDto>> findOpen(
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
		return ResponseEntity.ok(matchService.findOpen(page, size));
	}

	@GetMapping("/nearby")
	@PreAuthorize("hasAuthority('PLAYER')")
	public ResponseEntity<List<NearbyMatchDto>> findNearby(@AuthenticationPrincipal Player player,
			@RequestParam(defaultValue = "") String sport,
			@RequestParam(defaultValue = "20") @Min(1) @Max(200) int radiusKm,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
		return ResponseEntity.ok(matchService.findNearby(player, sport, radiusKm, size));
	}

	@GetMapping("/{matchId}")
	public ResponseEntity<MatchDto> findById(@PathVariable UUID matchId) {
		return ResponseEntity.ok(matchService.findById(matchId));
	}

	@PostMapping("/friendly")
	@PreAuthorize("hasAuthority('PLAYER')")
	public ResponseEntity<MatchDto> createFriendly(@AuthenticationPrincipal User user,
			@RequestBody @Validated CreateFriendlyMatchDto dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createFriendly(user.getId(), dto));
	}

	@PostMapping("/competitive")
	@PreAuthorize("hasAuthority('PLAYER')")
	public ResponseEntity<MatchDto> createCompetitive(@AuthenticationPrincipal User user,
			@RequestBody @Validated CreateCompetitiveMatchDto dto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(matchService.createCompetitive(user.getId(), dto));
	}

	@PutMapping("/{matchId}")
	@PreAuthorize("hasAuthority('PLAYER')")
	public ResponseEntity<MatchDto> update(@PathVariable UUID matchId, @AuthenticationPrincipal User user,
			@RequestBody @Validated UpdateMatchDto dto) {
		return ResponseEntity.ok(matchService.update(matchId, user.getId(), dto));
	}

	@DeleteMapping("/{matchId}")
	public ResponseEntity<Void> cancel(@PathVariable UUID matchId, @AuthenticationPrincipal User user) {
		matchService.cancel(matchId, user);
		return ResponseEntity.noContent().build();
	}

	@PatchMapping("/{matchId}/result")
	@PreAuthorize("hasAuthority('MANAGER')")
	public ResponseEntity<MatchDto> submitResult(@PathVariable UUID matchId, @AuthenticationPrincipal User user,
			@RequestBody @Validated SubmitResultDto dto) {
		return ResponseEntity.ok(matchService.submitResult(matchId, user.getId(), dto));
	}

	@PostMapping("/{matchId}/participants/me")
	@PreAuthorize("hasAuthority('PLAYER')")
	public ResponseEntity<MatchDto> join(@PathVariable UUID matchId, @AuthenticationPrincipal User user,
			@RequestParam(required = false) Team team) {
		return ResponseEntity.status(HttpStatus.CREATED).body(matchService.join(matchId, user.getId(), team));
	}

	@DeleteMapping("/{matchId}/participants/me")
	@PreAuthorize("hasAuthority('PLAYER')")
	public ResponseEntity<Void> leave(@PathVariable UUID matchId, @AuthenticationPrincipal User user) {
		matchService.leave(matchId, user.getId());
		return ResponseEntity.noContent().build();
	}
}
