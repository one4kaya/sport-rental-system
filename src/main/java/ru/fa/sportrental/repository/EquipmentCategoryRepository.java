package ru.fa.sportrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.sportrental.domain.EquipmentCategory;

public interface EquipmentCategoryRepository extends JpaRepository<EquipmentCategory, Long> {
}
