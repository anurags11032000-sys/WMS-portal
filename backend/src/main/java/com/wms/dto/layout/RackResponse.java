package com.wms.dto.layout;

import java.util.List;

public class RackResponse {

    private final Long id;
    private final String name;
    private final List<BinResponse> bins;

    public RackResponse(Long id, String name, List<BinResponse> bins) {
        this.id = id;
        this.name = name;
        this.bins = bins;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<BinResponse> getBins() {
        return bins;
    }
}
