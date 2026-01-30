package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.BizAttachment;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BizAttachmentRepository extends JpaRepository<BizAttachment, UUID> {}
