package com.epicode.sportmatch.entities;

import com.epicode.sportmatch.enums.MatchType;
import com.epicode.sportmatch.enums.Team;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("FRIENDLY")
public class FriendlyMatch extends Match {

	protected FriendlyMatch() {
	}

	public FriendlyMatch(Player creator, Pitch pitch, SportFormat format, LocalDateTime dateTime,
			int durationMinutes) {
		super(creator, pitch, format, dateTime, durationMinutes);
	}

	@Override
	public MatchType getType() {
		return MatchType.FRIENDLY;
	}

	@Override
	public boolean canBeJoinedBy(Player player) {
		return true;
	}

	@Override
	protected int calculatePoints(Team team) {
		return 0;
	}
}
