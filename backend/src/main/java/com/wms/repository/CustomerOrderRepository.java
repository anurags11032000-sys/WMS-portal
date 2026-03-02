package com.wms.repository;

import com.wms.model.CustomerOrder;
import com.wms.model.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerOrderRepository extends JpaRepository<CustomerOrder, Long> {
    boolean existsByOrderNumber(String orderNumber);

    Page<CustomerOrder> findByStatus(OrderStatus status, Pageable pageable);
}
