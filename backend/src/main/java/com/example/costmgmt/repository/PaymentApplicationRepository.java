package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.PaymentApplication;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentApplicationRepository extends JpaRepository<PaymentApplication, UUID> {}
