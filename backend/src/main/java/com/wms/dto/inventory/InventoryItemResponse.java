package com.wms.dto.inventory;

public class InventoryItemResponse {

    private final Long id;
    private final String sku;
    private final String name;
    private final Integer quantity;
    private final String locationCode;
    private final String createdBy;
    private final String updatedBy;

    public InventoryItemResponse(
            Long id,
            String sku,
            String name,
            Integer quantity,
            String locationCode,
            String createdBy,
            String updatedBy
    ) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.quantity = quantity;
        this.locationCode = locationCode;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getLocationCode() {
        return locationCode;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }
}
