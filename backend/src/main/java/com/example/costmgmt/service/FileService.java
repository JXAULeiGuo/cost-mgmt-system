package com.example.costmgmt.service;

import com.example.costmgmt.config.StorageProperties;
import com.example.costmgmt.domain.model.BizAttachment;
import com.example.costmgmt.domain.model.FileObject;
import com.example.costmgmt.dto.AttachmentCreateRequest;
import com.example.costmgmt.dto.PresignRequest;
import com.example.costmgmt.dto.PresignResponse;
import com.example.costmgmt.repository.BizAttachmentRepository;
import com.example.costmgmt.repository.FileObjectRepository;
import java.util.Collections;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FileService {
  private final StorageProperties storageProperties;
  private final FileObjectRepository fileRepository;
  private final BizAttachmentRepository attachmentRepository;

  public FileService(StorageProperties storageProperties,
                     FileObjectRepository fileRepository,
                     BizAttachmentRepository attachmentRepository) {
    this.storageProperties = storageProperties;
    this.fileRepository = fileRepository;
    this.attachmentRepository = attachmentRepository;
  }

  @Transactional
  public PresignResponse presign(PresignRequest request, UUID orgId, UUID userId) {
    String objectKey = UUID.randomUUID().toString();
    FileObject file = FileObject.builder()
        .orgId(orgId)
        .bucket(storageProperties.getBucket())
        .objectKey(objectKey)
        .filename(request.filename())
        .sizeBytes(request.size())
        .contentType(request.contentType())
        .createdBy(userId)
        .build();
    FileObject saved = fileRepository.save(file);

    String uploadUrl = storageProperties.getEndpoint() + "/" + storageProperties.getBucket()
        + "/" + objectKey;
    return new PresignResponse(saved.getId(), uploadUrl, Collections.emptyMap());
  }

  @Transactional
  public BizAttachment attach(AttachmentCreateRequest request) {
    BizAttachment attachment = BizAttachment.builder()
        .bizType(request.bizType())
        .bizId(request.bizId())
        .fileId(request.fileId())
        .build();
    return attachmentRepository.save(attachment);
  }
}
