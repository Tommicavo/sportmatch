package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.Player;
import com.epicode.sportmatch.enums.MatchStatus;
import com.epicode.sportmatch.projections.PlayerScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface PlayerRepository extends JpaRepository<Player, UUID> {

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query(value = """
			UPDATE players
			SET ranking_points = ranking_points + mp.points
			FROM match_players mp
			WHERE mp.player_id = players.id AND mp.match_id = :matchId
			""", nativeQuery = true)
	void addMatchPoints(UUID matchId);

	@Query("""
			SELECT p.id AS playerId, p.name AS name, p.surname AS surname,
				l.latitude AS latitude, l.longitude AS longitude,
				SUM(mp.points) AS points, COUNT(mp) AS matchesPlayed
			FROM MatchPlayer mp
			JOIN mp.player p
			LEFT JOIN p.location l
			JOIN mp.match m
			JOIN m.format f
			JOIN f.sport s
			WHERE m.status = :status
			AND TYPE(m) = CompetitiveMatch
			AND p.enabled = TRUE
			AND (:sport = '' OR LOWER(s.label) = :sport)
			GROUP BY p.id, p.name, p.surname, l.latitude, l.longitude
			ORDER BY SUM(mp.points) DESC, COUNT(mp), p.surname, p.name
			""")
	List<PlayerScore> findScores(MatchStatus status, String sport);
}
