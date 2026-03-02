package com.wms.service;

import com.wms.dto.CreateOrderRequest;
import com.wms.dto.OrderItemRequest;
import com.wms.dto.common.PageResponse;
import com.wms.dto.order.ManagerDecisionRequest;
import com.wms.dto.order.OrderItemResponse;
import com.wms.dto.order.OrderResponse;
import com.wms.dto.order.StaffExecutionRequest;
import com.wms.exception.ConflictException;
import com.wms.exception.NotFoundException;
import com.wms.model.Bin;
import com.wms.model.CustomerOrder;
import com.wms.model.InventoryItem;
import com.wms.model.OrderItem;
import com.wms.model.OrderStatus;
import com.wms.model.OrderType;
import com.wms.model.Shipment;
import com.wms.model.ShipmentStatus;
import com.wms.model.Warehouse;
import com.wms.repository.BinRepository;
import com.wms.repository.CustomerOrderRepository;
import com.wms.repository.InventoryItemRepository;
import com.wms.repository.ShipmentRepository;
import com.wms.repository.WarehouseRepository;
import com.wms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    private final CustomerOrderRepository customerOrderRepository;
    private final WarehouseRepository warehouseRepository;
    private final InventoryItemRepository inventoryItemRepository;
    private final ShipmentRepository shipmentRepository;
    private final BinRepository binRepository;

    public OrderService(
            CustomerOrderRepository customerOrderRepository,
            WarehouseRepository warehouseRepository,
            InventoryItemRepository inventoryItemRepository,
            ShipmentRepository shipmentRepository,
            BinRepository binRepository
    ) {
        this.customerOrderRepository = customerOrderRepository;
        this.warehouseRepository = warehouseRepository;
        this.inventoryItemRepository = inventoryItemRepository;
        this.shipmentRepository = shipmentRepository;
        this.binRepository = binRepository;
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<OrderResponse> mappedPage = customerOrderRepository.findAll(pageable).map(this::mapToResponse);
        return new PageResponse<>(mappedPage);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findManagerQueue(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<OrderResponse> mappedPage = customerOrderRepository
                .findByStatus(OrderStatus.PENDING_MANAGER_REVIEW, pageable)
                .map(this::mapToResponse);
        return new PageResponse<>(mappedPage);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> findStaffQueue(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
        Page<OrderResponse> mappedPage = customerOrderRepository
                .findByStatus(OrderStatus.APPROVED_FOR_STAFF, pageable)
                .map(this::mapToResponse);
        return new PageResponse<>(mappedPage);
    }

    @Transactional
    public OrderResponse create(CreateOrderRequest request) {
        if (customerOrderRepository.existsByOrderNumber(request.getOrderNumber())) {
            throw new ConflictException("Order with this order number already exists");
        }

        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(request.getOrderNumber().trim());
        order.setOrderType(request.getOrderType());
        order.setStatus(OrderStatus.PENDING_MANAGER_REVIEW);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        order.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());

        if (request.getBinId() != null) {
            Bin bin = binRepository.findById(request.getBinId())
                    .orElseThrow(() -> new NotFoundException("Bin not found"));
            order.setBin(bin);
            order.setWarehouse(bin.getRack().getZone().getWarehouse());
        } else if (request.getWarehouseId() != null) {
            Warehouse warehouse = warehouseRepository.findById(request.getWarehouseId())
                    .orElseThrow(() -> new NotFoundException("Warehouse not found"));
            order.setWarehouse(warehouse);
        }

        for (OrderItemRequest itemRequest : request.getItems()) {
            OrderItem item = new OrderItem();
            item.setSku(itemRequest.getSku().trim());
            item.setQuantity(itemRequest.getQuantity());
            item.setOrder(order);
            order.getItems().add(item);
        }

        return mapToResponse(customerOrderRepository.save(order));
    }

    @Transactional
    public OrderResponse managerDecision(Long id, ManagerDecisionRequest request) {
        CustomerOrder order = customerOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PENDING_MANAGER_REVIEW) {
            throw new IllegalArgumentException("Order is not pending manager review");
        }

        String remarks = request.getRemarks() == null ? "" : request.getRemarks().trim();

        if (!request.getApproved()) {
            order.setStatus(OrderStatus.MANAGER_REJECTED);
            order.setManagerRemarks(remarks.isBlank() ? "Rejected by manager" : remarks);
            order.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
            return mapToResponse(customerOrderRepository.save(order));
        }

        if (order.getOrderType() == OrderType.INBOUND) {
            validateInboundCapacity(order);
        } else {
            validateOutboundStock(order);
        }

        order.setStatus(OrderStatus.APPROVED_FOR_STAFF);
        order.setManagerRemarks(remarks.isBlank() ? "Approved by manager" : remarks);
        order.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(customerOrderRepository.save(order));
    }

    @Transactional
    public OrderResponse staffExecute(Long id, StaffExecutionRequest request) {
        CustomerOrder order = customerOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.APPROVED_FOR_STAFF) {
            throw new IllegalArgumentException("Order is not assigned for staff execution");
        }

        order.setStatus(OrderStatus.STAFF_PROCESSING);

        if (order.getOrderType() == OrderType.INBOUND) {
            processInbound(order);
        } else {
            processOutbound(order, request);
        }

        order.setStatus(OrderStatus.COMPLETED);
        order.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(customerOrderRepository.save(order));
    }

    public OrderResponse cancelByAdmin(Long id) {
        CustomerOrder order = customerOrderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found"));

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalArgumentException("Completed order cannot be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        order.setManagerRemarks("Cancelled by admin");
        order.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(customerOrderRepository.save(order));
    }

    private void validateInboundCapacity(CustomerOrder order) {
        Bin bin = order.getBin();
        if (bin == null) {
            throw new IllegalArgumentException("Inbound order requires bin assignment");
        }

        int requestedQty = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
        int capacity = Optional.ofNullable(bin.getCapacity()).orElse(0);
        int occupied = Optional.ofNullable(bin.getOccupiedCapacity()).orElse(0);

        if (occupied + requestedQty > capacity) {
            throw new ConflictException("Bin capacity full. Unable to process inbound order.");
        }
    }

    private void validateOutboundStock(CustomerOrder order) {
        for (OrderItem item : order.getItems()) {
            InventoryItem inventoryItem = inventoryItemRepository.findBySku(item.getSku())
                    .orElseThrow(() -> new ConflictException("Out of stock. Cannot process outbound order."));
            if (inventoryItem.getQuantity() < item.getQuantity()) {
                throw new ConflictException("Out of stock. Cannot process outbound order.");
            }
        }
    }

    private void processInbound(CustomerOrder order) {
        int totalQty = 0;
        for (OrderItem item : order.getItems()) {
            InventoryItem inventoryItem = inventoryItemRepository.findBySku(item.getSku())
                    .orElseGet(() -> {
                        InventoryItem created = new InventoryItem();
                        created.setSku(item.getSku());
                        created.setName(item.getSku());
                        created.setQuantity(0);
                        created.setLocationCode(order.getBin() == null ? "UNASSIGNED-BIN" : order.getBin().getCode());
                        created.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
                        created.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
                        return created;
                    });

            inventoryItem.setQuantity(inventoryItem.getQuantity() + item.getQuantity());
            if (order.getBin() != null) {
                inventoryItem.setLocationCode(order.getBin().getCode());
            }
            inventoryItem.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
            inventoryItemRepository.save(inventoryItem);
            totalQty += item.getQuantity();
        }

        Bin bin = order.getBin();
        if (bin != null) {
            bin.setOccupiedCapacity(bin.getOccupiedCapacity() + totalQty);
            bin.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
            binRepository.save(bin);
        }

        Warehouse warehouse = order.getWarehouse();
        if (warehouse != null) {
            int occupied = Optional.ofNullable(warehouse.getOccupiedCapacity()).orElse(0);
            warehouse.setOccupiedCapacity(occupied + totalQty);
            warehouse.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
            warehouseRepository.save(warehouse);
        }
    }

    private void processOutbound(CustomerOrder order, StaffExecutionRequest request) {
        int totalQty = 0;
        for (OrderItem item : order.getItems()) {
            InventoryItem inventoryItem = inventoryItemRepository.findBySku(item.getSku())
                    .orElseThrow(() -> new ConflictException("Out of stock. Cannot process outbound order."));
            if (inventoryItem.getQuantity() < item.getQuantity()) {
                throw new ConflictException("Out of stock. Cannot process outbound order.");
            }
            inventoryItem.setQuantity(inventoryItem.getQuantity() - item.getQuantity());
            inventoryItem.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
            inventoryItemRepository.save(inventoryItem);
            totalQty += item.getQuantity();
        }

        if (order.getBin() != null) {
            Bin bin = order.getBin();
            int occupied = Optional.ofNullable(bin.getOccupiedCapacity()).orElse(0);
            bin.setOccupiedCapacity(Math.max(0, occupied - totalQty));
            bin.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
            binRepository.save(bin);
        }

        Shipment shipment = new Shipment();
        shipment.setTrackingNumber("TRK-" + order.getId() + "-" + System.currentTimeMillis());
        shipment.setCarrier("INTERNAL");
        shipment.setStatus(ShipmentStatus.CREATED);
        shipment.setOrder(order);
        shipment.setDriverName(request.getDriverName());
        shipment.setDeliveryAddress(
                request.getDeliveryAddress() == null || request.getDeliveryAddress().isBlank()
                        ? order.getDeliveryAddress()
                        : request.getDeliveryAddress().trim()
        );
        shipment.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        shipment.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        shipmentRepository.save(shipment);
    }

    private OrderResponse mapToResponse(CustomerOrder order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> new OrderItemResponse(item.getId(), item.getSku(), item.getQuantity()))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getOrderType(),
                order.getStatus(),
                order.getCreatedAt(),
                itemResponses,
                order.getCreatedBy(),
                order.getUpdatedBy(),
                order.getManagerRemarks(),
                order.getWarehouse() == null ? null : order.getWarehouse().getId(),
                order.getWarehouse() == null ? null : order.getWarehouse().getName(),
                order.getBin() == null ? null : order.getBin().getId(),
                order.getBin() == null ? null : order.getBin().getCode(),
                order.getDeliveryAddress()
        );
    }
}
