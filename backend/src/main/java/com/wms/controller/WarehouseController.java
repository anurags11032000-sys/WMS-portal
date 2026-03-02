package com.wms.controller;

import com.wms.dto.common.PageResponse;
import com.wms.dto.layout.BinCreateRequest;
import com.wms.dto.layout.BinResponse;
import com.wms.dto.layout.RackCreateRequest;
import com.wms.dto.layout.RackResponse;
import com.wms.dto.layout.WarehouseLayoutResponse;
import com.wms.dto.layout.ZoneCreateRequest;
import com.wms.dto.layout.ZoneResponse;
import com.wms.dto.warehouse.WarehouseRequest;
import com.wms.dto.warehouse.WarehouseResponse;
import com.wms.service.WarehouseService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/warehouses")
@Validated
public class WarehouseController {

    private final WarehouseService warehouseService;

    public WarehouseController(WarehouseService warehouseService) {
        this.warehouseService = warehouseService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','STAFF')")
    public PageResponse<WarehouseResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return warehouseService.findAll(page, size);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public WarehouseResponse create(@Valid @RequestBody WarehouseRequest request) {
        return warehouseService.create(request);
    }

    @GetMapping("/{warehouseId}/layout")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','STAFF')")
    public WarehouseLayoutResponse getLayout(@PathVariable Long warehouseId) {
        return warehouseService.getLayout(warehouseId);
    }

    @PostMapping("/{warehouseId}/zones")
    @PreAuthorize("hasRole('ADMIN')")
    public ZoneResponse createZone(@PathVariable Long warehouseId, @Valid @RequestBody ZoneCreateRequest request) {
        return warehouseService.createZone(warehouseId, request);
    }

    @PostMapping("/zones/{zoneId}/racks")
    @PreAuthorize("hasRole('ADMIN')")
    public RackResponse createRack(@PathVariable Long zoneId, @Valid @RequestBody RackCreateRequest request) {
        return warehouseService.createRack(zoneId, request);
    }

    @PostMapping("/racks/{rackId}/bins")
    @PreAuthorize("hasRole('ADMIN')")
    public BinResponse createBin(@PathVariable Long rackId, @Valid @RequestBody BinCreateRequest request) {
        return warehouseService.createBin(rackId, request);
    }
}
