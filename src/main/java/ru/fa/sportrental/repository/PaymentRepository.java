package ru.fa.sportrental.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.sportrental.domain.Payment;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Запросы к платежам по идентификатору провайдера и по заявке.
 */
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"booking", "booking.client", "booking.item"})
    Optional<Payment> findByBookingId(Long bookingId);

    @EntityGraph(attributePaths = {"booking", "booking.client", "booking.item"})
    List<Payment> findByBookingIdIn(Collection<Long> bookingIds);

    Optional<Payment> findByProviderPaymentId(String providerPaymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from Payment payment where payment.id = :id")
    Optional<Payment> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from Payment payment where payment.providerPaymentId = :providerId")
    Optional<Payment> findByProviderPaymentIdForUpdate(@Param("providerId") String providerId);
}
