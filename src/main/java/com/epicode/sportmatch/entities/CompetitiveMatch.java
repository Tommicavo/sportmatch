package com.epicode.sportmatch.entities;

import com.epicode.sportmatch.enums.MatchType;
import com.epicode.sportmatch.enums.Team;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("COMPETITIVE")
public class CompetitiveMatch extends Match {

	private static final int WIN_POINTS = 2;
	private static final int DRAW_POINTS = 1;

	@Column(name = "minimum_ranking")
	private Integer minimumRanking;

	protected CompetitiveMatch() {
	}

	public CompetitiveMatch(Player creator, Pitch pitch, SportFormat format, LocalDateTime dateTime,
			int durationMinutes, int minimumRanking) {
		super(creator, pitch, format, dateTime, durationMinutes);
		this.minimumRanking = minimumRanking;
	}

	@Override
	public MatchType getType() {
		return MatchType.COMPETITIVE;
	}

	@Override
	public boolean canBeJoinedBy(Player player) {
		return player.getRankingPoints() >= minimumRanking;
	}

	@Override
	protected int calculatePoints(Team team) {
		Team winner = getWinningTeam();
		if (winner == null) {
			return DRAW_POINTS;
		}
		return team == winner ? WIN_POINTS : 0;
	}

	public Integer getMinimumRanking() {
		return minimumRanking;
	}
}
