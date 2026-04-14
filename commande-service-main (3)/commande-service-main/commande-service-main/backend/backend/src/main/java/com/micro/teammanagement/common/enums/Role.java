package com.micro.teammanagement.common.enums;

public enum Role {
    ADMIN,
    MANAGER,
    EMPLOYEE,
    USER;

    public boolean isManagerLike() {
        return this == ADMIN || this == MANAGER;
    }
}
