package com.example.costmgmt.controller;

import com.example.costmgmt.common.ApiResponse;
import com.example.costmgmt.domain.model.Measurement;
import com.example.costmgmt.domain.model.MeasurementLine;
import com.example.costmgmt.dto.MeasurementCreateRequest;
import com.example.costmgmt.dto.MeasurementLineCreateRequest;
import com.example.costmgmt.security.SecurityUtils;
import com.example.costmgmt.service.MeasurementService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/measurements")
public class MeasurementController {
  private final MeasurementService measurementService;

  public MeasurementController(MeasurementService measurementService) {
    this.measurementService = measurementService;
  }

  @PostMapping
  public ApiResponse<Measurement> create(@Valid @RequestBody MeasurementCreateRequest request) {
    var user = SecurityUtils.requireUser();
    return ApiResponse.ok(measurementService.createMeasurement(request, user.getUserId()));
  }

  @PostMapping("/{measurementId}/lines")
  public ApiResponse<MeasurementLine> addLine(@PathVariable UUID measurementId,
                                              @Valid @RequestBody MeasurementLineCreateRequest request) {
    return ApiResponse.ok(measurementService.addLine(measurementId, request));
  }

  @PostMapping("/{measurementId}/recalc")
  public ApiResponse<Measurement> recalc(@PathVariable UUID measurementId) {
    return ApiResponse.ok(measurementService.recalcTotals(measurementId));
  }
}
