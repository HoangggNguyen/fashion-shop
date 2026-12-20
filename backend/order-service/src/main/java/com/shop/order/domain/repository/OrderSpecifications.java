package com.shop.order.domain.repository;

import com.shop.order.domain.entity.OrderEntity;
import com.shop.order.domain.entity.OrderStatus;
import java.time.Instant;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

public final class OrderSpecifications {
    private OrderSpecifications() { }

    public static Specification<OrderEntity> adminSearch(OrderStatus status, Instant from, Instant to, String query) {
        Specification<OrderEntity> specification = (root, criteria, builder) -> builder.notLike(root.<String>get("orderNo"), "SYSREV%");
        if (status != null) specification = specification.and((root, criteria, builder) -> builder.equal(root.get("status"), status));
        if (from != null) specification = specification.and((root, criteria, builder) -> builder.greaterThanOrEqualTo(root.<Instant>get("createdAt"), from));
        if (to != null) specification = specification.and((root, criteria, builder) -> builder.lessThan(root.<Instant>get("createdAt"), to));
        if (StringUtils.hasText(query)) {
            String pattern = "%" + query.trim().toLowerCase() + "%";
            specification = specification.and((root, criteria, builder) -> builder.or(
                builder.like(builder.lower(root.<String>get("orderNo")), pattern),
                builder.like(builder.lower(root.<String>get("customerName")), pattern),
                builder.like(builder.lower(root.<String>get("customerPhone")), pattern)));
        }
        return specification;
    }
}
