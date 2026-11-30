package com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.service;

import com.redwood.scheduler.api.date.DateTimeZone;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.dashboard.model.JobExecutionDto;
import com.redwood.scheduler.custom.kpi.kpi3.reporting.detail.model.JobReportingRecord;

import java.util.List;
import java.util.Set;

public class JobExecutionMapper {

    public List<JobExecutionDto> map(
            Set<JobReportingRecord> records,
            String period) {

        return records.stream()
                .map(record -> toJobExecutionRow(record, period))
                .toList();
    }

    public JobExecutionDto toJobExecutionRow(
            JobReportingRecord record,
            String period) {

        JobExecutionDto dto = new JobExecutionDto();

        dto.setPeriod(period);
        dto.setCompanyCode(record.getCompanyCode());
        dto.setAccountItem(record.getAccountItem());
        dto.setAccountType(record.getAccountType());
        dto.setClearingType(record.getClearingType());
        dto.setJobId(record.getJobId());
        dto.setJobName(record.getJobName());
        dto.setRunDate(toISODate(record.getRunDate()));
        dto.setScheduleDate(toISODate(record.getScheduleDate()));
        dto.setStatus(record.getStatus());
        dto.setErrorDescription(record.getErrorDescription());
        dto.setUserIds(record.getUserIds());
        dto.setLinkId(record.getLinkId());
        dto.setOpenItems(record.getCounts().getOpen());
        dto.setProposedItems(record.getCounts().getProposed());
        dto.setClearedItems(record.getCounts().getCleared());
        dto.setErrorItems(record.getCounts().getErrors());
        dto.setMatchingRate(record.getMatchingRate());
        dto.setMatchedClearedRate(record.getMatchedClearRate());
        dto.setClearingRate(record.getClearingRate());

        return dto;
    }

    String toISODate(DateTimeZone dateTimeZone){
        if (dateTimeZone == null) return "";
        return dateTimeZone.toFormattedString("yyyy-MM-dd");
    }
}