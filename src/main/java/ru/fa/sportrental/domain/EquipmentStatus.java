package ru.fa.sportrental.domain;

public enum EquipmentStatus {
    AVAILABLE("Доступен"),
    RENTED("Выдан"),
    MAINTENANCE("Обслуживание"),
    RETIRED("Списан");

    private final String displayName;

    EquipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
