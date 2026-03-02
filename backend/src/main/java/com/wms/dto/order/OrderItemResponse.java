package com.wms.dto.order;

public class OrderItemResponse {

    private final Long id;
    private final String sku;
    private final Integer quantity;

    public OrderItemResponse(Long id, String sku, Integer quantity) {
        this.id = id;
        this.sku = sku;
        this.quantity = quantity;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public Integer getQuantity() {
        return quantity;
    }
}
