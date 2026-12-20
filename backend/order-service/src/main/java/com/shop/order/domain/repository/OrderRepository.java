package com.shop.order.domain.repository;

import com.shop.order.domain.entity.OrderEntity;
import com.shop.order.domain.entity.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderRepository extends JpaRepository<OrderEntity, Long>, JpaSpecificationExecutor<OrderEntity> {
    Optional<OrderEntity> findByOrderNo(String orderNo);
    Optional<OrderEntity> findByIdempotencyKey(String idempotencyKey);
    Page<OrderEntity> findAllByUserId(Long userId, Pageable pageable);
    long countByStatusIn(Collection<OrderStatus> statuses);
    @Query("select coalesce(sum(o.total), 0) from OrderEntity o where o.paidAt >= :start and o.paymentStatus = 'PAID'")
    BigDecimal revenueSince(@Param("start") Instant start);
    @Query("select count(distinct o.userId) from OrderEntity o where o.orderNo not like 'SYSREV%'")
    long countDistinctBuyers();

    @Query("select count(o) from OrderEntity o where o.orderNo not like concat(:prefix, '%')")
    long countNonSystemOrders(@Param("prefix") String prefix);

}
