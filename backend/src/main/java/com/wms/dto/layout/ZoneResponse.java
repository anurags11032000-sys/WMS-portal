package com.wms.dto.layout;

import java.util.List;

public class ZoneResponse {

    private final Long id;
    private final String name;
    private final List<RackResponse> racks;

    public ZoneResponse(Long id, String name, List<RackResponse> racks) {
        this.id = id;
        this.name = name;
        this.racks = racks;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<RackResponse> getRacks() {
        return racks;
    }
}
