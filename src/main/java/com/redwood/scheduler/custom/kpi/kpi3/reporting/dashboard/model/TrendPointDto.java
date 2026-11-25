package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

public class TrendPointDto {

    private String bucket;

    private Integer inScope;

    private Integer executed;

    private Integer completed;

    private Integer noOpenItems;

    private Integer error;

    private Integer notYetGenerated;


    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public Integer getInScope() {
        return inScope;
    }

    public void setInScope(Integer inScope) {
        this.inScope = inScope;
    }

    public Integer getExecuted() {
        return executed;
    }

    public void setExecuted(Integer executed) {
        this.executed = executed;
    }

    public Integer getCompleted() {
        return completed;
    }

    public void setCompleted(Integer completed) {
        this.completed = completed;
    }

    public Integer getNoOpenItems() {
        return noOpenItems;
    }

    public void setNoOpenItems(Integer noOpenItems) {
        this.noOpenItems = noOpenItems;
    }

    public Integer getError() {
        return error;
    }

    public void setError(Integer error) {
        this.error = error;
    }

    public Integer getNotYetGenerated() {
        return notYetGenerated;
    }

    public void setNotYetGenerated(Integer notYetGenerated) {
        this.notYetGenerated = notYetGenerated;
    }
}
