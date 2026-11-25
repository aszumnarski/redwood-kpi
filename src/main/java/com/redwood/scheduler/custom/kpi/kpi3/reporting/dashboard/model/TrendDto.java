package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

import java.util.List;

public class TrendDto {

    private TrendSummaryDto summary;
    private List<TrendPointDto> points;

    public TrendSummaryDto getSummary() {
        return summary;
    }

    public void setSummary(TrendSummaryDto summary) {
        this.summary = summary;
    }

    public List<TrendPointDto> getPoints() {
        return points;
    }

    public void setPoints(List<TrendPointDto> points) {
        this.points = points;
    }
}
