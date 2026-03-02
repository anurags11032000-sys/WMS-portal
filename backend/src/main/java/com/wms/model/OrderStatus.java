package com.wms.model;

public enum OrderStatus {
    PENDING_MANAGER_REVIEW,
    MANAGER_REJECTED,
    APPROVED_FOR_STAFF,
    STAFF_PROCESSING,
    COMPLETED,
    CANCELLED
}
