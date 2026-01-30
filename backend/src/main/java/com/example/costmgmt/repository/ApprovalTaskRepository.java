package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.ApprovalTask;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalTaskRepository extends JpaRepository<ApprovalTask, UUID> {
  List<ApprovalTask> findByBizTypeAndBizId(String bizType, UUID bizId);
}
