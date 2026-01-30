package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.Variation;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VariationRepository extends JpaRepository<Variation, UUID> {}
