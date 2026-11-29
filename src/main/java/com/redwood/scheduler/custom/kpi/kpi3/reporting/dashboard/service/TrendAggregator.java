package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.JobExecutionDto;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class TrendAggregator {

    public Map<String, List<JobExecutionDto>> aggregateDaily(
            List<JobExecutionDto> history) {

        return history.stream()
                .filter(job -> job.getScheduleDate() != null)
                .collect(Collectors.groupingBy(
                        JobExecutionDto::getScheduleDate,
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    public Map<String, List<JobExecutionDto>> aggregateWeekly(
            List<JobExecutionDto> history) {

        WeekFields weekFields = WeekFields.of(Locale.getDefault());

        return history.stream()
                .filter(job -> job.getScheduleDate() != null)
                .collect(Collectors.groupingBy(job -> {

                    LocalDate date = LocalDate.parse(job.getScheduleDate());

                    int year = date.getYear();

                    int week = date.get(weekFields.weekOfWeekBasedYear());

                    return String.format("%d-W%02d", year, week);

                }))
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
    }

}