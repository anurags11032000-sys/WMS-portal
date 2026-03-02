package com.wms.repository;

import com.wms.model.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {
    boolean existsBySku(String sku);

    Optional<InventoryItem> findBySku(String sku);
}
