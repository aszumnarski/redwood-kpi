package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

public class DashboardFilter {

    private String period;

    private String companyCode;

    private String accountItem;

    private String accountType;

    private String clearingType;

    private String view;

    private DashboardAccess access;

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public String getCompanyCode() {
        return companyCode;
    }

    public void setCompanyCode(String companyCode) {
        this.companyCode = companyCode;
    }

    public String getAccountItem() {
        return accountItem;
    }

    public void setAccountItem(String accountItem) {
        this.accountItem = accountItem;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getClearingType() {
        return clearingType;
    }

    public void setClearingType(String clearingType) {
        this.clearingType = clearingType;
    }

    public String getView() {
        return view;
    }

    public void setView(String view) {
        this.view = view;
    }

    public DashboardAccess getAccess() {
        return access;
    }

    public void setAccess(DashboardAccess access) {
        this.access = access;
    }
}
