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

import java.io.IOException;
import java.text.ParseException;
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
        TRENDS,
        UNKNOWN
    }

    private final DashboardAccessProvider dashboardAccessProvider = new DashboardAccessProvider();
    private final CoverageDashboardProvider coverageDashboardProvider = new CoverageDashboardProvider();
    private final PowerUsersDashboardProvider powerUsersDashboardProvider = new PowerUsersDashboardProvider();
    private final CoverageDetailsProvider coverageDetailsProvider = new CoverageDetailsProvider();
    private final CoverageSummaryProvider coverageSummaryProvider = new CoverageSummaryProvider();
    private final DashboardInitProvider dashboardInitProvider = new DashboardInitProvider();
    private final TrendDashboardProvider trendDashboardProvider = new TrendDashboardProvider();

    public void execute(
            SchedulerSession session,
            ExtensionPointHttpServletRequest request,
            ExtensionPointHttpServletResponse response,
            String userName,
            Logger log) {

        try {

            String method = request.getMethod();
            ExtensionParameters params = request.getParameters();
            String path = normalizePath(request.getPathInfo());

            if ("GET".equals(method)) {
                handleGet(session, params, response, path, userName, log);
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

    private void handleGet(SchedulerSession session, ExtensionParameters params, ExtensionPointHttpServletResponse response, String path, String userName, Logger log)
            throws Exception {

        GetRoute route = resolveGetRoute(path);

        DashboardAccess access = getAccess(session, userName, route);

        DashboardFilter filter = getFilter(params,access);

        switch (route) {
            case UI -> handleUi(session, response, log);
            case INIT -> handleInit(session, response, filter, log);
            case COVERAGE_DASHBOARD -> handleCoverageDashboard(session, response, filter, log);
            case COVERAGE_DETAILS -> handleCoverageDetails(session, response, filter, log);
            case SUMMARY -> handleSummaryDashboard(session, response, filter, log);
            case DETAILS -> handleDetailsDashboard(session, response, filter, log);
            case TRENDS -> handleTrendsDashboard(session, response, filter, log);
            case UNKNOWN -> writeBadRequest(response, "Unknown endpoint: " + path);
        }
    }

    private void handleTrendsDashboard(SchedulerSession session, ExtensionPointHttpServletResponse response,
                                       DashboardFilter filter, Logger log) throws IOException, ParseException {

        TrendDto details = trendDashboardProvider.getDashboard(session, filter, log);

        response.setStatus(200);

        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), details);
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
            case "/trends/dashboard" -> GetRoute.TRENDS;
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

    private DashboardFilter getFilter(ExtensionParameters params,DashboardAccess access){
        DashboardFilter filter = new DashboardFilter();

        String fiscalYear = params.getParameter("fiscalYear");
        String fiscalPeriod = params.getParameter("fiscalPeriod");

        String period = null;

        if (fiscalYear != null && fiscalPeriod != null) {

            period = "FY" + fiscalYear + "P" + fiscalPeriod;
        }

        String companyCode = params.getParameter("companyCode");
        String accountItem = params.getParameter("accountItem");

        String view = params.getParameter("view");

        filter.setPeriod(period);
        filter.setCompanyCode(companyCode);
        filter.setAccountItem(accountItem);
        filter.setAccess(access);
        filter.setView(view == null ? "daily" : view.toLowerCase());


        return filter;

    }

    private DashboardAccess getAccess(SchedulerSession session, String userName, GetRoute route) {

        if (route == GetRoute.UI) return null;

        return dashboardAccessProvider.getAccess(session, userName);
    }

    private void handleInit(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response, DashboardFilter filter,
            Logger log) throws Exception {

        DashboardInitDto init = dashboardInitProvider.getInit(session, filter, log);

        response.setStatus(200);

        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), init);
    }

    private void handleCoverageDetails(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response,
            DashboardFilter filter,
            Logger log) throws Exception {

        CoverageDetailsDto details = coverageDetailsProvider.getDetails(session, filter, log);

        response.setStatus(200);

        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), details);
    }

    private void handleCoverageDashboard(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response,
            DashboardFilter filter,
            Logger log) throws Exception {

        CoverageDashboardDto dashboard = coverageDashboardProvider.getDashboard(session, filter, log);

        response.setStatus(200);
        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), dashboard);
    }

    private void handleSummaryDashboard(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response,
            DashboardFilter filter,
            Logger log) throws Exception {

        List<SummaryMetricsDto> details = coverageSummaryProvider.getPeriodSummary(session, filter, log);

        response.setStatus(200);
        response.setContentType("application/json; charset=UTF-8");

        MAPPER.writeValue(response.getWriter(), details);
    }

    private void handleDetailsDashboard(
            SchedulerSession session,
            ExtensionPointHttpServletResponse response,
            DashboardFilter filter,
            Logger log) throws Exception {

        PowerUsersDashboardDto dashboard = powerUsersDashboardProvider.getDashboard(session, filter, log);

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