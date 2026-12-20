package com.shop.inventory.domain.repository;

import com.shop.inventory.domain.entity.StockMovement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    List<StockMovement> findTop100ByVariantIdOrderByCreatedAtDesc(Long variantId);
}
