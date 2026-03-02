package com.wms.dto.shipment;

import com.wms.model.ShipmentStatus;

public class ShipmentResponse {

    private final Long id;
    private final String trackingNumber;
    private final String carrier;
    private final ShipmentStatus status;
    private final Long orderId;
    private final String orderNumber;
    private final String createdBy;
    private final String updatedBy;
    private final String deliveryAddress;
    private final String driverName;
    private final Double latitude;
    private final Double longitude;

    public ShipmentResponse(
            Long id,
            String trackingNumber,
            String carrier,
            ShipmentStatus status,
            Long orderId,
            String orderNumber,
            String createdBy,
            String updatedBy,
            String deliveryAddress,
            String driverName,
            Double latitude,
            Double longitude
    ) {
        this.id = id;
        this.trackingNumber = trackingNumber;
        this.carrier = carrier;
        this.status = status;
        this.orderId = orderId;
        this.orderNumber = orderNumber;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.deliveryAddress = deliveryAddress;
        this.driverName = driverName;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getId() {
        return id;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public String getCarrier() {
        return carrier;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public String getDriverName() {
        return driverName;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
