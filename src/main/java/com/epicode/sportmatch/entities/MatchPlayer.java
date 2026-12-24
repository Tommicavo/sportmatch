package com.epicode.sportmatch.entities;

import com.epicode.sportmatch.enums.Team;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "match_players",
		uniqueConstraints = @UniqueConstraint(columnNames = { "match_id", "player_id" }))
public class MatchPlayer {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "match_id", nullable = false)
	private Match match;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "player_id", nullable = false)
	private Player player;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 1)
	private Team team;

	@Column(nullable = false)
	private int points;

	@Column(name = "joined_at", nullable = false, updatable = false)
	private LocalDateTime joinedAt;

	protected MatchPlayer() {
	}

	public MatchPlayer(Match match, Player player, Team team) {
		this.match = match;
		this.player = player;
		this.team = team;
		this.joinedAt = LocalDateTime.now();
	}

	public UUID getId() {
		return id;
	}

	public Match getMatch() {
		return match;
	}

	public Player getPlayer() {
		return player;
	}

	public Team getTeam() {
		return team;
	}

	public int getPoints() {
		return points;
	}

	public void setPoints(int points) {
		this.points = points;
	}

	public LocalDateTime getJoinedAt() {
		return joinedAt;
	}
}
