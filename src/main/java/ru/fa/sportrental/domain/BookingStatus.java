package ru.fa.sportrental.domain;

public enum BookingStatus {
    PENDING("Ожидает оплаты"),
    APPROVED("Подтверждена оплатой"),
    CANCELLED("Отменена"),
    NO_SHOW("Неявка");

    private final String displayName;

    BookingStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
