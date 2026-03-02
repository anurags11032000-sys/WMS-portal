package com.wms.dto.layout;

import java.util.List;

public class WarehouseLayoutResponse {

    private final Long warehouseId;
    private final String warehouseName;
    private final List<ZoneResponse> zones;

    public WarehouseLayoutResponse(Long warehouseId, String warehouseName, List<ZoneResponse> zones) {
        this.warehouseId = warehouseId;
        this.warehouseName = warehouseName;
        this.zones = zones;
    }

    public Long getWarehouseId() {
        return warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public List<ZoneResponse> getZones() {
        return zones;
    }
}
