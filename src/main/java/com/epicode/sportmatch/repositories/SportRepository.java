package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.Sport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SportRepository extends JpaRepository<Sport, UUID> {

	@Query("SELECT s FROM Sport s LEFT JOIN FETCH s.formats f ORDER BY s.label, f.playersPerTeam")
	List<Sport> findAllWithFormats();

	@Query("SELECT s FROM Sport s LEFT JOIN FETCH s.formats f WHERE s.id = :id ORDER BY f.playersPerTeam")
	Optional<Sport> findByIdWithFormats(UUID id);

	boolean existsByLabelIgnoreCase(String label);

	boolean existsByLabelIgnoreCaseAndIdNot(String label, UUID id);
}
