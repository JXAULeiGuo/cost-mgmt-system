package com.example.costmgmt.domain.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "file_object")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileObject extends BaseEntity {
  private UUID orgId;
  private String bucket;
  private String objectKey;
  private String filename;
  private Long sizeBytes;
  private String contentType;
  private String sha256;
  private UUID createdBy;
}
