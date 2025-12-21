package com.project.app.pass.domain;

public enum PassActionType {
    CREATE("CREATE"),
    USE("USE"),
    REFUND("REFUND"),
    EXPIRE("EXPIRE"),
    SUSPEND("SUSPEND"),
    ACTIVATE("ACTIVATE"),
    BUY("BUY");
    
    private final String value;
    
    PassActionType(String value) {
        this.value = value;
    }
    
    public String getValue() {
        return value;
    }
    
    public static PassActionType fromValue(String value) {
        for (PassActionType actionType : PassActionType.values()) {
            if (actionType.value.equals(value)) {
                return actionType;
            }
        }
        throw new IllegalArgumentException("Unknown PassActionType: " + value);
    }
}