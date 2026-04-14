package com.micro.teammanagement.assignments.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public class UpdateAssignmentRequest {

    private UUID teamId;
    private UUID employeeId;

    @Size(max = 160)
    private String responsibility;
    private boolean responsibilitySet;

    @DecimalMin(value = "0", inclusive = true)
    @DecimalMax(value = "1", inclusive = true)
    private Double allocation;
    private boolean allocationSet;

    private LocalDate startDate;
    private boolean startDateSet;

    private LocalDate endDate;
    private boolean endDateSet;

    public UUID getTeamId() {
        return teamId;
    }

    public void setTeamId(UUID teamId) {
        this.teamId = teamId;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(UUID employeeId) {
        this.employeeId = employeeId;
    }

    public String getResponsibility() {
        return responsibility;
    }

    @JsonSetter(nulls = Nulls.SET)
    public void setResponsibility(String responsibility) {
        this.responsibilitySet = true;
        this.responsibility = responsibility;
    }

    public boolean isResponsibilitySet() {
        return responsibilitySet;
    }

    public Double getAllocation() {
        return allocation;
    }

    @JsonSetter(nulls = Nulls.SET)
    public void setAllocation(Double allocation) {
        this.allocationSet = true;
        this.allocation = allocation;
    }

    public boolean isAllocationSet() {
        return allocationSet;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    @JsonSetter(nulls = Nulls.SET)
    public void setStartDate(LocalDate startDate) {
        this.startDateSet = true;
        this.startDate = startDate;
    }

    public boolean isStartDateSet() {
        return startDateSet;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    @JsonSetter(nulls = Nulls.SET)
    public void setEndDate(LocalDate endDate) {
        this.endDateSet = true;
        this.endDate = endDate;
    }

    public boolean isEndDateSet() {
        return endDateSet;
    }
}
