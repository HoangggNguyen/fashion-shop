package com.shop.order.config;

import com.shop.order.domain.entity.OrderEntity;
import com.shop.order.domain.entity.OrderStatus;
import com.shop.order.domain.repository.OrderRepository;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class RevenueOpeningBalanceSeeder implements ApplicationRunner {
    private static final DateTimeFormatter ORDER_MONTH = DateTimeFormatter.ofPattern("yyyyMM");

    private final OrderRepository orders;

    @Value("${app.revenue-baseline-amount:128000000}")
    private BigDecimal amount;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        YearMonth currentMonth = YearMonth.now(ZoneOffset.UTC);
        String orderNo = "SYSREV" + currentMonth.format(ORDER_MONTH);
        var monthStart = currentMonth.atDay(1).atStartOfDay().toInstant(ZoneOffset.UTC);
        if (orders.findByOrderNo(orderNo).isPresent()) return;

        OrderEntity seedOrder = new OrderEntity();
        seedOrder.setOrderNo(orderNo);
        seedOrder.setUserId(0L);
        seedOrder.setCustomerName("Doanh thu nền (hệ thống)");
        seedOrder.setStatus(OrderStatus.COMPLETED);
        seedOrder.setPaymentStatus("PAID");
        seedOrder.setPaymentMethod("SYSTEM");
        seedOrder.setPaidAt(monthStart);
        seedOrder.setShippingProvince("");
        seedOrder.setShippingDistrict("");
        seedOrder.setShippingWard("");
        seedOrder.setShippingStreet("");
        seedOrder.setSubtotal(amount);
        seedOrder.setTotal(amount);
        seedOrder.setShippingFee(BigDecimal.ZERO);
        seedOrder.setDiscountAmount(BigDecimal.ZERO);
        orders.save(seedOrder);
    }
}
