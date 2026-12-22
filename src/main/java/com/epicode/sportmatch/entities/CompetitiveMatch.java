package com.epicode.sportmatch.entities;

import com.epicode.sportmatch.enums.MatchType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("COMPETITIVE")
public class CompetitiveMatch extends Match {

	@Column(name = "minimum_ranking")
	private Integer minimumRanking;

	@Column(name = "points_reward")
	private Integer pointsReward;

	protected CompetitiveMatch() {
	}

	public CompetitiveMatch(Player creator, Pitch pitch, SportFormat format, LocalDateTime dateTime,
			int durationMinutes, int minimumRanking, int pointsReward) {
		super(creator, pitch, format, dateTime, durationMinutes);
		this.minimumRanking = minimumRanking;
		this.pointsReward = pointsReward;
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
	public int getWinnerPoints() {
		return pointsReward;
	}

	public Integer getMinimumRanking() {
		return minimumRanking;
	}

	public Integer getPointsReward() {
		return pointsReward;
	}
}
