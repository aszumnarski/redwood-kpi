package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider;

import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.api.model.TableValue;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.DashboardAccess;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.Role;

import java.util.Arrays;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.Collectors;

public class DashboardAccessProvider {

    private static final String ACCESS_QUERY = """
            select tv.*
            from TableValue tv
            join Table t on tv.Table = t.UniqueId
            where t.Name = 'CUS_CLEARING_DASHBOARD_USER_ACCESS'
              and tv.Key = ?
            """;

    private Iterator<TableValue> getAccessParameters(SchedulerSession session,String userName){
        return session.executeObjectQuery(TableValue.TYPE, ACCESS_QUERY, userName).iterator();
    }

    public DashboardAccess getAccess(SchedulerSession session, String userName) throws SecurityException {
        Iterator<TableValue> parameters = getAccessParameters(session,userName);
        if (!parameters.hasNext()) {
            throw new SecurityException("User " + userName + " does not have access to KPI Dashboard");
        }

        Role role = null;
        Set<String> companyCodes = Set.of();

        while (parameters.hasNext()){
            TableValue tv = parameters.next();
            switch (tv.getColumnName()){
                case "role" -> role = parseRole(tv.getColumnValue(), userName);
                case "companyCodes" -> companyCodes = parseCompanyCodes(tv.getColumnValue());
                default -> {
                }

            }
        }

        return new DashboardAccess(userName, role, companyCodes);
    }

    private Role parseRole(String roleValue, String userName) {

        if (roleValue == null || roleValue.isBlank()) {
            throw new IllegalStateException("Missing role configuration for user " + userName);
        }

        try {
            return Role.valueOf(roleValue.trim().toUpperCase());
        }
        catch (IllegalArgumentException ex) {
            throw new IllegalStateException(
                    "Invalid role '" + roleValue + "' configured for user " + userName
                            + ". Supported values are: " + Arrays.toString(Role.values()), ex);
        }
    }

    private Set<String> parseCompanyCodes(String companyCodes) {

        if (companyCodes == null || companyCodes.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(companyCodes.split(","))
                .map(String::trim)
                .filter(code -> !code.isBlank())
                .collect(Collectors.toSet());
    }
}