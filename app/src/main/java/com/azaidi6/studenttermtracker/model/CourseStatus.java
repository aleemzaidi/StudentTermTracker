package com.azaidi6.studenttermtracker.model;

public enum CourseStatus {

    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String status;

    CourseStatus(String status) {
        this.status = status;
    }

    public String getValue()
    {
        return status;
    }

    public static CourseStatus fromString(String string) {
        if(string != null) {
            for (CourseStatus status: CourseStatus.values()) {
                if(string.equalsIgnoreCase(status.status)) {
                    return status;
                }
            }
        }
        return null;
    }
}
