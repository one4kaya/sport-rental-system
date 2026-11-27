package ru.fa.sportrental.payment;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Локальный демонстрационный шлюз. Применяется, когда реальные ключи
 * не заданы или на защите нет доступа к сети: платёж создаётся сразу
 * в состоянии ожидания и подтверждается на собственной тестовой странице
 * приложения, имитируя поведение внешнего провайдера.
 * Создаётся только в режиме {@code pay.mode=demo}.
 */
public class DemoPaymentGateway implements PaymentGateway {

    @Override
    public CreatedPayment createPayment(BigDecimal amount, String description,
                                        String returnUrl, String idempotenceKey, Long bookingId) {
        String fakeId = "demo-" + UUID.randomUUID();
        String confirmationUrl = "/payments/demo-confirm?bookingId=" + bookingId;
        return new CreatedPayment(fakeId, confirmationUrl);
    }

    @Override
    public void refund(String providerPaymentId, BigDecimal amount, String idempotenceKey) {
        // В демонстрационном режиме возврат фиксируется только в базе приложения.
    }
}
