package com.epicode.sportmatch.projections;

import java.util.UUID;

public interface PlayerScore {

	UUID getPlayerId();

	String getName();

	String getSurname();

	Double getLatitude();

	Double getLongitude();

	long getPoints();

	long getMatchesPlayed();
}
