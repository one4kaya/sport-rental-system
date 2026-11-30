package ru.fa.sportrental.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.sportrental.domain.Booking;
import ru.fa.sportrental.domain.BookingStatus;

import java.util.List;
import java.util.Optional;

/**
 * Запросы к заявкам: поиск, блокировка строк и проверка пересечений периода.
 */
public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Override
    @EntityGraph(attributePaths = {"client", "item", "item.category"})
    List<Booking> findAll(Sort sort);

    @EntityGraph(attributePaths = {"client", "item", "item.category"})
    List<Booking> findByClientId(Long clientId, Sort sort);

    @EntityGraph(attributePaths = {"client", "item", "item.category"})
    List<Booking> findByStatusAndIssuedAtIsNull(BookingStatus status, Sort sort);

    @EntityGraph(attributePaths = {"client", "item"})
    List<Booking> findByItemIdAndStatusAndIssuedAtIsNull(Long itemId, BookingStatus status);

    List<Booking> findByIssuedAtIsNotNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select booking from Booking booking where booking.id = :id")
    Optional<Booking> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(BookingStatus status);
}
