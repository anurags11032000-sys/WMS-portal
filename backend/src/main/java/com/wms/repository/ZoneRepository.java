package com.wms.repository;

import com.wms.model.Zone;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ZoneRepository extends JpaRepository<Zone, Long> {
    List<Zone> findByWarehouseId(Long warehouseId);
}
