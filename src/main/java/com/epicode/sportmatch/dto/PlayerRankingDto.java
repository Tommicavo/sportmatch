package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.projections.PlayerScore;
import java.util.UUID;

public record PlayerRankingDto(
		int position,
		UUID playerId,
		String name,
		String surname,
		long points,
		long matchesPlayed) {

	public static PlayerRankingDto from(int position, PlayerScore score) {
		return new PlayerRankingDto(position, score.getPlayerId(), score.getName(), score.getSurname(),
				score.getPoints(), score.getMatchesPlayed());
	}
}
