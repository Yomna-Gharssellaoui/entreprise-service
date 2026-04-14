package com.micro.teammanagement.teams.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public class UpdateTeamRequest {

    @Size(max = 120)
    private String name;

    @Size(max = 2048)
    private String description;
    private boolean descriptionSet;

    private UUID managerId;
    private Boolean clearManager;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    @JsonSetter(nulls = Nulls.SET)
    public void setDescription(String description) {
        this.descriptionSet = true;
        this.description = description;
    }

    public boolean isDescriptionSet() {
        return descriptionSet;
    }

    public UUID getManagerId() {
        return managerId;
    }

    public void setManagerId(UUID managerId) {
        this.managerId = managerId;
    }

    public Boolean getClearManager() {
        return clearManager;
    }

    public void setClearManager(Boolean clearManager) {
        this.clearManager = clearManager;
    }
}
