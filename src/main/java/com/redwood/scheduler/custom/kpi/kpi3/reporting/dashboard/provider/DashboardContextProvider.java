package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider;

import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.MasterTableDefinitionRepository;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.ReconConfiguration;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.ReconConfigurationProvider;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.ReconConfigurationRepository;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.coverage.model.ScheduledCoverageEntry;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.coverage.repository.ScheduledCoverageRepository;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardAccess;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardContext;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.model.JobReportingRecord;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.repository.JobReportingRepository;
import com.redwood.scheduler.infrastructure.logging.api.Logger;

import java.text.ParseException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class DashboardContextProvider {

    private static final Map<String, DashboardContext> CACHE = new ConcurrentHashMap<>();

    private final MasterTableDefinitionRepository masterTableDefinitionRepository = new MasterTableDefinitionRepository();
    private final ReconConfigurationRepository reconConfigurationRepository = new ReconConfigurationRepository();
    private final ReconConfigurationProvider reconConfigurationProvider = new ReconConfigurationProvider(masterTableDefinitionRepository, reconConfigurationRepository);
    private final JobReportingRepository jobReportingRepository = new JobReportingRepository();
    private final ScheduledCoverageRepository scheduledCoverageRepository = new ScheduledCoverageRepository();

    public DashboardContext getContext(SchedulerSession session, DashboardFilter filter, Logger log) throws ParseException {
        DashboardContext context = getRawContext(session, filter.getPeriod(), log);
        return applyAccess(context, filter.getAccess());
    }

    private DashboardContext getRawContext(SchedulerSession session, String period, Logger log) throws ParseException {


        DashboardContext cached = CACHE.get(period);

        if (cached != null) {

            log.info("Dashboard context cache hit for period " + period);
            return cached;
        }

        log.info("Dashboard context cache miss for period " + period);

        DashboardContext context = buildContext(session, period, log);

        CACHE.put(period, context);

        return context;
    }



    private DashboardContext applyAccess(DashboardContext context, DashboardAccess access)
    {
        if (access.isFullAccess()) return context;

        Set<JobReportingRecord> records = filterRecords(context.getJobReportingRecords(), access);
        Set<ReconConfiguration> configurations = filterConfigurations(context.getConfigurations(), access);
        Set<ScheduledCoverageEntry> entries = filterScheduledEntries(context.getScheduledEntries(), access);

        return new DashboardContext(context.getPeriod(), configurations, records, entries);
    }

    private Set<JobReportingRecord> filterRecords(Set<JobReportingRecord> records, DashboardAccess access)
    {
        return records.stream().filter(record -> access.hasCompanyAccess(record.getCompanyCode())).collect(Collectors.toSet());
    }

    private Set<ReconConfiguration> filterConfigurations(Set<ReconConfiguration> configurations, DashboardAccess access)
    {
        return configurations.stream().filter(configuration -> access.hasCompanyAccess(configuration.getCompanyCode())).collect(Collectors.toSet());
    }

    private Set<ScheduledCoverageEntry> filterScheduledEntries(Set<ScheduledCoverageEntry> entries, DashboardAccess access)
    {
        return entries.stream().filter(entry -> access.hasCompanyAccess(entry.key().getCompanyCode())).collect(Collectors.toSet());
    }

    private DashboardContext buildContext(SchedulerSession session, String period, Logger log) throws ParseException {

        Set<ReconConfiguration> configurations = reconConfigurationProvider.loadReconConfigurations(session, log);
        Set<JobReportingRecord> records = jobReportingRepository.findByPeriod(session, period, log);
        Set<ScheduledCoverageEntry> scheduledEntries = scheduledCoverageRepository.findCoveredConfigurations(session, log);

        return new DashboardContext(period,configurations,records,scheduledEntries);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public static int size() {
        return CACHE.size();
    }


}
