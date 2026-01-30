package com.example.costmgmt.service;

import com.example.costmgmt.common.BusinessException;
import com.example.costmgmt.common.ErrorCode;
import com.example.costmgmt.domain.model.Project;
import com.example.costmgmt.domain.model.Section;
import com.example.costmgmt.dto.ProjectCreateRequest;
import com.example.costmgmt.dto.SectionCreateRequest;
import com.example.costmgmt.repository.ProjectRepository;
import com.example.costmgmt.repository.SectionRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {
  private final ProjectRepository projectRepository;
  private final SectionRepository sectionRepository;

  public ProjectService(ProjectRepository projectRepository, SectionRepository sectionRepository) {
    this.projectRepository = projectRepository;
    this.sectionRepository = sectionRepository;
  }

  public Page<Project> listProjects(UUID orgId, String keyword, int page, int pageSize) {
    Pageable pageable = PageRequest.of(page - 1, pageSize);
    return projectRepository.search(orgId, keyword, pageable);
  }

  public Project getProject(UUID orgId, UUID projectId) {
    Project project = projectRepository.findById(projectId)
        .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "project not found"));
    if (!project.getOrgId().equals(orgId)) {
      throw new BusinessException(ErrorCode.FORBIDDEN, "forbidden");
    }
    return project;
  }

  @Transactional
  public Project createProject(UUID orgId, ProjectCreateRequest request) {
    Project project = Project.builder()
        .orgId(orgId)
        .code(request.code())
        .name(request.name())
        .location(request.location())
        .ownerUnit(request.ownerUnit())
        .contractorUnit(request.contractorUnit())
        .startDate(request.startDate())
        .endDate(request.endDate())
        .status("ACTIVE")
        .build();
    return projectRepository.save(project);
  }

  public List<Section> listSections(UUID projectId) {
    return sectionRepository.findByProjectId(projectId);
  }

  @Transactional
  public Section createSection(UUID projectId, SectionCreateRequest request) {
    Section section = Section.builder()
        .projectId(projectId)
        .code(request.code())
        .name(request.name())
        .status("ACTIVE")
        .build();
    return sectionRepository.save(section);
  }
}
