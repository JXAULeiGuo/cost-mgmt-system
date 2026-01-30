package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.AppUser;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser, UUID> {
  Optional<AppUser> findByOrgIdAndUsername(UUID orgId, String username);
}
