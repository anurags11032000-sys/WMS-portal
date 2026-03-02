package com.wms.service;

import com.wms.dto.common.PageResponse;
import com.wms.dto.inventory.InventoryItemRequest;
import com.wms.dto.inventory.InventoryItemResponse;
import com.wms.exception.ConflictException;
import com.wms.exception.NotFoundException;
import com.wms.model.InventoryItem;
import com.wms.repository.InventoryItemRepository;
import com.wms.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class InventoryService {

    private final InventoryItemRepository inventoryItemRepository;

    public InventoryService(InventoryItemRepository inventoryItemRepository) {
        this.inventoryItemRepository = inventoryItemRepository;
    }

    public PageResponse<InventoryItemResponse> findAll(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<InventoryItemResponse> mappedPage = inventoryItemRepository.findAll(pageable).map(this::mapToResponse);
        return new PageResponse<>(mappedPage);
    }

    public InventoryItemResponse create(InventoryItemRequest request) {
        if (inventoryItemRepository.existsBySku(request.getSku())) {
            throw new ConflictException("Inventory item with this SKU already exists");
        }

        InventoryItem item = new InventoryItem();
        item.setSku(request.getSku().trim());
        item.setName(request.getName().trim());
        item.setQuantity(request.getQuantity());
        item.setLocationCode(request.getLocationCode());
        item.setCreatedBy(SecurityUtils.currentUserEmailOrSystem());
        item.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());

        InventoryItem saved = inventoryItemRepository.save(item);
        return mapToResponse(saved);
    }

    public InventoryItemResponse updateQuantity(Long id, Integer quantity) {
        InventoryItem item = inventoryItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Inventory item not found"));
        item.setQuantity(quantity);
        item.setUpdatedBy(SecurityUtils.currentUserEmailOrSystem());
        return mapToResponse(inventoryItemRepository.save(item));
    }

    public void delete(Long id) {
        if (!inventoryItemRepository.existsById(id)) {
            throw new NotFoundException("Inventory item not found");
        }
        inventoryItemRepository.deleteById(id);
    }

    private InventoryItemResponse mapToResponse(InventoryItem item) {
        return new InventoryItemResponse(
                item.getId(),
                item.getSku(),
                item.getName(),
                item.getQuantity(),
                item.getLocationCode(),
                item.getCreatedBy(),
                item.getUpdatedBy()
        );
    }
}
