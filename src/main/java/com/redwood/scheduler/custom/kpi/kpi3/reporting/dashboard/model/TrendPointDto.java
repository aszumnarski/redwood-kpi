package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

public class TrendPointDto extends TrendMetricsDto {

    private String bucket;

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }
}