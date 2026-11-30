package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.ReconConfiguration;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.coverage.model.ScheduledCoverageEntry;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardContext;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.model.JobReportingRecord;

import java.util.Set;
import java.util.stream.Collectors;

public class DashboardContextFilter {

    public DashboardContext apply(DashboardContext context, DashboardFilter filter) {

        Set<JobReportingRecord> records = filterRecords(context.getJobReportingRecords(), filter);
        Set<ReconConfiguration> configurations = filterConfigurations(context.getConfigurations(), filter);
        Set<ScheduledCoverageEntry> entries = filterScheduledEntries(context.getScheduledEntries(), filter);

        return new DashboardContext(context.getPeriod(), configurations, records, entries);
    }

    private Set<JobReportingRecord> filterRecords(Set<JobReportingRecord> records, DashboardFilter filter) {

        return records.stream()
                .filter(record -> matchesCompanyCode(record.getCompanyCode(), filter))
                .filter(record -> matchesAccountItem(record.getAccountItem(), filter))
                .collect(Collectors.toSet());
    }

    private Set<ReconConfiguration> filterConfigurations(
            Set<ReconConfiguration> configurations,
            DashboardFilter filter) {

        return configurations.stream()
                .filter(configuration -> matchesCompanyCode(configuration.getCompanyCode(), filter))
                .filter(configuration -> matchesAccountItem(configuration.getAccountItem(), filter))
                .collect(Collectors.toSet());
    }

    private Set<ScheduledCoverageEntry> filterScheduledEntries(
            Set<ScheduledCoverageEntry> entries,
            DashboardFilter filter) {

        return entries.stream()
                .filter(entry -> matchesCompanyCode(entry.key().getCompanyCode(), filter))
                .filter(entry -> matchesAccountItem(entry.key().getAccountItem(), filter))
                .collect(Collectors.toSet());
    }

    private boolean matchesCompanyCode(String companyCode, DashboardFilter filter) {

        return filter.getCompanyCode() == null || filter.getCompanyCode().isBlank() || filter.getCompanyCode().equals(companyCode);
    }

    private boolean matchesAccountItem(String accountItem, DashboardFilter filter) {

        return filter.getAccountItem() == null || filter.getAccountItem().isBlank() || filter.getAccountItem().equals(accountItem);
    }
}