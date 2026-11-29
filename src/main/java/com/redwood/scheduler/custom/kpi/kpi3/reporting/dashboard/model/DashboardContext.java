package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.ReconConfiguration;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.coverage.model.ScheduledCoverageEntry;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.model.JobReportingRecord;

import java.util.Set;

public class DashboardContext {

    private final String period;

    private final Set<ReconConfiguration> configurations;

    private final Set<JobReportingRecord> jobReportingRecords;

    private final Set<ScheduledCoverageEntry> scheduledEntries;

    public DashboardContext(
            String period,
            Set<ReconConfiguration> configurations,
            Set<JobReportingRecord> jobReportingRecords,
            Set<ScheduledCoverageEntry> scheduledEntries) {

        this.period = period;
        this.configurations = configurations;
        this.jobReportingRecords = jobReportingRecords;
        this.scheduledEntries = scheduledEntries;
    }


    public String getPeriod() {
        return period;
    }

    public Set<ReconConfiguration> getConfigurations() {
        return configurations;
    }

    public Set<JobReportingRecord> getJobReportingRecords() {
        return jobReportingRecords;
    }

    public Set<ScheduledCoverageEntry> getScheduledEntries() {
        return scheduledEntries;
    }
}