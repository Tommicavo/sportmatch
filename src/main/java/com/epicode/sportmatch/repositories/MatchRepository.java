package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.Match;
import com.epicode.sportmatch.enums.MatchStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MatchRepository extends JpaRepository<Match, UUID> {

	@Query(value = """
			SELECT m FROM Match m
			JOIN FETCH m.pitch p
			JOIN FETCH p.location
			JOIN FETCH p.sport
			JOIN FETCH m.format
			JOIN FETCH m.creator
			WHERE m.status = :status
			AND m.dateTime > :after
			ORDER BY m.dateTime, m.id
			""", countQuery = """
			SELECT COUNT(m) FROM Match m
			WHERE m.status = :status
			AND m.dateTime > :after
			""")
	Page<Match> findByStatusAfter(MatchStatus status, LocalDateTime after, Pageable pageable);

	@Query("""
			SELECT m FROM Match m
			JOIN FETCH m.pitch p
			JOIN FETCH p.location
			JOIN FETCH p.sport
			JOIN FETCH m.format
			JOIN FETCH m.creator
			LEFT JOIN FETCH m.matchPlayers mp
			LEFT JOIN FETCH mp.player
			WHERE m.id = :id
			ORDER BY mp.joinedAt
			""")
	Optional<Match> findByIdWithDetails(UUID id);

	@Query("""
			SELECT m FROM Match m
			JOIN FETCH m.pitch p
			JOIN FETCH p.location
			JOIN FETCH p.sport s
			JOIN FETCH m.format
			JOIN FETCH m.creator
			WHERE m.status = :status
			AND m.dateTime > :after
			AND (:sport = '' OR LOWER(s.label) = :sport)
			AND NOT EXISTS (
				SELECT mp.id FROM MatchPlayer mp
				WHERE mp.match = m AND mp.player.id = :playerId
			)
			""")
	List<Match> findNotJoined(UUID playerId, MatchStatus status, LocalDateTime after, String sport);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT m FROM Match m WHERE m.id = :id")
	Optional<Match> findByIdForUpdate(UUID id);

	boolean existsByPitchIdAndStatusNotAndDateTimeBeforeAndEndDateTimeAfter(UUID pitchId, MatchStatus status,
			LocalDateTime end, LocalDateTime start);

	boolean existsByPitchIdAndStatusNotAndDateTimeBeforeAndEndDateTimeAfterAndIdNot(UUID pitchId, MatchStatus status,
			LocalDateTime end, LocalDateTime start, UUID id);

	boolean existsByPitchId(UUID pitchId);

	boolean existsByFormatId(UUID formatId);
}
