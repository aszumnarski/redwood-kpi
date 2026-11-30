package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider;

import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.api.model.Table;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.MasterTableDefinition;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.completeness.MasterTableDefinitionRepository;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardAccess;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardFilter;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardInitDto;
import com.redwood.scheduler.infrastructure.logging.api.Logger;

import java.util.*;
import java.util.stream.Collectors;

public class DashboardInitProvider {

    public DashboardInitDto getInit(SchedulerSession session, DashboardFilter filter, Logger log) {

        DashboardInitDto dto = new DashboardInitDto();
        dto.setAvailableCompanyCodes(loadAvailableCompanyCodes(session,filter.getAccess()));
        Map<String, List<String>> periods = loadAvailablePeriods(session);

        if (periods.isEmpty()) throw new IllegalStateException("No KPI3 reporting tables found");


        dto.setAvailableFiscalPeriods(periods);
        dto.setAvailableFiscalYears(new ArrayList<>(periods.keySet()));


        String defaultFiscalYear =
                periods.keySet()
                        .stream()
                        .max(String::compareTo)
                        .orElseThrow();

        String defaultFiscalPeriod =
                periods.get(defaultFiscalYear)
                        .stream()
                        .max(String::compareTo)
                        .orElseThrow();
        dto.setDefaultFiscalPeriod(defaultFiscalPeriod);
        dto.setDefaultFiscalYear(defaultFiscalYear);
        dto.setPowerUser(filter.getAccess().isAdmin());

        return dto;
    }

    private Map<String, List<String>> loadAvailablePeriods(
            SchedulerSession session) {

        final String PERIODS_QUERY = """
            select *
            from Table
            where Name like 'KPI3_JOB_REPORTING_%'
            """;

        Map<String, List<String>> periods = new TreeMap<>();

        session.executeObjectQuery(Table.TYPE, PERIODS_QUERY)
                .forEach(table -> {

                    String[] parts = table.getName().split("_");

                    if (parts.length != 5) return;

                    String fiscalYear = parts[3];
                    String fiscalPeriod = parts[4];

                    periods.computeIfAbsent(fiscalYear, key -> new ArrayList<>()).add(fiscalPeriod);
                });

        periods.values().forEach(list -> list.sort(String::compareTo));

        return periods;
    }

    private List<String> loadAvailableCompanyCodes(SchedulerSession session, DashboardAccess access) {

        List<String> configuredCompanies = loadConfiguredCompanyCodes(session);

        if (access.isAdmin()) return configuredCompanies;

        return configuredCompanies.stream().filter(access.getCompanyCodes()::contains).collect(Collectors.toList());
    }

    private List<String> loadConfiguredCompanyCodes(
            SchedulerSession session) {

        return new MasterTableDefinitionRepository()
                .loadConfigurations(session)
                .stream()
                .map(MasterTableDefinition::getCompanyCode)
                .distinct()
                .sorted().collect(Collectors.toList());
    }



}