package ru.fa.sportrental.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

/**
 * Отдельная единица инвентаря: инвентарный номер, тариф, залог и текущее состояние.
 */
@Entity
@Table(name = "equipment_items")
public class EquipmentItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String inventoryNumber;

    @Column(nullable = false, length = 120)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private EquipmentCategory category;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal hourlyRate;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal deposit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EquipmentStatus status = EquipmentStatus.AVAILABLE;

    @Column(nullable = false, length = 500)
    private String conditionNote;

    @Version
    private long version;

    protected EquipmentItem() {
    }

    public EquipmentItem(String inventoryNumber, String name, EquipmentCategory category,
                         BigDecimal hourlyRate, BigDecimal deposit, String conditionNote) {
        this.inventoryNumber = inventoryNumber;
        this.name = name;
        this.category = category;
        this.hourlyRate = hourlyRate;
        this.deposit = deposit;
        this.conditionNote = conditionNote;
    }

    public Long getId() {
        return id;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public String getName() {
        return name;
    }

    public EquipmentCategory getCategory() {
        return category;
    }

    public BigDecimal getHourlyRate() {
        return hourlyRate;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public EquipmentStatus getStatus() {
        return status;
    }

    public void setStatus(EquipmentStatus status) {
        this.status = status;
    }

    public String getConditionNote() {
        return conditionNote;
    }

    public void update(String name, EquipmentCategory category, BigDecimal hourlyRate,
                       BigDecimal deposit, EquipmentStatus status, String conditionNote) {
        if (this.status == EquipmentStatus.RENTED && status != EquipmentStatus.RENTED) {
            throw new IllegalStateException("Нельзя изменить состояние выданного инвентаря без возврата");
        }
        this.name = name;
        this.category = category;
        this.hourlyRate = hourlyRate;
        this.deposit = deposit;
        this.status = status;
        this.conditionNote = conditionNote;
    }
}
