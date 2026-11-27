package ru.fa.sportrental.payment;

import java.math.BigDecimal;

/**
 * Абстракция платёжного шлюза. Реализации: живой клиент ЮKassa и локальный
 * демонстрационный шлюз, используемый, когда ключи не заданы или сеть
 * недоступна. Замена реализации не затрагивает бизнес-логику бронирования.
 */
public interface PaymentGateway {

    CreatedPayment createPayment(BigDecimal amount, String description,
                                 String returnUrl, String idempotenceKey, Long bookingId);

    void refund(String providerPaymentId, BigDecimal amount, String idempotenceKey);

    record CreatedPayment(String providerPaymentId, String confirmationUrl) {
    }
}
