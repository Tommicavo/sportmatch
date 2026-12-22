package com.epicode.sportmatch.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;

@Entity
@Table(name = "sport_formats", uniqueConstraints = @UniqueConstraint(columnNames = { "sport_id", "label" }))
public class SportFormat {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, length = 20)
	private String label;

	@Column(name = "players_per_team", nullable = false)
	private int playersPerTeam;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "sport_id", nullable = false)
	private Sport sport;

	protected SportFormat() {
	}

	public SportFormat(String label, int playersPerTeam, Sport sport) {
		this.label = label;
		this.playersPerTeam = playersPerTeam;
		this.sport = sport;
	}

	public UUID getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public void setLabel(String label) {
		this.label = label;
	}

	public int getPlayersPerTeam() {
		return playersPerTeam;
	}

	public void setPlayersPerTeam(int playersPerTeam) {
		this.playersPerTeam = playersPerTeam;
	}

	public Sport getSport() {
		return sport;
	}
}
