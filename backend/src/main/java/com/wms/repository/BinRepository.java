package com.wms.repository;

import com.wms.model.Bin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BinRepository extends JpaRepository<Bin, Long> {
    List<Bin> findByRackId(Long rackId);
    boolean existsByCode(String code);
}
