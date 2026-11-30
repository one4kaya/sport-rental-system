package ru.fa.sportrental.domain;

/**
 * Состояния аренды: открыта и завершена.
 */
public enum RentalStatus {
    OPEN("Активна"),
    RETURNED("Завершена"),
    CANCELLED("Отменена");

    private final String displayName;

    RentalStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
