package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.MatchPlayer;
import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.enums.Team;
import java.util.UUID;

public record MatchPlayerDto(UUID id, String name, String surname, int rankingPoints, Team team,
		int pointsEarned) {

	public static MatchPlayerDto from(MatchPlayer matchPlayer) {
		Player player = matchPlayer.getPlayer();
		return new MatchPlayerDto(player.getId(), player.getName(), player.getSurname(), player.getRankingPoints(),
				matchPlayer.getTeam(), matchPlayer.getPoints());
	}
}
