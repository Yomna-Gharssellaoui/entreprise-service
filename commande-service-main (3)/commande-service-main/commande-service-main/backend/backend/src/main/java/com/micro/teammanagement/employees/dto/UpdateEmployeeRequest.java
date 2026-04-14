package com.micro.teammanagement.employees.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.micro.teammanagement.common.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public class UpdateEmployeeRequest {

    @Size(max = 80)
    private String firstName;

    @Size(max = 80)
    private String lastName;

    @Email
    @Size(max = 180)
    private String email;

    private Role role;

    @JsonAlias("isActive")
    private Boolean active;

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
