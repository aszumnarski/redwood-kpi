package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.redwood.scheduler.api.model.SchedulerSession;
import com.redwood.scheduler.api.scripting.variables.ExtensionParameters;
import com.redwood.scheduler.api.scripting.variables.ExtensionPointHttpServletRequest;
import com.redwood.scheduler.api.scripting.variables.ExtensionPointHttpServletResponse;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.config.ClearingDashboardConfig;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.config.ClearingDashboardConfigService;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.config.DocumentTextReader;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.*;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.provider.*;
import com.redwood.scheduler.infrastructure.logging.api.Logger;

import java.util.List;

public class DashboardController {

    private static final ObjectMapper MAPPER = new ObjectMapper().setSerializationInclusion(JsonInclude.Include.NON_NULL);

    private enum GetRoute {
        UI,
        INIT,
        COVERAGE_DASHBOARD,
        COVERAGE_DETAILS,
        SUMMARY,
        DETAILS,
        UNKNOWN
    }

    private final DashboardAccessProvider dashboardAccessProvider = new DashboardAccessProvider();
    private final CoverageDashboardProvider coverageDashboardProvider = new CoverageDashboardProvider();
    private final PowerUsersDashboardProvider powerUsersDashboardProvider = new PowerUsersDashboardProvider();
    private final CoverageDetailsProvider coverageDetailsProvider = new CoverageDetailsProvider();
    private final CoverageSummaryProvider coverageSummaryProvider = new CoverageSummaryProvider();
    private final DashboardInitProvider dashboardInitProvider = new DashboardInitProvider();

    public void execute(
            SchedulerSession session,
            ExtensionPointHttpServletRequest request,
            ExtensionPointHttpServletResponse response,
            String userName,
            Logger log) {

        try {

            String method = request.getMethod();
            String path = normalizePath(request.getPathInfo());

            if ("GET".equals(method)) {
                handleGet(session, request, response, path, userName, log);
                return;
            }

            response.setStatus(405);


        } catch (SecurityException e) {

            log.error("Security issue", e);

            try {
                response.setStatus(403);
                response.setContentType("application/json");

                response.getWriter().println(errorJson(e));
            } catch (Exception ignored) {

            }

        } catch (Exception e) {

            log.error("Coverage controller failed", e);

            try {
                response.setStatus(500);
                response.setContentType("application/json");

                response.getWriter().println(errorJson(e));
            } catch (Exception ignored) {
            }
        }
    }

    private String errorJson(Exception e) {
        return "{\"error\":\"" + escape(e.getMessage()) + "\"}";
    }

    private void handleGet(SchedulerSession session, ExtensionPointHttpServletRequest request, ExtensionPointHttpServletResponse response, String path, String userName, Logger log)
            throws Exception {

        GetRoute route = resolveGetRoute(path);

        DashboardAccess access = getAccess(session, userName, route);

        switch (route) {
            case UI -> handleUi(session, response, log);
            case INIT -> handleInit(session, response, access, log);
            case COVERAGE_DASHBOARD -> handleCoverageDashboard(session, request, response, access, log);
            case COVERAGE_DETAILS -> handleCoverageDetails(session, request, response, access, log);
            case SUMMARY -> handleSummaryDashboard(session, request, response, access, log);
            case DETAILS -> handleDetailsDashboard(session, request, response, access, log);
            default -> writeBadRequest(response, "Unknown endpoint: " + path);
        }
    }

    private GetRoute resolveGetRoute(String path) {

        String apiPath = stripRestPrefix(path);

        return switch (apiPath) {
            case "/" -> GetRoute.UI;
            case "/init" -> GetRoute.INIT;
            case "/coverage/dashboard" -> GetRoute.COVERAGE_DASHBOARD;
            case "/coverage/details" -> GetRoute.COVERAGE_DETAILS;
            case "/summary/dashboard" -> GetRoute.SUMMARY;
            case "/details/dashboard" -> GetRoute.DETAILS;
            default -> GetRoute.UNKNOWN;
        };
    }

    private String stripRestPrefix(String path) {
        if("/".equals(path)) return "/";
        if ("/rest".equals(path)) {
            return "/";
        }
        return path.substring("/rest".length());
    }

    private DashboardAccess getAccess(SchedulerSession session, String userName, GetRoute route) {

        if (route == GetRoute.UI) return null;

        return dashboardAccessProvider.getAccess(session, userName);
    }

    private void handleInit(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response, DashboardAccess access,
            Logger log) throws Exception {

        DashboardInitDto init = dashboardInitProvider.getInit(session, access, log);

        response.setStatus(200);

        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), init);
    }

    private void handleCoverageDetails(
            SchedulerSession session,
            ExtensionPointHttpServletRequest request,
            ExtensionPointHttpServletResponse response,
            DashboardAccess access,
            Logger log) throws Exception {

        ExtensionParameters params = request.getParameters();

        String fiscalYear = params.getParameter("fiscalYear");
        String fiscalPeriod = params.getParameter("fiscalPeriod");

        String period = "FY" + fiscalYear + "P" + fiscalPeriod;

        String companyCode = params.getParameter("companyCode");
        String accountItem = params.getParameter("accountItem");


        CoverageDetailsDto details = coverageDetailsProvider.getDetails(session, period, companyCode, accountItem, access, log);

        response.setStatus(200);

        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), details);
    }

    private void handleCoverageDashboard(
            SchedulerSession session,
            ExtensionPointHttpServletRequest request,
            ExtensionPointHttpServletResponse response,
            DashboardAccess access,
            Logger log) throws Exception {

        ExtensionParameters params = request.getParameters();

        //String period = params == null ? null : params.getParameter("period");

        String fiscalYear = params.getParameter("fiscalYear");
        String fiscalPeriod = params.getParameter("fiscalPeriod");

        String period = "FY" + fiscalYear + "P" + fiscalPeriod;

        CoverageDashboardDto dashboard = coverageDashboardProvider.getDashboard(session, period, log);

        response.setStatus(200);
        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), dashboard);
    }

    private void handleSummaryDashboard(
            SchedulerSession session,
            ExtensionPointHttpServletRequest request,
            ExtensionPointHttpServletResponse response,
            DashboardAccess access,
            Logger log) throws Exception {

        ExtensionParameters params = request.getParameters();

        String period = params.getParameter("period");

        List<SummaryMetricsDto> details = coverageSummaryProvider.getPeriodSummary(session, period, log);

        response.setStatus(200);
        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), details);
    }

    private void handleDetailsDashboard(
            SchedulerSession session,
            ExtensionPointHttpServletRequest request,
            ExtensionPointHttpServletResponse response,
            DashboardAccess access,
            Logger log) throws Exception {

        ExtensionParameters params = request.getParameters();

        String fiscalYear = params.getParameter("fiscalYear");
        String fiscalPeriod = params.getParameter("fiscalPeriod");

        String period = "FY" + fiscalYear + "P" + fiscalPeriod;

        String companyCode = params.getParameter("companyCode");

        if (!access.hasCompanyAccess(companyCode)) {
            throw new SecurityException("User does not have access to company " + companyCode);
        }

        String accountItem = params.getParameter("accountItem");

        PowerUsersDashboardDto dashboard = powerUsersDashboardProvider.getDashboard(session, period, log);

        response.setStatus(200);
        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), dashboard);
    }

    private void handleUi(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response, Logger log)
            throws Exception {

        response.setStatus(200);
        response.setContentType("text/html; charset=UTF-8");

        response.getWriter().println(loadHtml(session));
    }

    private String loadHtml(SchedulerSession session) throws Exception {
        ClearingDashboardConfig config = new ClearingDashboardConfigService().load(session);

        String html = DocumentTextReader.readDocument(session, config.getHtml());

        return html.replace("{JS_PATH}", normalizeDocPath(config.getJs()));
    }

    private String normalizeDocPath(String path) {
        if (path.startsWith("doc:")) {
            return "doc/" + path.substring(4);
        }
        return path;
    }

    private void writeBadRequest(
            ExtensionPointHttpServletResponse response,
            String message) {

        try {
            response.setStatus(400);
            response.setContentType("application/json");

            response.getWriter().println("{\"error\":\"" + escape(message) + "\"}");
        } catch (Exception ignored) {
        }
    }

    private String normalizePath(
            String path) {

        if (path == null || path.isBlank()) {
            return "/";
        }

        if (!path.startsWith("/")) {
            path = "/" + path;
        }

        if (path.endsWith("/") && path.length() > 1) {

            path = path.substring(0, path.length() - 1);
        }

        return path;
    }

    private String escape(String value) {

        return value == null ? "" : value.replace("\"", "\\\"");
    }
}