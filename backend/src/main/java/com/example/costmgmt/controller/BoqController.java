package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.common.PageResponse;
import com.example.costmgmt.domain.model.BoqItem;
import com.example.costmgmt.domain.model.BoqResourceLine;
import com.example.costmgmt.domain.model.BoqVersion;
import com.example.costmgmt.dto.BoqCompareDTO;
import com.example.costmgmt.dto.BoqItemCreateRequest;
import com.example.costmgmt.dto.BoqResourceLineCreateRequest;
import com.example.costmgmt.dto.BoqVersionCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.BoqService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/boq")
public class BoqController {
  private final BoqService boqService;

  public BoqController(BoqService boqService) {
    this.boqService = boqService;
  }

  @PostMapping("/versions")
  public ApiResponse<BoqVersion> createVersion(@Valid @RequestBody BoqVersionCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(boqService.createVersion(request, user.getUserId()));
  }

  @GetMapping("/versions")
  public ApiResponse<List<BoqVersion>> listVersions(@RequestParam(name = "projectId") UUID projectId,
                                                     @RequestParam(name = "sectionId") UUID sectionId) {
    return ApiResponse.ok(boqService.listVersions(projectId, sectionId));
  }

  @GetMapping("/versions/{versionId}/items")
  public ApiResponse<PageResponse<BoqItem>> listItems(@PathVariable UUID versionId,
                                                      @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
                                                      @RequestParam(name = "page", defaultValue = "1") int page,
                                                      @RequestParam(name = "pageSize", defaultValue = "50") int pageSize) {
    return ApiResponse.ok(PageResponse.fromPage(boqService.listItems(versionId, keyword, page, pageSize)));
  }

  @PostMapping("/versions/{versionId}/items")
  public ApiResponse<BoqItem> createItem(@PathVariable UUID versionId,
                                         @Valid @RequestBody BoqItemCreateRequest request) {
    return ApiResponse.ok(boqService.createItem(versionId, request));
  }

  @PutMapping("/items/{itemId}")
  public ApiResponse<BoqItem> updateItem(@PathVariable UUID itemId,
                                         @Valid @RequestBody BoqItemCreateRequest request) {
    return ApiResponse.ok(boqService.updateItem(itemId, request));
  }

  @PostMapping("/items/{itemId}/resource-lines")
  public ApiResponse<BoqResourceLine> addResourceLine(@PathVariable UUID itemId,
                                                      @Valid @RequestBody BoqResourceLineCreateRequest request) {
    return ApiResponse.ok(boqService.addResourceLine(itemId, request));
  }

  @PostMapping("/versions/{versionId}/recalc")
  public ApiResponse<BoqVersion> recalc(@PathVariable UUID versionId) {
    return ApiResponse.ok(boqService.recalcVersion(versionId));
  }

  @GetMapping("/versions/compare")
  public ApiResponse<BoqCompareDTO> compare(@RequestParam(name = "baseId") UUID baseId,
                                            @RequestParam(name = "targetId") UUID targetId) {
    return ApiResponse.ok(boqService.compare(baseId, targetId));
  }
}
