package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.Player;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface PlayerRepository extends JpaRepository<Player, UUID> {

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query(value = """
			UPDATE players
			SET ranking_points = ranking_points + :points
			WHERE id IN (
				SELECT player_id FROM match_players
				WHERE match_id = :matchId AND team = :team
			)
			""", nativeQuery = true)
	int addPointsToTeam(UUID matchId, String team, int points);
}
