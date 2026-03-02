package com.wms.controller;

import com.wms.dto.CreateOrderRequest;
import com.wms.dto.common.PageResponse;
import com.wms.dto.order.ManagerDecisionRequest;
import com.wms.dto.order.OrderResponse;
import com.wms.dto.order.StaffExecutionRequest;
import com.wms.service.OrderService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@Validated
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','STAFF')")
    public PageResponse<OrderResponse> list(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return orderService.findAll(page, size);
    }

    @GetMapping("/manager/queue")
    @PreAuthorize("hasRole('MANAGER')")
    public PageResponse<OrderResponse> managerQueue(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return orderService.findManagerQueue(page, size);
    }

    @GetMapping("/staff/queue")
    @PreAuthorize("hasRole('STAFF')")
    public PageResponse<OrderResponse> staffQueue(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return orderService.findStaffQueue(page, size);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @PatchMapping("/{id}/manager-review")
    @PreAuthorize("hasRole('MANAGER')")
    public OrderResponse managerReview(@PathVariable Long id, @Valid @RequestBody ManagerDecisionRequest request) {
        return orderService.managerDecision(id, request);
    }

    @PatchMapping("/{id}/staff-execute")
    @PreAuthorize("hasRole('STAFF')")
    public OrderResponse staffExecute(@PathVariable Long id, @Valid @RequestBody StaffExecutionRequest request) {
        return orderService.staffExecute(id, request);
    }

    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('ADMIN')")
    public OrderResponse cancel(@PathVariable Long id) {
        return orderService.cancelByAdmin(id);
    }
}
