package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.domain.model.Variation;
import com.example.costmgmt.domain.model.VariationItem;
import com.example.costmgmt.dto.VariationCreateRequest;
import com.example.costmgmt.dto.VariationItemCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.VariationService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/variations")
public class VariationController {
  private final VariationService variationService;

  public VariationController(VariationService variationService) {
    this.variationService = variationService;
  }

  @PostMapping
  public ApiResponse<Variation> create(@Valid @RequestBody VariationCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(variationService.createVariation(request, user.getUserId()));
  }

  @PostMapping("/{variationId}/items")
  public ApiResponse<VariationItem> addItem(@PathVariable UUID variationId,
                                            @Valid @RequestBody VariationItemCreateRequest request) {
    return ApiResponse.ok(variationService.addItem(variationId, request));
  }

  @PostMapping("/{variationId}/recalc")
  public ApiResponse<Variation> recalc(@PathVariable UUID variationId) {
    return ApiResponse.ok(variationService.recalcTotals(variationId));
  }
}
