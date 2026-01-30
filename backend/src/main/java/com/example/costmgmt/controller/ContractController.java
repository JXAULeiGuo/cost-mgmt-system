package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.common.PageResponse;
import com.example.costmgmt.domain.model.Contract;
import com.example.costmgmt.domain.model.ContractItem;
import com.example.costmgmt.dto.ContractCreateRequest;
import com.example.costmgmt.dto.ContractItemCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.ContractService;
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
@RequestMapping("/api/contracts")
public class ContractController {
  private final ContractService contractService;

  public ContractController(ContractService contractService) {
    this.contractService = contractService;
  }

  @GetMapping
  public ApiResponse<PageResponse<Contract>> listContracts(
      @RequestParam(name = "projectId", required = false) UUID projectId,
      @RequestParam(name = "sectionId", required = false) UUID sectionId,
      @RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
      @RequestParam(name = "page", defaultValue = "1") int page,
      @RequestParam(name = "pageSize", defaultValue = "20") int pageSize) {
    SecurityUtils.requireUser();
    return ApiResponse.ok(PageResponse.fromPage(
        contractService.listContracts(projectId, sectionId, keyword, page, pageSize)));
  }

  @PostMapping
  public ApiResponse<Contract> createContract(@Valid @RequestBody ContractCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(contractService.createContract(request, user.getUserId()));
  }

  @PostMapping("/{contractId}/items/batch")
  public ApiResponse<List<ContractItem>> addItems(@PathVariable UUID contractId,
                                                  @Valid @RequestBody List<ContractItemCreateRequest> items) {
    return ApiResponse.ok(contractService.createItems(contractId, items));
  }
}
