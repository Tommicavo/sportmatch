package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.PitchManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface PitchManagerRepository extends JpaRepository<PitchManager, UUID> {
}
