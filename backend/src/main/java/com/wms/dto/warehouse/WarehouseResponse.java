package com.wms.dto.warehouse;

public class WarehouseResponse {

    private final Long id;
    private final String name;
    private final String address;
    private final Integer capacity;
    private final Integer occupiedCapacity;
    private final String createdBy;
    private final String updatedBy;

    public WarehouseResponse(
            Long id,
            String name,
            String address,
            Integer capacity,
            Integer occupiedCapacity,
            String createdBy,
            String updatedBy
    ) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.capacity = capacity;
        this.occupiedCapacity = occupiedCapacity;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Integer getOccupiedCapacity() {
        return occupiedCapacity;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }
}
