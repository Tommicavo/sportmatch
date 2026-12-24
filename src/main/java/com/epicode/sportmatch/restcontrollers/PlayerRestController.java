package com.epicode.sportmatch.restcontrollers;

import com.epicode.sportmatch.dto.PlayerRankingDto;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.services.PlayerService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/players")
public class PlayerRestController {

	private final PlayerService playerService;

	public PlayerRestController(PlayerService playerService) {
		this.playerService = playerService;
	}

	@GetMapping("/ranking")
	public ResponseEntity<List<PlayerRankingDto>> findRanking(@AuthenticationPrincipal User user,
			@RequestParam(defaultValue = "") String sport,
			@RequestParam(required = false) @Min(1) @Max(200) Integer radiusKm,
			@RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
		return ResponseEntity.ok(playerService.findRanking(user, sport, radiusKm, size));
	}
}
