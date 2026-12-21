package com.epicode.sportmatch.repositories;

import com.epicode.sportmatch.entities.Role;
import com.epicode.sportmatch.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

	Optional<Role> findByName(RoleName name);

}
