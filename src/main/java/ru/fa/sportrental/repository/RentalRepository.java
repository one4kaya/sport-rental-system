package ru.fa.sportrental.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.sportrental.domain.Rental;
import ru.fa.sportrental.domain.RentalStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Запросы к арендам: поиск по связанным полям, агрегаты выручки, блокировка строки.
 */
public interface RentalRepository extends JpaRepository<Rental, Long> {

    @Override
    @EntityGraph(attributePaths = {"client", "item", "item.category", "issuedBy"})
    Optional<Rental> findById(Long id);

    @EntityGraph(attributePaths = {"client", "item", "item.category", "issuedBy"})
    @Query("""
            select r from Rental r
            where (:query = '' or lower(r.client.fullName) like lower(concat('%', :query, '%'))
                   or lower(r.item.name) like lower(concat('%', :query, '%'))
                   or lower(r.item.inventoryNumber) like lower(concat('%', :query, '%')))
              and (:status is null or r.status = :status)
            """)
    List<Rental> search(@Param("query") String query,
                        @Param("status") RentalStatus status,
                        Sort sort);

    @EntityGraph(attributePaths = {"client", "item", "item.category", "issuedBy"})
    List<Rental> findByClientId(Long clientId, Sort sort);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Rental r join fetch r.item where r.id = :id")
    Optional<Rental> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(RentalStatus status);

    @Query("select coalesce(sum(r.rentalAmount + r.penaltyAmount), 0) from Rental r where r.status = 'RETURNED'")
    BigDecimal totalRevenue();

    @Query("""
            select r.item.category.name as label, count(r) as value
            from Rental r
            group by r.item.category.name
            order by count(r) desc
            """)
    List<StatisticValue> countByCategory();

    @Query("""
            select r.item.category.name as label, sum(r.rentalAmount + r.penaltyAmount) as value
            from Rental r
            where r.status = 'RETURNED'
            group by r.item.category.name
            order by sum(r.rentalAmount + r.penaltyAmount) desc
            """)
    List<StatisticValue> revenueByCategory();

    interface StatisticValue {
        String getLabel();
        Number getValue();
    }
}
