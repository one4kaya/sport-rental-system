package ru.fa.sportrental.domain;

/**
 * Состояния платежа: ожидание, успех, отмена, возврат.
 */
public enum PaymentStatus {
    PENDING("Ожидает оплаты"),
    SUCCEEDED("Оплачен"),
    CANCELLED("Отменён"),
    REFUNDED("Возвращён");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
