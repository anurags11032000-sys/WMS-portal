package com.wms.controller;

import com.wms.dto.CreateShipmentRequest;
import com.wms.dto.common.PageResponse;
import com.wms.dto.shipment.ShipmentResponse;
import com.wms.dto.shipment.ShipmentStatusUpdateRequest;
import com.wms.dto.shipment.ShipmentTrackingUpdateRequest;
import com.wms.service.ShipmentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/shipments")
@Validated
public class ShipmentController {

    private final ShipmentService shipmentService;

    public ShipmentController(ShipmentService shipmentService) {
        this.shipmentService = shipmentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','STAFF')")
    public PageResponse<ShipmentResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return shipmentService.findAll(page, size);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ShipmentResponse create(@Valid @RequestBody CreateShipmentRequest request) {
        return shipmentService.create(request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ShipmentResponse updateStatus(@PathVariable Long id, @Valid @RequestBody ShipmentStatusUpdateRequest request) {
        return shipmentService.updateStatus(id, request.getStatus());
    }

    @PatchMapping("/{id}/tracking")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ShipmentResponse updateTracking(@PathVariable Long id, @Valid @RequestBody ShipmentTrackingUpdateRequest request) {
        return shipmentService.updateTracking(id, request);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public ShipmentResponse cancel(@PathVariable Long id) {
        return shipmentService.cancelByAdmin(id);
    }
}
