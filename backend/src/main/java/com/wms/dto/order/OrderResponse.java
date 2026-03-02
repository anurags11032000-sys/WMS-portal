package com.wms.dto.order;

import com.wms.model.OrderStatus;
import com.wms.model.OrderType;

import java.time.Instant;
import java.util.List;

public class OrderResponse {

    private final Long id;
    private final String orderNumber;
    private final OrderType orderType;
    private final OrderStatus status;
    private final Instant createdAt;
    private final List<OrderItemResponse> items;
    private final String createdBy;
    private final String updatedBy;
    private final String managerRemarks;
    private final Long warehouseId;
    private final String warehouseName;
    private final Long binId;
    private final String binCode;
    private final String deliveryAddress;

    public OrderResponse(
            Long id,
            String orderNumber,
            OrderType orderType,
            OrderStatus status,
            Instant createdAt,
            List<OrderItemResponse> items,
            String createdBy,
            String updatedBy,
            String managerRemarks,
            Long warehouseId,
            String warehouseName,
            Long binId,
            String binCode,
            String deliveryAddress
    ) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.orderType = orderType;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.managerRemarks = managerRemarks;
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.binId = binId;
        this.binCode = binCode;
        this.deliveryAddress = deliveryAddress;
    }

    public Long getId() {
        return id;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public OrderType getOrderType() {
        return orderType;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<OrderItemResponse> getItems() {
        return items;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public String getManagerRemarks() {
        return managerRemarks;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public Long getBinId() {
        return binId;
    }

    public String getBinCode() {
        return binCode;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }
}
