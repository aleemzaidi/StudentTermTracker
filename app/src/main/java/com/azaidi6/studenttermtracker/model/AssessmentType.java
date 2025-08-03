package com.azaidi6.studenttermtracker.model;

public enum AssessmentType {

    OBJECTIVE("Objective Assessment"),
    PERFORMANCE("Performance Assessment"),
    PRE_ASSESSMENT("Pre Assessment");

    private final String type;

    AssessmentType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }

    public static AssessmentType fromString(String string) {
        if(string != null) {
            for (AssessmentType type: AssessmentType.values()) {
                if(string.equalsIgnoreCase(type.type)) {
                    return type;
                }
            }
        }
        return null;
    }
}

