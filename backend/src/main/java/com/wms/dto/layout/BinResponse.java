package com.wms.dto.layout;

public class BinResponse {

    private final Long id;
    private final String code;
    private final Integer capacity;
    private final Integer occupiedCapacity;

    public BinResponse(Long id, String code, Integer capacity, Integer occupiedCapacity) {
        this.id = id;
        this.code = code;
        this.capacity = capacity;
        this.occupiedCapacity = occupiedCapacity;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public Integer getOccupiedCapacity() {
        return occupiedCapacity;
    }
}
