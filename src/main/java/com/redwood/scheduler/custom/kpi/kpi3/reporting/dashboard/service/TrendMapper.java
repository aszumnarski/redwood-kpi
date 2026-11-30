package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class TrendMapper {

    private final TrendMetricsCalculator calculator = new TrendMetricsCalculator();
    private final TrendAggregator aggregator = new TrendAggregator();

    public TrendDto mapDaily(List<JobExecutionDto> history) {

        TrendDto dto = new TrendDto();

        if (history == null || history.isEmpty()) {

            dto.setSummary(new TrendSummaryDto());
            dto.setPoints(List.of());

            return dto;
        }

        dto.setSummary(buildSummary(history));
        dto.setPoints(buildPoints(aggregator.aggregateDaily(history)));

        return dto;
    }

    public TrendDto mapWeekly(List<JobExecutionDto> history) {

        TrendDto dto = new TrendDto();

        if (history == null || history.isEmpty()) {

            dto.setSummary(new TrendSummaryDto());
            dto.setPoints(List.of());

            return dto;
        }

        dto.setSummary(buildSummary(history));
        dto.setPoints(buildPoints(aggregator.aggregateWeekly(history)));

        return dto;
    }

    private TrendSummaryDto buildSummary(
            List<JobExecutionDto> history) {

        TrendMetricsDto metrics = calculator.calculate(history);

        TrendSummaryDto dto = new TrendSummaryDto();

        applyMetrics(metrics, dto);

        return dto;
    }

    private void applyMetrics(
            TrendMetricsDto source,
            TrendMetricsDto target) {

        target.setInScope(source.getInScope());
        target.setExecuted(source.getExecuted());
        target.setCompleted(source.getCompleted());
        target.setNoOpenItems(source.getNoOpenItems());
        target.setError(source.getError());
        target.setNotYetGenerated(source.getNotYetGenerated());
    }

    private List<TrendPointDto> buildPoints(
            Map<String, List<JobExecutionDto>> buckets) {

        return buckets.entrySet()
                .stream()
                .map(entry -> buildPoint(
                        entry.getKey(),
                        entry.getValue()))
                .sorted(Comparator.comparing(
                        TrendPointDto::getBucket))
                .toList();
    }

    private TrendPointDto buildPoint(
            String bucket,
            List<JobExecutionDto> records) {

        TrendMetricsDto metrics = calculator.calculate(records);

        TrendPointDto dto = new TrendPointDto();

        dto.setBucket(bucket);

        applyMetrics(metrics, dto);

        return dto;
    }
}
