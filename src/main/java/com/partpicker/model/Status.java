package com.partpicker.model;

public enum Status {
    IN_STOCK("In stock"),
    LISTED("Listed"),
    SOLD("Sold");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
