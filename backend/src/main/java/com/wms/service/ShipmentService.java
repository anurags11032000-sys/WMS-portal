package com.wms.service;

import com.wms.dto.CreateShipmentRequest;
import com.wms.dto.common.PageResponse;
import com.wms.dto.shipment.ShipmentResponse;
import com.wms.dto.shipment.ShipmentTrackingUpdateRequest;
import com.wms.exception.ConflictException;
import com.wms.exception.NotFoundException;
import com.wms.model.CustomerOrder;
import com.wms.model.Shipment;
import com.wms.model.ShipmentStatus;
import com.wms.repository.CustomerOrderRepository;
import com.wms.repository.ShipmentRepository;
import com.wms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final CustomerOrderRepository customerOrderRepository;

    public ShipmentService(ShipmentRepository shipmentRepository, CustomerOrderRepository customerOrderRepository) {
        this.shipmentRepository = shipmentRepository;
        this.customerOrderRepository = customerOrderRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<ShipmentResponse> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<ShipmentResponse> mappedPage = shipmentRepository.findAll(pageable).map(this::mapToResponse);
        return new PageResponse<>(mappedPage);
    }

    public ShipmentResponse create(CreateShipmentRequest request) {
        if (shipmentRepository.existsByTrackingNumber(request.getTrackingNumber())) {
            throw new ConflictException("Shipment with this tracking number already exists");
        }

        CustomerOrder order = customerOrderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new NotFoundException("Order not found"));

        Shipment shipment = new Shipment();
        shipment.setTrackingNumber(request.getTrackingNumber().trim());
        shipment.setCarrier(request.getCarrier());
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setOrder(order);
        shipment.setDeliveryAddress(request.getDeliveryAddress());
        shipment.setDriverName(request.getDriverName());
        shipment.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        shipment.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());

        return mapToResponse(shipmentRepository.save(shipment));
    }

    public ShipmentResponse updateStatus(Long id, ShipmentStatus status) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));
        shipment.setStatus(status);
        shipment.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(shipmentRepository.save(shipment));
    }

    public ShipmentResponse updateTracking(Long id, ShipmentTrackingUpdateRequest request) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));

        shipment.setCurrentLatitude(request.getLatitude());
        shipment.setCurrentLongitude(request.getLongitude());
        shipment.setStatus(request.getStatus());
        shipment.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(shipmentRepository.save(shipment));
    }

    public ShipmentResponse cancelByAdmin(Long id) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Shipment not found"));

        if (shipment.getStatus() == ShipmentStatus.DELIVERED) {
            throw new IllegalArgumentException("Delivered shipment cannot be cancelled");
        }

        shipment.setStatus(ShipmentStatus.CANCELLED);
        shipment.setCancelledAt(Instant.now());
        shipment.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(shipmentRepository.save(shipment));
    }

    private ShipmentResponse mapToResponse(Shipment shipment) {
        return new ShipmentResponse(
                shipment.getId(),
                shipment.getTrackingNumber(),
                shipment.getCarrier(),
                shipment.getStatus(),
                shipment.getOrder().getId(),
                shipment.getOrder().getOrderNumber(),
                shipment.getCreatedBy(),
                shipment.getUpdatedBy(),
                shipment.getDeliveryAddress(),
                shipment.getDriverName(),
                shipment.getCurrentLatitude(),
                shipment.getCurrentLongitude()
        );
    }
}
