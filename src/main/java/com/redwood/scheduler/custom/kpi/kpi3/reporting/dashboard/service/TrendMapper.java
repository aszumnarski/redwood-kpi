package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.JobExecutionDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.TrendDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.TrendPointDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.TrendSummaryDto;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TrendMapper {

    public TrendDto map(List<JobExecutionDto> history) {

        TrendDto dto = new TrendDto();

        if (history == null || history.isEmpty()) {

            dto.setSummary(new TrendSummaryDto());
            dto.setPoints(List.of());

            return dto;
        }

        dto.setSummary(buildSummary(history));
        dto.setPoints(buildPoints(history));

        return dto;
    }

    private TrendSummaryDto buildSummary(List<JobExecutionDto> history) {

        TrendSummaryDto dto = new TrendSummaryDto();

        dto.setInScope(0);
        dto.setExecuted(0);
        dto.setCompleted(0);
        dto.setNoOpenItems(0);
        dto.setError(0);
        dto.setNotYetGenerated(0);

        for (JobExecutionDto record : history) {

            int openItems = safe(record.getOpenItems());

            dto.setInScope(dto.getInScope() + openItems);
            dto.setExecuted(dto.getExecuted() + openItems);

            if (isCompleted(record)) {

                dto.setCompleted(dto.getCompleted() + openItems);

                if (openItems == 0) {

                    dto.setNoOpenItems(dto.getNoOpenItems() + 1);
                }
            }

            if (isError(record)) {

                dto.setError(dto.getError() + safe(record.getErrorItems()));
            }
        }

        return dto;
    }

    private List<TrendPointDto> buildPoints(
            List<JobExecutionDto> history) {

        List<TrendPointDto> points = new ArrayList<>();

        history.stream()
                .sorted(Comparator.comparing(
                        JobExecutionDto::getScheduleDate,
                        Comparator.nullsLast(
                                String::compareTo)))
                .forEach(record -> {

                    TrendPointDto point = new TrendPointDto();

                    int openItems = safe(record.getOpenItems());

                    point.setBucket(record.getScheduleDate());

                    point.setInScope(openItems);

                    point.setExecuted(openItems);

                    point.setCompleted(isCompleted(record) ? openItems : 0);

                    point.setNoOpenItems(isCompleted(record) && openItems == 0 ? 1 : 0);

                    point.setError(isError(record) ? safe(record.getErrorItems()) : 0);

                    point.setNotYetGenerated(0);

                    points.add(point);
                });

        return points;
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
