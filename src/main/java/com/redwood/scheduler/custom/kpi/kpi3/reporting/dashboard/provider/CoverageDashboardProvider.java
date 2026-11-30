package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider;

import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.coverage.model.CoverageReport;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.coverage.service.CoverageBuilderService;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.CoverageDashboardDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardContext;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.CoverageDashboardBuilder;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.DashboardContextFilter;
import com.redwood.scheduler.infrastructure.logging.api.Logger;

import java.text.ParseException;

public class CoverageDashboardProvider {

    private final DashboardContextProvider contextProvider = new DashboardContextProvider();
    private final DashboardContextFilter contextFilter = new DashboardContextFilter();
    private final CoverageBuilderService coverageBuilderService = new CoverageBuilderService();
    private final CoverageDashboardBuilder coverageDashboardBuilder = new CoverageDashboardBuilder();

    public CoverageDashboardDto getDashboard(SchedulerSession session, DashboardFilter filter, Logger log) throws ParseException {

        DashboardContext context = contextProvider.getContext(session, filter, log);

        DashboardContext filteredContext = contextFilter.apply(context, filter);

        CoverageReport report = coverageBuilderService.build(filteredContext.getConfigurations(), filteredContext.getJobReportingRecords(), filteredContext.getScheduledEntries());

        CoverageDashboardDto dto = new CoverageDashboardDto();

        dto.setSummary(coverageDashboardBuilder.buildSummary(report));
        dto.setCoverageRows(coverageDashboardBuilder.buildCoverageRows(report));

        return dto;
    }
}
