package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider;

import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardContext;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.JobExecutionDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.TrendDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.DashboardContextFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.JobExecutionMapper;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service.TrendMapper;
import com.redwood.scheduler.infrastructure.logging.api.Logger;

import java.text.ParseException;
import java.util.List;


public class TrendDashboardProvider {

    private final DashboardContextProvider contextProvider = new DashboardContextProvider();
    private final DashboardContextFilter contextFilter = new DashboardContextFilter();
    private final JobExecutionMapper executionMapper = new JobExecutionMapper();
    private final TrendMapper mapper = new TrendMapper();

    public TrendDto getDashboard(
            SchedulerSession session,
            DashboardFilter filter,
            Logger log) throws ParseException {

        DashboardContext context = contextProvider.getContext(session, filter, log);

        DashboardContext filteredContext = contextFilter.apply(context, filter);

        List<JobExecutionDto> history = executionMapper.map(filteredContext.getJobReportingRecords(), filter.getPeriod());


        if ("weekly".equalsIgnoreCase(filter.getView())) {

            return mapper.mapWeekly(history);

        } else {

            return mapper.mapDaily(history);
        }

    }
}