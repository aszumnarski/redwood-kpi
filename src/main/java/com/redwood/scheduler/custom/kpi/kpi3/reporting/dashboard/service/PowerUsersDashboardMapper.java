package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.custom.kpi.kpi3.config.JobType;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.*;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.model.JobReportingRecord;


import java.util.*;
import java.util.stream.Collectors;

public class PowerUsersDashboardMapper {

    private final JobExecutionMapper mapper = new JobExecutionMapper();

    public PowerUsersDashboardDto map(Set<JobReportingRecord> report, String period) {

        PowerUsersDashboardDto dashboard = new PowerUsersDashboardDto();

        dashboard.setSummary(buildSummary(report));
        dashboard.setJobs(buildCoverageRows(report,period));
        dashboard.setJobsByCompany(buildJobsByCompany(report));
        dashboard.setClearedItemsByCompany(buildClearedItemsByCompany(report));
        dashboard.setMatchingRateByCompany(buildMatchingRateByCompany(report));
        dashboard.setStatusByClearingType(buildStatusByClearingType(report));

        return dashboard;
    }

    private String safeStatus(String status) {

        return status == null || status.isBlank()
                ? "Unknown"
                : status;
    }

    private List<ClearingTypeStatusDto> buildStatusByClearingType(
            Set<JobReportingRecord> report) {

        return report.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getClearingType()
                                + "|" +
                                safeStatus(r.getStatus()),
                        Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> {

                    String[] parts =
                            entry.getKey().split("\\|", 2);

                    ClearingTypeStatusDto dto =
                            new ClearingTypeStatusDto();

                    dto.setClearingType(parts[0]);
                    dto.setStatus(parts[1]);
                    dto.setCount(entry.getValue());

                    return dto;
                })
                .toList();
    }

    private List<DashboardBreakdownDto> buildMatchingRateByCompany(Set<JobReportingRecord> report) {

        return report.stream()
                .collect(Collectors.groupingBy(
                        JobReportingRecord::getCompanyCode))
                .entrySet()
                .stream()
                .map(entry -> {

                    long open =
                            entry.getValue()
                                    .stream()
                                    .mapToLong(r ->
                                            r.getCounts().getOpen())
                                    .sum();

                    long proposed =
                            entry.getValue()
                                    .stream()
                                    .mapToLong(r ->
                                            r.getCounts().getProposed())
                                    .sum();

                    long rate =
                            open == 0
                                    ? 0
                                    : Math.round(
                                    proposed * 100.0 / open);

                    DashboardBreakdownDto dto =
                            new DashboardBreakdownDto();

                    dto.setKey(entry.getKey());
                    dto.setCount(rate);

                    return dto;
                })
                .sorted(Comparator.comparingLong(
                                DashboardBreakdownDto::getCount)
                        .reversed())
                .toList();
    }

    private List<DashboardBreakdownDto> buildJobsByCompany(Set<JobReportingRecord> report) {

        return report.stream()
                .collect(Collectors.groupingBy(
                        JobReportingRecord::getCompanyCode,
                        Collectors.counting()))
                .entrySet()
                .stream()
                .map(entry -> {
                    DashboardBreakdownDto dto =
                            new DashboardBreakdownDto();

                    dto.setKey(entry.getKey());
                    dto.setCount(entry.getValue());

                    return dto;
                })
                .sorted(Comparator.comparingLong(
                                DashboardBreakdownDto::getCount)
                        .reversed())
                .toList();
    }

    private List<DashboardBreakdownDto> buildClearedItemsByCompany(Set<JobReportingRecord> report) {

        return report.stream()
                .collect(Collectors.groupingBy(
                        JobReportingRecord::getCompanyCode,
                        Collectors.summingLong(
                                r -> r.getCounts().getCleared())))
                .entrySet()
                .stream()
                .map(entry -> {
                    DashboardBreakdownDto dto =
                            new DashboardBreakdownDto();

                    dto.setKey(entry.getKey());
                    dto.setCount(entry.getValue());

                    return dto;
                })
                .sorted(Comparator.comparingLong(
                                DashboardBreakdownDto::getCount)
                        .reversed())
                .toList();
    }

    private PowerUsersSummaryDto buildSummary(Set<JobReportingRecord> report) {
        PowerUsersSummaryDto summary = new PowerUsersSummaryDto();
        Map<JobType, Long> result = report.stream().collect(Collectors.groupingBy(JobReportingRecord::getClearingType,Collectors.counting()));
        for(Map.Entry <JobType,Long> entry: result.entrySet()){
            summary.setCount(entry.getKey(), entry.getValue());
        }
        return summary;
    }

    private Set<JobExecutionDto> buildCoverageRows(Set<JobReportingRecord> report,String period) {
        Set<JobExecutionDto> result = new HashSet<>();
        for (JobReportingRecord record : report) {
            result.add(mapper.toJobExecutionRow(record,period));
        }
        return result;

    }

}
