package com.shop.order.service.impl;

import com.shop.common.api.PageResponse;
import com.shop.common.exception.BusinessException;
import com.shop.common.exception.ConflictException;
import com.shop.common.exception.ErrorCode;
import com.shop.common.exception.NotFoundException;
import com.shop.common.security.UserContext;
import com.shop.order.domain.entity.OrderEntity;
import com.shop.order.domain.entity.OrderStatus;
import com.shop.order.domain.entity.OrderStatusHistory;
import com.shop.order.domain.repository.OrderItemRepository;
import com.shop.order.domain.repository.OrderRepository;
import com.shop.order.domain.repository.OrderSpecifications;
import com.shop.order.domain.repository.OrderStatusHistoryRepository;
import com.shop.order.dto.AdminStatsResponse;
import com.shop.order.dto.OrderListItemResponse;
import com.shop.order.dto.OrderCreateRequest;
import com.shop.order.dto.OrderStatusChangeRequest;
import com.shop.order.dto.TopProductResponse;
import com.shop.order.mapper.OrderMapper;
import com.shop.order.service.AdminOrderService;
import com.shop.order.service.CatalogPricingClient;
import com.shop.order.service.CouponPricingClient;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminOrderServiceImpl implements AdminOrderService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final List<OrderStatus> PENDING_STATUSES = List.of(OrderStatus.PENDING, OrderStatus.PENDING_PAYMENT);

    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final OrderStatusHistoryRepository history;
    private final OrderMapper mapper;
    private final CatalogPricingClient catalog;
    private final CouponPricingClient couponPricing;

    @Override
    @Transactional
    public OrderListItemResponse createOrder(Long userId, String idempotencyKey, OrderCreateRequest request) {
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = orders.findByIdempotencyKey(idempotencyKey);
            if (existing.isPresent()) {
                if (!existing.get().getUserId().equals(userId)) throw new ConflictException("Idempotency key already used");
                return mapper.toListItem(existing.get());
            }
        }
        var order = new OrderEntity();
        var address = request.address();
        order.setUserId(userId);
        order.setOrderNo("EL" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        order.setIdempotencyKey(idempotencyKey == null || idempotencyKey.isBlank() ? null : idempotencyKey);
        order.setCustomerName(address.receiverName().trim());
        order.setCustomerPhone(address.phone().trim());
        order.setShippingProvince(address.province().trim()); order.setShippingDistrict(address.district().trim());
        order.setShippingWard(address.ward().trim()); order.setShippingStreet(address.street().trim());
        order.setStatus(request.paymentMethod() == OrderCreateRequest.PaymentMethod.COD ? OrderStatus.PENDING : OrderStatus.PENDING_PAYMENT);
        order.setPaymentStatus("UNPAID");
        order.setPaymentMethod(request.paymentMethod().name());
        var orderItems = new java.util.ArrayList<com.shop.order.domain.entity.OrderItem>();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (var line : request.items()) {
            var product = catalog.getActiveProduct(line.productSlug());
            BigDecimal unitPrice = product.salePrice() != null ? product.salePrice() : product.basePrice();
            if (unitPrice == null || unitPrice.signum() <= 0) throw new BusinessException(ErrorCode.ITEM_UNAVAILABLE, "Sản phẩm không có giá hợp lệ.");
            var item = new com.shop.order.domain.entity.OrderItem();
            item.setProductId(product.id()); item.setProductName(product.name()); item.setQuantity(line.quantity());
            item.setUnitPrice(unitPrice); item.setLineTotal(unitPrice.multiply(BigDecimal.valueOf(line.quantity())));
            item.setOrder(order); orderItems.add(item); subtotal = subtotal.add(item.getLineTotal());
        }
        BigDecimal shippingFee = BigDecimal.valueOf(30000);
        BigDecimal discount = request.couponCode() == null || request.couponCode().isBlank()
            ? BigDecimal.ZERO : couponPricing.discount(request.couponCode().trim(), subtotal, shippingFee);
        discount = discount.min(subtotal);
        BigDecimal total = subtotal.add(shippingFee).subtract(discount);
        order.setSubtotal(subtotal); order.setShippingFee(shippingFee); order.setDiscountAmount(discount);
        order.setCouponCode(request.couponCode() == null || request.couponCode().isBlank() ? null : request.couponCode().trim().toUpperCase());
        order.setTotal(total);
        orders.save(order);
        items.saveAll(orderItems);
        var initialStatus = new OrderStatusHistory(); initialStatus.setOrder(order); initialStatus.setFromStatus(null);
        initialStatus.setToStatus(order.getStatus().name()); initialStatus.setActorId(userId); initialStatus.setNote("Order placed by customer"); history.save(initialStatus);
        return mapper.toListItem(order);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderListItemResponse> customerOrders(Long userId, int page, int size) {
        return PageResponse.from(orders.findAllByUserId(userId, PageRequest.of(Math.max(0, page), clampSize(size),
            Sort.by(Sort.Direction.DESC, "createdAt"))).map(mapper::toListItem));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderListItemResponse> list(OrderStatus status, LocalDate from, LocalDate to,
                                                     String query, int page, int size) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR, "from must be on or before to");
        }
        var specification = OrderSpecifications.adminSearch(status,
            from == null ? null : from.atStartOfDay().toInstant(ZoneOffset.UTC),
            to == null ? null : to.plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC), query);
        var result = orders.findAll(specification, PageRequest.of(Math.max(0, page), clampSize(size),
            Sort.by(Sort.Direction.DESC, "createdAt")));
        return PageResponse.from(result.map(mapper::toListItem));
    }

    @Override
    @Transactional
    public OrderListItemResponse changeStatus(String orderNo, OrderStatusChangeRequest request) {
        OrderEntity order = orders.findByOrderNo(orderNo).orElseThrow(() -> new NotFoundException("Order not found"));
        OrderStatus previous = order.getStatus();
        if (previous == request.status()) return mapper.toListItem(order);
        if (!previous.canTransitionTo(request.status())) throw new ConflictException("Order cannot transition from " + previous + " to " + request.status());
        order.setStatus(request.status());
        if (request.status() == OrderStatus.DELIVERED && "COD".equals(order.getPaymentMethod())) {
            order.setPaymentStatus("PAID");
            order.setPaidAt(java.time.Instant.now());
        }
        orders.save(order);
        OrderStatusHistory event = new OrderStatusHistory();
        event.setOrder(order);
        event.setFromStatus(previous.name());
        event.setToStatus(request.status().name());
        event.setActorId(UserContext.requireUserId());
        event.setNote(request.note());
        history.save(event);
        return mapper.toListItem(order);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminStatsResponse stats() {
        var monthStart = YearMonth.now(ZoneOffset.UTC).atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        List<TopProductResponse> topProducts = items.findTopProducts(PageRequest.of(0, 10)).stream()
            .map(row -> new TopProductResponse((String) row[0], (String) row[1], ((Number) row[2]).longValue(), (BigDecimal) row[3])).toList();
        BigDecimal revenue = orders.revenueSince(monthStart);
        return new AdminStatsResponse(revenue == null ? BigDecimal.ZERO : revenue, orders.countNonSystemOrders("SYSREV"),
            orders.countByStatusIn(PENDING_STATUSES), orders.countDistinctBuyers(), topProducts);
    }

    private int clampSize(int size) { return Math.min(Math.max(size, 1), MAX_PAGE_SIZE); }
}
