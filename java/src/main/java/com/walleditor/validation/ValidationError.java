package com.walleditor.validation;

public record ValidationError(WallField field, String message) {
    @Override
    public String toString() {
        return field + ": " + message;
    }
}
