package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class DashboardInitDto {

    private String defaultFiscalYear;

    private String defaultFiscalPeriod;

    private List<String> availableFiscalYears;

    private Map<String, List<String>> availableFiscalPeriods;

    private List<String> availableCompanyCodes;

    private boolean powerUser;

    public String getDefaultFiscalYear() {
        return defaultFiscalYear;
    }

    public void setDefaultFiscalYear(String defaultFiscalYear) {
        this.defaultFiscalYear = defaultFiscalYear;
    }

    public String getDefaultFiscalPeriod() {
        return defaultFiscalPeriod;
    }

    public void setDefaultFiscalPeriod(String defaultFiscalPeriod) {
        this.defaultFiscalPeriod = defaultFiscalPeriod;
    }

    public List<String> getAvailableFiscalYears() {
        return availableFiscalYears;
    }

    public void setAvailableFiscalYears(List<String> availableFiscalYears) {
        this.availableFiscalYears = availableFiscalYears;
    }

    public Map<String, List<String>> getAvailableFiscalPeriods() {
        return availableFiscalPeriods;
    }

    public void setAvailableFiscalPeriods(Map<String, List<String>> availableFiscalPeriods) {
        this.availableFiscalPeriods = availableFiscalPeriods;
    }

    public List<String> getAvailableCompanyCodes() {
        return availableCompanyCodes;
    }

    public void setAvailableCompanyCodes(List<String> availableCompanyCodes) {
        this.availableCompanyCodes = availableCompanyCodes;
    }

    public boolean isPowerUser() {
        return powerUser;
    }

    public void setPowerUser(boolean powerUser) {
        this.powerUser = powerUser;
    }
}
