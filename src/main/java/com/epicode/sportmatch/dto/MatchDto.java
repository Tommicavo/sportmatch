package com.epicode.sportmatch.dto;

import com.epicode.sportmatch.entities.CompetitiveMatch;
import com.epicode.sportmatch.entities.Match;
import com.epicode.sportmatch.enums.MatchStatus;
import com.epicode.sportmatch.enums.MatchType;
import com.epicode.sportmatch.enums.Team;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record MatchDto(
		UUID id,
		MatchType type,
		MatchStatus status,
		Team winningTeam,
		String sport,
		String format,
		LocalDateTime dateTime,
		LocalDateTime endDateTime,
		UUID pitchId,
		String pitch,
		LocationDto location,
		UUID creatorId,
		String creator,
		Integer minimumRanking,
		Integer pointsReward,
		int playersJoined,
		int maxPlayers,
		List<MatchPlayerDto> players) {

	public static MatchDto from(Match match) {
		CompetitiveMatch competitive = match instanceof CompetitiveMatch c ? c : null;
		List<MatchPlayerDto> players = match.getMatchPlayers().stream()
				.map(MatchPlayerDto::from)
				.toList();

		return new MatchDto(
				match.getId(),
				match.getType(),
				match.getStatus(),
				match.getWinningTeam(),
				match.getPitch().getSport().getLabel(),
				match.getFormat().getLabel(),
				match.getDateTime(),
				match.getEndDateTime(),
				match.getPitch().getId(),
				match.getPitch().getName(),
				LocationDto.from(match.getPitch().getLocation()),
				match.getCreator().getId(),
				match.getCreator().getName() + " " + match.getCreator().getSurname(),
				competitive != null ? competitive.getMinimumRanking() : null,
				competitive != null ? competitive.getPointsReward() : null,
				players.size(),
				match.getMaxPlayers(),
				players);
	}
}
