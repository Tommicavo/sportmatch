package com.epicode.sportmatch.entities;

import com.epicode.sportmatch.enums.MatchStatus;
import com.epicode.sportmatch.enums.MatchType;
import com.epicode.sportmatch.enums.Team;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "matches")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "match_type")
public abstract class Match {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(name = "date_time", nullable = false)
	private LocalDateTime dateTime;

	@Column(name = "end_date_time", nullable = false)
	private LocalDateTime endDateTime;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private MatchStatus status;

	@Column(name = "score_a")
	private Integer scoreA;

	@Column(name = "score_b")
	private Integer scoreB;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "creator_id", nullable = false)
	private Player creator;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "pitch_id", nullable = false)
	private Pitch pitch;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "format_id", nullable = false)
	private SportFormat format;

	@OneToMany(mappedBy = "match", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<MatchPlayer> matchPlayers = new ArrayList<>();

	protected Match() {
	}

	protected Match(Player creator, Pitch pitch, SportFormat format, LocalDateTime dateTime, int durationMinutes) {
		this.creator = creator;
		this.pitch = pitch;
		this.format = format;
		this.status = MatchStatus.OPEN;
		schedule(dateTime, durationMinutes);
	}

	public abstract MatchType getType();

	public abstract boolean canBeJoinedBy(Player player);

	protected abstract int calculatePoints(Team team);

	public void schedule(LocalDateTime dateTime, int durationMinutes) {
		this.dateTime = dateTime;
		this.endDateTime = dateTime.plusMinutes(durationMinutes);
	}

	public void addPlayer(Player player, Team team) {
		matchPlayers.add(new MatchPlayer(this, player, team));
		if (matchPlayers.size() == getMaxPlayers()) {
			status = MatchStatus.FULL;
		}
	}

	public void removePlayer(UUID playerId) {
		matchPlayers.removeIf(matchPlayer -> matchPlayer.getPlayer().getId().equals(playerId));
		status = MatchStatus.OPEN;
	}

	public void cancel() {
		status = MatchStatus.CANCELLED;
	}

	public void complete(int scoreA, int scoreB) {
		this.scoreA = scoreA;
		this.scoreB = scoreB;
		this.status = MatchStatus.COMPLETED;
		matchPlayers.forEach(matchPlayer -> matchPlayer.setPoints(calculatePoints(matchPlayer.getTeam())));
	}

	public boolean hasPlayer(UUID playerId) {
		return matchPlayers.stream()
				.anyMatch(matchPlayer -> matchPlayer.getPlayer().getId().equals(playerId));
	}

	public boolean isCreatedBy(UUID playerId) {
		return creator.getId().equals(playerId);
	}

	public boolean isActive() {
		return status == MatchStatus.OPEN || status == MatchStatus.FULL;
	}

	public int countPlayers(Team team) {
		return (int) matchPlayers.stream()
				.filter(matchPlayer -> matchPlayer.getTeam() == team)
				.count();
	}

	public int getMaxPlayers() {
		return format.getPlayersPerTeam() * 2;
	}

	public UUID getId() {
		return id;
	}

	public LocalDateTime getDateTime() {
		return dateTime;
	}

	public LocalDateTime getEndDateTime() {
		return endDateTime;
	}

	public MatchStatus getStatus() {
		return status;
	}

	public Integer getScoreA() {
		return scoreA;
	}

	public Integer getScoreB() {
		return scoreB;
	}

	public Team getWinningTeam() {
		if (scoreA == null || scoreA.equals(scoreB)) {
			return null;
		}
		return scoreA > scoreB ? Team.A : Team.B;
	}

	public Player getCreator() {
		return creator;
	}

	public Pitch getPitch() {
		return pitch;
	}

	public SportFormat getFormat() {
		return format;
	}

	public List<MatchPlayer> getMatchPlayers() {
		return matchPlayers;
	}
}
