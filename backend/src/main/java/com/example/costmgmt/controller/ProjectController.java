package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.common.PageResponse;
import com.example.costmgmt.domain.model.Project;
import com.example.costmgmt.domain.model.Section;
import com.example.costmgmt.dto.ProjectCreateRequest;
import com.example.costmgmt.dto.SectionCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.ProjectService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {
  private final ProjectService projectService;

  public ProjectController(ProjectService projectService) {
    this.projectService = projectService;
  }

  @GetMapping
  public ApiResponse<PageResponse<Project>> listProjects(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "pageSize", defaultValue = "20") int pageSize,
      @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword) {
    var user = SecurityUtils.requireUser();
    var result = projectService.listProjects(user.getOrgId(), keyword, page, pageSize);
    return ApiResponse.ok(PageResponse.fromPage(result));
  }

  @PostMapping
  public ApiResponse<Project> createProject(@Valid @RequestBody ProjectCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(projectService.createProject(user.getOrgId(), request));
  }

  @GetMapping("/{projectId}")
  public ApiResponse<Project> getProject(@PathVariable UUID projectId) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(projectService.getProject(user.getOrgId(), projectId));
  }

  @GetMapping("/{projectId}/sections")
  public ApiResponse<List<Section>> listSections(@PathVariable UUID projectId) {
    return ApiResponse.ok(projectService.listSections(projectId));
  }

  @PostMapping("/{projectId}/sections")
  public ApiResponse<Section> createSection(@PathVariable UUID projectId,
                                            @Valid @RequestBody SectionCreateRequest request) {
    return ApiResponse.ok(projectService.createSection(projectId, request));
  }
}
