package ru.fa.sportrental.payment;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Booking;
import ru.fa.sportrental.domain.BookingStatus;
import ru.fa.sportrental.domain.Payment;
import ru.fa.sportrental.domain.PaymentStatus;
import ru.fa.sportrental.repository.PaymentRepository;
import ru.fa.sportrental.service.DomainException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Связывает бронирование и платёжный шлюз. Успешная оплата автоматически
 * подтверждает бронь и закрепляет инвентарь за клиентом на период; отмена
 * оплаченной брони инициирует возврат. Обработка уведомлений идемпотентна:
 * повторный вызов с тем же идентификатором платежа не меняет состояние.
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentGateway gateway;
    private final String baseUrl;

    public PaymentService(PaymentRepository paymentRepository, PaymentGateway gateway,
                          @Value("${app.base-url}") String baseUrl) {
        this.paymentRepository = paymentRepository;
        this.gateway = gateway;
        this.baseUrl = baseUrl;
    }

    @Transactional
    /**
     * Создаёт платёж через шлюз и сохраняет его с ключом идемпотентности.
     */
    public Payment createPaymentFor(Booking booking) {
        paymentRepository.findByBookingId(booking.getId()).ifPresent(existing -> {
            throw new DomainException("По заявке уже создан платёж");
        });
        BigDecimal amount = bookingAmount(booking);
        String idempotenceKey = UUID.randomUUID().toString();
        String returnUrl = baseUrl + "/bookings?paid=" + booking.getId();
        PaymentGateway.CreatedPayment created = gateway.createPayment(
                amount, "Бронирование: " + booking.getItem().getName(),
                returnUrl, idempotenceKey, booking.getId());
        Payment payment = new Payment(booking, amount, idempotenceKey, LocalDateTime.now());
        payment.markProviderPayment(created.providerPaymentId());
        payment.setConfirmationUrl(created.confirmationUrl());
        return paymentRepository.save(payment);
    }

    @Transactional
    /**
     * Обрабатывает уведомление об успешной оплате: подтверждает бронь; повторное уведомление не меняет состояние.
     */
    public void handleSucceeded(String providerPaymentId) {
        Payment payment = lockByProviderId(providerPaymentId);
        if (payment.getStatus() == PaymentStatus.SUCCEEDED) {
            return;
        }
        Booking booking = payment.getBooking();
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.changeStatus(BookingStatus.APPROVED);
        }
        payment.changeStatus(PaymentStatus.SUCCEEDED, LocalDateTime.now());
    }

    @Transactional
    /**
     * Обрабатывает уведомление об отмене платежа провайдером.
     */
    public void handleCancelled(String providerPaymentId) {
        Payment payment = lockByProviderId(providerPaymentId);
        if (payment.getStatus() != PaymentStatus.PENDING) {
            return;
        }
        Booking booking = payment.getBooking();
        if (booking.getStatus() == BookingStatus.PENDING) {
            booking.changeStatus(BookingStatus.CANCELLED);
        }
        payment.changeStatus(PaymentStatus.CANCELLED, LocalDateTime.now());
    }

    @Transactional
    /**
     * Возвращает деньги по оплаченной брони и фиксирует статус возврата.
     */
    public void refundFor(Booking booking) {
        Payment payment = paymentRepository.findByBookingId(booking.getId())
                .orElseThrow(() -> new DomainException("Платёж по заявке не найден"));
        if (payment.getStatus() != PaymentStatus.SUCCEEDED) {
            throw new DomainException("Возврат возможен только по оплаченной брони");
        }
        gateway.refund(payment.getProviderPaymentId(), payment.getAmount(),
                UUID.randomUUID().toString());
        payment.changeStatus(PaymentStatus.REFUNDED, LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public Payment forBooking(Long bookingId) {
        return paymentRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new DomainException("Платёж по заявке не найден"));
    }

    @Transactional(readOnly = true)
    public java.util.Map<Long, Payment> mapByBookingId(java.util.Collection<Booking> bookings) {
        java.util.List<Long> ids = bookings.stream().map(Booking::getId).toList();
        if (ids.isEmpty()) {
            return java.util.Map.of();
        }
        return paymentRepository.findByBookingIdIn(ids).stream()
                .collect(java.util.stream.Collectors.toMap(
                        payment -> payment.getBooking().getId(), payment -> payment));
    }

    private Payment lockByProviderId(String providerPaymentId) {
        return paymentRepository.findByProviderPaymentIdForUpdate(providerPaymentId)
                .orElseThrow(() -> new DomainException("Платёж не найден: " + providerPaymentId));
    }

    static BigDecimal bookingAmount(Booking booking) {
        return booking.getItem().getHourlyRate()
                .multiply(BigDecimal.valueOf(booking.getDurationHours()));
    }
}
