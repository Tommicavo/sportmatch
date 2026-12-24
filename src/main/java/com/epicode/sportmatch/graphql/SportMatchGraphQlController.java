package com.epicode.sportmatch.graphql;

import com.epicode.sportmatch.dto.MatchDto;
import com.epicode.sportmatch.dto.PlayerRankingDto;
import com.epicode.sportmatch.dto.UserDto;
import com.epicode.sportmatch.entities.User;
import com.epicode.sportmatch.enums.Team;
import com.epicode.sportmatch.services.MatchService;
import com.epicode.sportmatch.services.PlayerService;
import com.epicode.sportmatch.services.UserService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import java.util.List;
import java.util.UUID;

@Controller
public class SportMatchGraphQlController {

	private final UserService userService;
	private final MatchService matchService;
	private final PlayerService playerService;

	public SportMatchGraphQlController(UserService userService, MatchService matchService,
			PlayerService playerService) {
		this.userService = userService;
		this.matchService = matchService;
		this.playerService = playerService;
	}

	@QueryMapping
	public UserDto me(@AuthenticationPrincipal User user) {
		return userService.getProfile(user.getId());
	}

	@QueryMapping
	public MatchDto match(@Argument UUID id) {
		return matchService.findById(id);
	}

	@QueryMapping
	public List<MatchDto> openMatches(@Argument @Min(0) int page, @Argument @Min(1) @Max(50) int size) {
		return matchService.findOpen(page, size).content();
	}

	@QueryMapping
	public List<PlayerRankingDto> ranking(@AuthenticationPrincipal User user, @Argument String sport,
			@Argument @Min(1) @Max(200) Integer radiusKm, @Argument @Min(1) @Max(50) int size) {
		return playerService.findRanking(user, sport, radiusKm, size);
	}

	@MutationMapping
	@PreAuthorize("hasAuthority('PLAYER')")
	public MatchDto joinMatch(@AuthenticationPrincipal User user, @Argument UUID matchId, @Argument Team team) {
		return matchService.join(matchId, user.getId(), team);
	}
}
