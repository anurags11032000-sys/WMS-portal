package com.wms.repository;

import com.wms.model.Rack;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RackRepository extends JpaRepository<Rack, Long> {
    List<Rack> findByZoneId(Long zoneId);
}
