package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model;

import java.util.Set;

public class DashboardAccess {

    private final String userName;
    private final Role role;
    private final Set<String> companyCodes;

    public DashboardAccess(
            String userName,
            Role role,
            Set<String> companyCodes) {

        this.userName = userName;
        this.role = role;
        this.companyCodes = companyCodes;
    }

    public String getUserName() {
        return userName;
    }

    public Role getRole() {
        return role;
    }

    public Set<String> getCompanyCodes() {
        return companyCodes;
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public boolean hasCompanyAccess(String companyCode) {
        return isAdmin() || companyCodes.contains(companyCode);
    }

    public boolean isFullAccess(){
        return isAdmin();
    }
}
