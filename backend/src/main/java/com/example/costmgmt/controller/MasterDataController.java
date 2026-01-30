package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.common.PageResponse;
import com.example.costmgmt.domain.model.CostCode;
import com.example.costmgmt.domain.model.PriceBook;
import com.example.costmgmt.domain.model.PriceItem;
import com.example.costmgmt.domain.model.Resource;
import com.example.costmgmt.dto.CostCodeCreateRequest;
import com.example.costmgmt.dto.PriceBookCreateRequest;
import com.example.costmgmt.dto.PriceItemCreateRequest;
import com.example.costmgmt.dto.ResourceCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.MasterDataService;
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
@RequestMapping("/api/master")
public class MasterDataController {
  private final MasterDataService masterDataService;

  public MasterDataController(MasterDataService masterDataService) {
    this.masterDataService = masterDataService;
  }

  @GetMapping("/cost-codes")
  public ApiResponse<List<CostCode>> listCostCodes() {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(masterDataService.listCostCodes(user.getOrgId()));
  }

  @PostMapping("/cost-codes")
  public ApiResponse<CostCode> createCostCode(@Valid @RequestBody CostCodeCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(masterDataService.createCostCode(user.getOrgId(), request));
  }

  @GetMapping("/resources")
  public ApiResponse<PageResponse<Resource>> listResources(
      @RequestParam(name = "type", required = false) String type,
      @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "pageSize", defaultValue = "20") int pageSize) {
    var user = SecurityUtils.requireUser();
    var result = masterDataService.listResources(user.getOrgId(), type, keyword, page, pageSize);
    return ApiResponse.ok(PageResponse.fromPage(result));
  }

  @PostMapping("/resources")
  public ApiResponse<Resource> createResource(@Valid @RequestBody ResourceCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(masterDataService.createResource(user.getOrgId(), request));
  }

  @PostMapping("/price-books")
  public ApiResponse<PriceBook> createPriceBook(@Valid @RequestBody PriceBookCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(masterDataService.createPriceBook(user.getOrgId(), request));
  }

  @GetMapping("/price-books")
  public ApiResponse<PageResponse<PriceBook>> listPriceBooks(
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "pageSize", defaultValue = "20") int pageSize) {
    var user = SecurityUtils.requireUser();
    var result = masterDataService.listPriceBooks(user.getOrgId(), page, pageSize);
    return ApiResponse.ok(PageResponse.fromPage(result));
  }

  @PostMapping("/price-books/{priceBookId}/items/batch")
  public ApiResponse<List<PriceItem>> createPriceItems(
      @PathVariable UUID priceBookId,
      @Valid @RequestBody List<PriceItemCreateRequest> items) {
    return ApiResponse.ok(masterDataService.createPriceItems(priceBookId, items));
  }
}
