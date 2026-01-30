package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.ImportJob;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImportJobRepository extends JpaRepository<ImportJob, UUID> {}
