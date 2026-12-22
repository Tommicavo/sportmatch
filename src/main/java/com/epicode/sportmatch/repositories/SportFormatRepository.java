package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.SportFormat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SportFormatRepository extends JpaRepository<SportFormat, UUID> {

	Optional<SportFormat> findByIdAndSportId(UUID id, UUID sportId);

	boolean existsBySportIdAndLabelIgnoreCase(UUID sportId, String label);

	boolean existsBySportIdAndLabelIgnoreCaseAndIdNot(UUID sportId, String label, UUID id);
}
