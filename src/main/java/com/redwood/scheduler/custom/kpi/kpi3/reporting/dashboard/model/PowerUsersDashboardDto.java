package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

import java.util.List;
import java.util.Set;

public class PowerUsersDashboardDto {
    private PowerUsersSummaryDto summary;

    private Set<JobExecutionDto> jobs;

    private List<DashboardBreakdownDto> jobsByCompany;

    private List<DashboardBreakdownDto> clearedItemsByCompany;

    private List<DashboardBreakdownDto> matchingRateByCompany;

    private List<ClearingTypeStatusDto> statusByClearingType;

    public PowerUsersSummaryDto getSummary() {
        return summary;
    }

    public void setSummary(
            PowerUsersSummaryDto summary) {
        this.summary = summary;
    }

    public Set<JobExecutionDto> getJobs() {
        return jobs;
    }

    public void setJobs(Set<JobExecutionDto> jobs) {
        this.jobs = jobs;
    }

    public List<DashboardBreakdownDto> getJobsByCompany() {
        return jobsByCompany;
    }

    public void setJobsByCompany(List<DashboardBreakdownDto> jobsByCompany) {
        this.jobsByCompany = jobsByCompany;
    }

    public List<DashboardBreakdownDto> getClearedItemsByCompany() {
        return clearedItemsByCompany;
    }

    public void setClearedItemsByCompany(List<DashboardBreakdownDto> clearedItemsByCompany) {
        this.clearedItemsByCompany = clearedItemsByCompany;
    }

    public List<DashboardBreakdownDto> getMatchingRateByCompany() {
        return matchingRateByCompany;
    }

    public void setMatchingRateByCompany(List<DashboardBreakdownDto> matchingRateByCompany) {
        this.matchingRateByCompany = matchingRateByCompany;
    }

    public List<ClearingTypeStatusDto> getStatusByClearingType() {
        return statusByClearingType;
    }

    public void setStatusByClearingType(List<ClearingTypeStatusDto> statusByClearingType) {
        this.statusByClearingType = statusByClearingType;
    }
}
