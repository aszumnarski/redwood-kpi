package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.JobExecutionDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.TrendMetricsDto;

import java.util.List;

public class TrendMetricsCalculator {

    public TrendMetricsDto calculate(
            List<JobExecutionDto> records) {

        TrendMetricsDto dto = new TrendMetricsDto();

        dto.setInScope(0);
        dto.setExecuted(0);
        dto.setCompleted(0);
        dto.setNoOpenItems(0);
        dto.setError(0);
        dto.setNotYetGenerated(0);

        for (JobExecutionDto record : records) {

            int openItems = safe(record.getOpenItems());

            dto.setInScope(dto.getInScope() + openItems);
            dto.setExecuted(dto.getExecuted() + openItems);

            if (isCompleted(record)) {

                dto.setCompleted(
                        dto.getCompleted() + openItems);

                if (openItems == 0) {

                    dto.setNoOpenItems(
                            dto.getNoOpenItems() + 1);
                }
            }

            if (isError(record)) {

                dto.setError(
                        dto.getError()
                                + safe(record.getErrorItems()));
            }
        }

        return dto;
    }

    private boolean isCompleted(JobExecutionDto record) {
        return "COMPLETED".equalsIgnoreCase(record.getStatus());
    }

    private boolean isError(JobExecutionDto record) {
        return "ERROR".equalsIgnoreCase(record.getStatus());
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }
}
