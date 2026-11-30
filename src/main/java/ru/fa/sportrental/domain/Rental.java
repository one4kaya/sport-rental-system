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

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Аренда со снимком условий выдачи и итогами возврата.
 */
@Entity
@Table(name = "rentals")
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_item_id", nullable = false)
    private EquipmentItem item;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "issued_by_id", nullable = false)
    private UserAccount issuedBy;

    @Column(nullable = false)
    private LocalDateTime startAt;

    @Column(nullable = false)
    private LocalDateTime dueAt;

    private LocalDateTime returnedAt;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal hourlyRateSnapshot;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal depositSnapshot;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal rentalAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RentalStatus status = RentalStatus.OPEN;

    @Column(nullable = false, length = 500)
    private String returnConditionNote = "";

    protected Rental() {
    }

    public Rental(Client client, EquipmentItem item, UserAccount issuedBy, LocalDateTime startAt,
                  LocalDateTime dueAt, BigDecimal hourlyRateSnapshot, BigDecimal depositSnapshot) {
        this.client = client;
        this.item = item;
        this.issuedBy = issuedBy;
        this.startAt = startAt;
        this.dueAt = dueAt;
        this.hourlyRateSnapshot = hourlyRateSnapshot;
        this.depositSnapshot = depositSnapshot;
    }

    /**
     * Завершает аренду: фиксирует фактическое время, стоимость, доплату и примечание о состоянии.
     */
    public void complete(LocalDateTime returnedAt, BigDecimal rentalAmount,
                         BigDecimal penaltyAmount, String returnConditionNote) {
        if (status != RentalStatus.OPEN) {
            throw new IllegalStateException("Аренда уже завершена");
        }
        this.returnedAt = returnedAt;
        this.rentalAmount = rentalAmount;
        this.penaltyAmount = penaltyAmount;
        this.returnConditionNote = returnConditionNote;
        this.status = RentalStatus.RETURNED;
    }

    public Long getId() {
        return id;
    }

    public Client getClient() {
        return client;
    }

    public EquipmentItem getItem() {
        return item;
    }

    public UserAccount getIssuedBy() {
        return issuedBy;
    }

    public LocalDateTime getStartAt() {
        return startAt;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public LocalDateTime getReturnedAt() {
        return returnedAt;
    }

    public BigDecimal getHourlyRateSnapshot() {
        return hourlyRateSnapshot;
    }

    public BigDecimal getDepositSnapshot() {
        return depositSnapshot;
    }

    public BigDecimal getRentalAmount() {
        return rentalAmount;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public BigDecimal getTotalAmount() {
        return rentalAmount.add(penaltyAmount);
    }

    public RentalStatus getStatus() {
        return status;
    }

    public String getReturnConditionNote() {
        return returnConditionNote;
    }
}
