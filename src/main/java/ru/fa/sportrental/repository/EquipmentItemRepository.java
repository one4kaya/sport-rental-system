package ru.fa.sportrental.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Запросы к единицам инвентаря, включая выборку с блокировкой строки.
 */
public interface EquipmentItemRepository extends JpaRepository<EquipmentItem, Long> {

    @Override
    @EntityGraph(attributePaths = "category")
    Optional<EquipmentItem> findById(Long id);

    @Override
    @EntityGraph(attributePaths = "category")
    List<EquipmentItem> findAll(Sort sort);

    @EntityGraph(attributePaths = "category")
    List<EquipmentItem> findByStatus(EquipmentStatus status, Sort sort);

    List<EquipmentItem> findByStatusIn(Collection<EquipmentStatus> statuses, Sort sort);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select i from EquipmentItem i
            where (:query = '' or lower(i.name) like lower(concat('%', :query, '%'))
                   or lower(i.inventoryNumber) like lower(concat('%', :query, '%')))
              and (:status is null or i.status = :status)
            """)
    List<EquipmentItem> search(@Param("query") String query,
                               @Param("status") EquipmentStatus status,
                               Sort sort);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select i from EquipmentItem i
            where (:query = '' or lower(i.name) like lower(concat('%', :query, '%'))
                   or lower(i.inventoryNumber) like lower(concat('%', :query, '%')))
              and (:status is null or i.status = :status)
              and (:categoryId is null or i.category.id = :categoryId)
            """)
    List<EquipmentItem> searchWithCategory(@Param("query") String query,
                                           @Param("status") EquipmentStatus status,
                                           @Param("categoryId") Long categoryId,
                                           Sort sort);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from EquipmentItem i where i.id = :id")
    Optional<EquipmentItem> findByIdForUpdate(@Param("id") Long id);

    long countByStatus(EquipmentStatus status);

    boolean existsByInventoryNumberIgnoreCase(String inventoryNumber);
}
