package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider;

import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.*;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.DashboardContextFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.JobExecutionMapper;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.SummaryMapper;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.TrendMapper;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.model.JobReportingRecord;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.summary.model.ReportingRecord;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.summary.repository.ReportingRepository;
import com.redwood.scheduler.infrastructure.logging.api.Logger;

import java.text.ParseException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class CoverageDetailsProvider {
    private final DashboardContextProvider contextProvider = new DashboardContextProvider();
    private final DashboardContextFilter contextFilter = new DashboardContextFilter();
    private final SummaryMapper summaryMapper = new SummaryMapper();
    private final ReportingRepository reportingRepository = new ReportingRepository();
    private final JobExecutionMapper jobExecutionMapper = new JobExecutionMapper();
    private final TrendMapper trendMapper = new TrendMapper();
    private final CoverageDashboardProvider coverageDashboardProvider = new CoverageDashboardProvider();

    private static final Map<String, List<ReportingRecord>> SUMMARY_CACHE = new ConcurrentHashMap<>();

    public CoverageDetailsDto getDetails(SchedulerSession session, DashboardFilter filter, Logger log) throws ParseException {
        if (filter.getCompanyCode() == null || filter.getAccountItem() == null || filter.getPeriod() == null || filter.getPeriod().isBlank()) {
            throw new IllegalArgumentException("period, companyCode and accountItem are required");
        }

        validateCompanyAccess(filter.getCompanyCode(), filter.getAccess());

        DashboardContext context = contextProvider.getContext(session, filter, log);

        DashboardContext filteredContext = contextFilter.apply(context, filter);

        CoverageDashboardDto dashboard = coverageDashboardProvider.getDashboard(session, filter, log);

        CoverageViewRowDto coverage = findCoverageRow(dashboard.getCoverageRows(),filter.getCompanyCode(),filter.getAccountItem());

        List<JobExecutionDto> history = buildHistory(filteredContext.getJobReportingRecords(),filter.getCompanyCode(),filter.getAccountItem(),filter.getPeriod());

        SummaryMetricsDto summary = loadSummaryMetrics(session,filter.getPeriod(),filter.getCompanyCode(),filter.getAccountItem());

        TrendDto trend;

        if ("weekly".equalsIgnoreCase(filter.getView())) {

            trend = trendMapper.mapWeekly(history);

        } else {

            trend = trendMapper.mapDaily(history);
        }

        if(summary == null) summary = buildSummaryFromHistory(history);

        CoverageDetailsDto result = new CoverageDetailsDto();

        result.setCoverage(coverage);
        result.setSummary(summary);
        result.setJobHistory(history);
        result.setTrend(trend);

        return result;

    }

    private void validateCompanyAccess(String companyCode, DashboardAccess access) {

        if (!access.hasCompanyAccess(companyCode)) {
            throw new SecurityException("Access denied to company " + companyCode);
        }
    }

    private List<JobExecutionDto> buildHistory(Set<JobReportingRecord> jobReportingRecords, String companyCode, String accountItem, String period) {
        return jobReportingRecords.stream()
                .filter(r -> companyCode.equals(r.getCompanyCode()))
                .filter(r -> accountItem.equals(r.getAccountItem()))
                .map(r -> jobExecutionMapper.toJobExecutionRow(r, period))
                .toList();
    }

    private CoverageViewRowDto findCoverageRow(List<CoverageViewRowDto> coverageRows, String companyCode, String accountItem) {
        return coverageRows.stream()
                .filter(r -> companyCode.equals(r.getCompanyCode()))
                .filter(r -> accountItem.equals(r.getAccountItem()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Coverage row not found for " + companyCode + "/" + accountItem));
    }

    private SummaryMetricsDto loadSummaryMetrics(SchedulerSession session,String period,String companyCode, String accountItem){
        List<ReportingRecord> records = getReportingRecords(session, period);
        ReportingRecord record =
                records.stream()
                        .filter(r -> companyCode.equals(r.getCompanyCode()))
                        .filter(r -> accountItem.equals(r.getAccountGroup()))
                        .findFirst()
                        .orElse(null);

        return record == null ? null : summaryMapper.map(record);
    }

    private SummaryMetricsDto buildSummaryFromHistory(List<JobExecutionDto> history) {
        if(history == null || history.isEmpty()) return null;
        return summaryMapper.map(history);
    }

    private List<ReportingRecord> getReportingRecords(SchedulerSession session, String period) {

        List<ReportingRecord> cached = SUMMARY_CACHE.get(period);

        if (cached != null) return cached;

        List<ReportingRecord> records = reportingRepository.findByPeriod(session, period);

        SUMMARY_CACHE.put(period, records);

        return records;
    }
}
