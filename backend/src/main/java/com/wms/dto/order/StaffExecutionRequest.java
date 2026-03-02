package com.wms.dto.order;

import jakarta.validation.constraints.Size;

public class StaffExecutionRequest {

    @Size(max = 120)
    private String driverName;

    @Size(max = 255)
    private String deliveryAddress;

    @Size(max = 500)
    private String notes;

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
