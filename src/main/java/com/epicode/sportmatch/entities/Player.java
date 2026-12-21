package com.epicode.sportmatch.entities;

import com.epicode.sportmatch.enums.DominantSide;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "players")
public class Player extends User {

	@Column(length = 150)
	private String motto;

	@Enumerated(EnumType.STRING)
	@Column(name = "dominant_hand", length = 10)
	private DominantSide dominantHand;

	@Enumerated(EnumType.STRING)
	@Column(name = "dominant_foot", length = 10)
	private DominantSide dominantFoot;

	@Column(name = "ranking_points", nullable = false)
	private int rankingPoints;

	protected Player() {
	}

	public Player(String email, String password, String name, String surname) {
		super(email, password, name, surname);
		this.rankingPoints = 0;
	}

	public void addRankingPoints(int points) {
		this.rankingPoints += points;
	}

	public String getMotto() {
		return motto;
	}

	public void setMotto(String motto) {
		this.motto = motto;
	}

	public DominantSide getDominantHand() {
		return dominantHand;
	}

	public void setDominantHand(DominantSide dominantHand) {
		this.dominantHand = dominantHand;
	}

	public DominantSide getDominantFoot() {
		return dominantFoot;
	}

	public void setDominantFoot(DominantSide dominantFoot) {
		this.dominantFoot = dominantFoot;
	}

	public int getRankingPoints() {
		return rankingPoints;
	}
}
