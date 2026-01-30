package com.example.costmgmt.repository;

import com.example.costmgmt.domain.model.FileObject;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileObjectRepository extends JpaRepository<FileObject, UUID> {}
