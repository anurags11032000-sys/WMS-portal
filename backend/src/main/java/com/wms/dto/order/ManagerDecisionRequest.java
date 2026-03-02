package com.wms.dto.order;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ManagerDecisionRequest {

    @NotNull
    private Boolean approved;

    @Size(max = 500)
    private String remarks;

    public Boolean getApproved() {
        return approved;
    }

    public void setApproved(Boolean approved) {
        this.approved = approved;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
