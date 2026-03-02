package com.wms.dto.shipment;

import com.wms.model.ShipmentStatus;
import jakarta.validation.constraints.NotNull;

public class ShipmentStatusUpdateRequest {

    @NotNull
    private ShipmentStatus status;

    public ShipmentStatus getStatus() {
        return status;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }
}
