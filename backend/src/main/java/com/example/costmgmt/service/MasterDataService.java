package com.example.costmgmt.service;

import com.example.costmgmt.domain.model.CostCode;
import com.example.costmgmt.domain.model.PriceBook;
import com.example.costmgmt.domain.model.PriceItem;
import com.example.costmgmt.domain.model.Resource;
import com.example.costmgmt.dto.CostCodeCreateRequest;
import com.example.costmgmt.dto.PriceBookCreateRequest;
import com.example.costmgmt.dto.PriceItemCreateRequest;
import com.example.costmgmt.dto.ResourceCreateRequest;
import com.example.costmgmt.repository.CostCodeRepository;
import com.example.costmgmt.repository.PriceBookRepository;
import com.example.costmgmt.repository.PriceItemRepository;
import com.example.costmgmt.repository.ResourceRepository;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MasterDataService {
  private final CostCodeRepository costCodeRepository;
  private final ResourceRepository resourceRepository;
  private final PriceBookRepository priceBookRepository;
  private final PriceItemRepository priceItemRepository;

  public MasterDataService(CostCodeRepository costCodeRepository,
                           ResourceRepository resourceRepository,
                           PriceBookRepository priceBookRepository,
                           PriceItemRepository priceItemRepository) {
    this.costCodeRepository = costCodeRepository;
    this.resourceRepository = resourceRepository;
    this.priceBookRepository = priceBookRepository;
    this.priceItemRepository = priceItemRepository;
  }

  public List<CostCode> listCostCodes(UUID orgId) {
    return costCodeRepository.findByOrgId(orgId);
  }

  @Transactional
  public CostCode createCostCode(UUID orgId, CostCodeCreateRequest request) {
    CostCode code = CostCode.builder()
        .orgId(orgId)
        .code(request.code())
        .name(request.name())
        .parentCode(request.parentCode())
        .level(request.level())
        .isEnabled(true)
        .build();
    return costCodeRepository.save(code);
  }

  public Page<Resource> listResources(UUID orgId, String type, String keyword,
                                      int page, int pageSize) {
    Pageable pageable = PageRequest.of(page - 1, pageSize);
    return resourceRepository.search(orgId, type, keyword, pageable);
  }

  public Page<PriceBook> listPriceBooks(UUID orgId, int page, int pageSize) {
    Pageable pageable = PageRequest.of(page - 1, pageSize);
    return priceBookRepository.findByOrgId(orgId, pageable);
  }

  @Transactional
  public Resource createResource(UUID orgId, ResourceCreateRequest request) {
    Resource resource = Resource.builder()
        .orgId(orgId)
        .type(request.type())
        .code(request.code())
        .name(request.name())
        .spec(request.spec())
        .unit(request.unit())
        .isEnabled(true)
        .build();
    return resourceRepository.save(resource);
  }

  @Transactional
  public PriceBook createPriceBook(UUID orgId, PriceBookCreateRequest request) {
    PriceBook book = PriceBook.builder()
        .orgId(orgId)
        .region(request.region())
        .priceMonth(request.priceMonth())
        .source(request.source())
        .currency("CNY")
        .build();
    return priceBookRepository.save(book);
  }

  @Transactional
  public List<PriceItem> createPriceItems(UUID priceBookId,
                                          List<PriceItemCreateRequest> items) {
    if (items == null || items.isEmpty()) {
      return List.of();
    }
    List<UUID> resourceIds = items.stream()
        .map(PriceItemCreateRequest::resourceId)
        .distinct()
        .toList();
    Map<UUID, PriceItem> existing = priceItemRepository
        .findByPriceBookIdAndResourceIdIn(priceBookId, resourceIds)
        .stream()
        .collect(Collectors.toMap(PriceItem::getResourceId, Function.identity(), (a, b) -> a));
    Map<UUID, PriceItem> toSave = new LinkedHashMap<>();
    for (PriceItemCreateRequest item : items) {
      BigDecimal unitPriceExcl = item.unitPriceExclTax();
      BigDecimal taxRate = item.taxRate();
      BigDecimal unitPriceIncl = unitPriceExcl
          .multiply(BigDecimal.ONE.add(taxRate))
          .setScale(2, java.math.RoundingMode.HALF_UP);
      PriceItem entity = existing.get(item.resourceId());
      if (entity == null) {
        entity = PriceItem.builder()
            .priceBookId(priceBookId)
            .resourceId(item.resourceId())
            .build();
      }
      entity.setUnitPriceExclTax(unitPriceExcl);
      entity.setTaxRate(taxRate);
      entity.setUnitPriceInclTax(unitPriceIncl);
      toSave.put(item.resourceId(), entity);
    }
    return priceItemRepository.saveAll(new ArrayList<>(toSave.values()));
  }
}
