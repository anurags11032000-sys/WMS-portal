package com.wms.service;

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
import com.wms.exception.ConflictException;
import com.wms.exception.NotFoundException;
import com.wms.model.Bin;
import com.wms.model.Rack;
import com.wms.model.Warehouse;
import com.wms.model.Zone;
import com.wms.repository.BinRepository;
import com.wms.repository.RackRepository;
import com.wms.repository.WarehouseRepository;
import com.wms.repository.ZoneRepository;
import com.wms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ZoneRepository zoneRepository;
    private final RackRepository rackRepository;
    private final BinRepository binRepository;

    public WarehouseService(
            WarehouseRepository warehouseRepository,
            ZoneRepository zoneRepository,
            RackRepository rackRepository,
            BinRepository binRepository
    ) {
        this.warehouseRepository = warehouseRepository;
        this.zoneRepository = zoneRepository;
        this.rackRepository = rackRepository;
        this.binRepository = binRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<WarehouseResponse> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<WarehouseResponse> mappedPage = warehouseRepository.findAll(pageable).map(this::mapToResponse);
        return new PageResponse<>(mappedPage);
    }

    public WarehouseResponse create(WarehouseRequest request) {
        Warehouse warehouse = new Warehouse();
        warehouse.setName(request.getName().trim());
        warehouse.setAddress(request.getAddress());
        warehouse.setCapacity(request.getCapacity());
        warehouse.setOccupiedCapacity(0);
        warehouse.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        warehouse.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        Warehouse saved = warehouseRepository.save(warehouse);
        return mapToResponse(saved);
    }

    public ZoneResponse createZone(Long warehouseId, ZoneCreateRequest request) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new NotFoundException("Warehouse not found"));

        Zone zone = new Zone();
        zone.setName(request.getName().trim());
        zone.setWarehouse(warehouse);
        zone.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        zone.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());

        Zone saved = zoneRepository.save(zone);
        return new ZoneResponse(saved.getId(), saved.getName(), List.of());
    }

    public RackResponse createRack(Long zoneId, RackCreateRequest request) {
        Zone zone = zoneRepository.findById(zoneId)
                .orElseThrow(() -> new NotFoundException("Zone not found"));

        Rack rack = new Rack();
        rack.setName(request.getName().trim());
        rack.setZone(zone);
        rack.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        rack.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());

        Rack saved = rackRepository.save(rack);
        return new RackResponse(saved.getId(), saved.getName(), List.of());
    }

    public BinResponse createBin(Long rackId, BinCreateRequest request) {
        Rack rack = rackRepository.findById(rackId)
                .orElseThrow(() -> new NotFoundException("Rack not found"));

        if (binRepository.existsByCode(request.getCode().trim())) {
            throw new ConflictException("Bin code already exists");
        }

        Bin bin = new Bin();
        bin.setCode(request.getCode().trim());
        bin.setCapacity(request.getCapacity());
        bin.setOccupiedCapacity(0);
        bin.setRack(rack);
        bin.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        bin.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());

        Bin saved = binRepository.save(bin);
        return new BinResponse(saved.getId(), saved.getCode(), saved.getCapacity(), saved.getOccupiedCapacity());
    }

    @Transactional(readOnly = true)
    public WarehouseLayoutResponse getLayout(Long warehouseId) {
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(() -> new NotFoundException("Warehouse not found"));

        List<ZoneResponse> zones = zoneRepository.findByWarehouseId(warehouseId).stream().map(zone -> {
            List<RackResponse> racks = rackRepository.findByZoneId(zone.getId()).stream().map(rack -> {
                List<BinResponse> bins = binRepository.findByRackId(rack.getId()).stream()
                        .map(bin -> new BinResponse(bin.getId(), bin.getCode(), bin.getCapacity(), bin.getOccupiedCapacity()))
                        .toList();
                return new RackResponse(rack.getId(), rack.getName(), bins);
            }).toList();
            return new ZoneResponse(zone.getId(), zone.getName(), racks);
        }).toList();

        return new WarehouseLayoutResponse(warehouse.getId(), warehouse.getName(), zones);
    }

    private WarehouseResponse mapToResponse(Warehouse warehouse) {
        return new WarehouseResponse(
                warehouse.getId(),
                warehouse.getName(),
                warehouse.getAddress(),
                warehouse.getCapacity(),
                warehouse.getOccupiedCapacity(),
                warehouse.getCreatedBy(),
                warehouse.getUpdatedBy()
        );
    }
}
