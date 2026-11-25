package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

public class ClearingTypeStatusDto {
    private String clearingType;
    private String status;
    private long count;

    public String getClearingType() {
        return clearingType;
    }

    public void setClearingType(String clearingType) {
        this.clearingType = clearingType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
