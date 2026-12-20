package com.shop.inventory.service.impl;

import com.shop.common.api.PageResponse;
import com.shop.common.exception.ConflictException;
import com.shop.common.exception.NotFoundException;
import com.shop.inventory.domain.entity.MovementType;
import com.shop.inventory.domain.entity.Stock;
import com.shop.inventory.domain.entity.StockMovement;
import com.shop.inventory.domain.repository.StockMovementRepository;
import com.shop.inventory.domain.repository.StockRepository;
import com.shop.inventory.dto.CreateStockRequest;
import com.shop.inventory.dto.StockAdjustmentRequest;
import com.shop.inventory.dto.StockMovementResponse;
import com.shop.inventory.dto.StockResponse;
import com.shop.inventory.mapper.StockMapper;
import com.shop.inventory.service.StockService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {
    private static final int LOW_STOCK_THRESHOLD = 5;
    private static final int MAX_PAGE_SIZE = 100;

    private final StockRepository stocks;
    private final StockMovementRepository movements;
    private final StockMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StockResponse> list(String sku, boolean lowStock, int page, int size) {
        Specification<Stock> specification = (root, criteria, builder) -> builder.conjunction();
        if (StringUtils.hasText(sku)) {
            String query = sku.trim().toLowerCase();
            specification = specification.and((root, criteria, builder) -> builder.like(builder.lower(root.get("sku")), "%" + query + "%"));
        }
        if (lowStock) {
            specification = specification.and((root, criteria, builder) -> builder.lessThan(
                builder.diff(root.<Integer>get("quantity"), root.<Integer>get("reserved")), LOW_STOCK_THRESHOLD + 1));
        }
        var result = stocks.findAll(specification, PageRequest.of(Math.max(0, page), clampSize(size),
            Sort.by(Sort.Direction.DESC, "updatedAt")));
        return PageResponse.from(result.map(mapper::toResponse));
    }

    @Override
    @Transactional
    public StockResponse adjust(Long variantId, StockAdjustmentRequest request) {
        Stock stock = stocks.findByVariantId(variantId).orElseThrow(() -> new NotFoundException("Stock not found"));
        if (request.quantity() < stock.getReserved()) throw new ConflictException("Quantity cannot be below reserved stock");
        int difference = request.quantity() - stock.getQuantity();
        stock.setQuantity(request.quantity());
        if (difference != 0) movements.save(createMovement(variantId, MovementType.ADJUST, Math.abs(difference), request.note()));
        return mapper.toResponse(stocks.save(stock));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockMovementResponse> movements(Long variantId) {
        if (stocks.findByVariantId(variantId).isEmpty()) throw new NotFoundException("Stock not found");
        return movements.findTop100ByVariantIdOrderByCreatedAtDesc(variantId).stream().map(mapper::toMovementResponse).toList();
    }

    @Override
    @Transactional
    public StockResponse create(CreateStockRequest request) {
        return stocks.findByVariantId(request.variantId()).map(existing -> {
            if (!existing.getSku().equalsIgnoreCase(request.sku())) throw new ConflictException("Variant already has a different SKU");
            return mapper.toResponse(existing);
        }).orElseGet(() -> createNewStock(request));
    }

    private StockResponse createNewStock(CreateStockRequest request) {
        Stock stock = new Stock();
        stock.setVariantId(request.variantId());
        stock.setSku(request.sku().trim());
        stock.setProductName(request.name().trim());
        stock.setQuantity(request.quantity());
        stock.setReserved(0);
        Stock saved = stocks.save(stock);
        if (request.quantity() > 0) movements.save(createMovement(request.variantId(), MovementType.IN, request.quantity(), "Initial stock"));
        return mapper.toResponse(saved);
    }

    private StockMovement createMovement(Long variantId, MovementType type, int quantity, String note) {
        StockMovement movement = new StockMovement();
        movement.setVariantId(variantId);
        movement.setType(type);
        movement.setQuantity(quantity);
        movement.setNote(note.trim());
        return movement;
    }

    private int clampSize(int size) { return Math.min(Math.max(size, 1), MAX_PAGE_SIZE); }
}
