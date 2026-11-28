package com.partpicker.model;

public enum Category {
    GPU("GPU"),
    CPU("CPU"),
    RAM("RAM"),
    MOTHERBOARD("Motherboard"),
    STORAGE("Storage"),
    PSU("PSU"),
    CASE("Case"),
    COOLER("Cooler"),
    COMPLETE_SYSTEM("Complete system"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
