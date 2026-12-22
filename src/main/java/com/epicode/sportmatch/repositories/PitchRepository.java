package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.Pitch;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PitchRepository extends JpaRepository<Pitch, UUID> {

	@Query(value = """
			SELECT p FROM Pitch p
			JOIN FETCH p.sport s
			JOIN FETCH p.location l
			JOIN FETCH p.manager
			WHERE (:sport = '' OR LOWER(s.label) = :sport)
			AND (:city = '' OR LOWER(l.city) = :city)
			ORDER BY p.name, p.id
			""", countQuery = """
			SELECT COUNT(p) FROM Pitch p
			WHERE (:sport = '' OR LOWER(p.sport.label) = :sport)
			AND (:city = '' OR LOWER(p.location.city) = :city)
			""")
	Page<Pitch> search(String sport, String city, Pageable pageable);

	@Query("SELECT p FROM Pitch p JOIN FETCH p.sport JOIN FETCH p.location JOIN FETCH p.manager WHERE p.id = :id")
	Optional<Pitch> findByIdWithDetails(UUID id);
}
