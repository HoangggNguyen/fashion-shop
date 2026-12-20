package com.shop.order.domain.repository;

import com.shop.order.domain.entity.OrderItem;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("select i.productName, i.sku, sum(i.quantity), sum(i.lineTotal) from OrderItem i group by i.productName, i.sku order by sum(i.quantity) desc")
    List<Object[]> findTopProducts(Pageable pageable);
}
