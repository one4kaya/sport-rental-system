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

import java.time.LocalDateTime;

/**
 * Бронь клиента с привязанным платежом и фиксацией момента использования при выдаче.
 */
@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_item_id", nullable = false)
    private EquipmentItem item;

    @Column(nullable = false)
    private LocalDateTime desiredStartAt;

    @Column(nullable = false)
    private int durationHours;

    @Column(length = 500)
    private String comment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime issuedAt;

    protected Booking() {
    }

    public Booking(Client client, EquipmentItem item, LocalDateTime desiredStartAt,
                   int durationHours, String comment) {
        this(client, item, desiredStartAt, durationHours, comment, LocalDateTime.now());
    }

    public Booking(Client client, EquipmentItem item, LocalDateTime desiredStartAt,
                   int durationHours, String comment, LocalDateTime createdAt) {
        this.client = client;
        this.item = item;
        this.desiredStartAt = desiredStartAt;
        this.durationHours = durationHours;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public void changeStatus(BookingStatus newStatus) {
        boolean allowed = switch (status) {
            case PENDING -> newStatus == BookingStatus.CANCELLED
                    || newStatus == BookingStatus.APPROVED;
            case APPROVED -> newStatus == BookingStatus.CANCELLED
                    || newStatus == BookingStatus.NO_SHOW;
            default -> false;
        };
        if (!allowed) {
            throw new IllegalStateException(
                    "Переход статуса " + status + " -> " + newStatus + " невозможен");
        }
        this.status = newStatus;
    }

    /**
     * Фиксирует момент использования оплаченной заявки при выдаче.
     */
    public void markIssued(LocalDateTime issuedAt) {
        if (status != BookingStatus.APPROVED || this.issuedAt != null) {
            throw new IllegalStateException("Выдача возможна только по оплаченной брони");
        }
        if (issuedAt.isBefore(createdAt)) {
            throw new IllegalStateException("Выдача не может предшествовать регистрации заявки");
        }
        this.issuedAt = issuedAt;
    }

    public LocalDateTime endAt() {
        return desiredStartAt.plusHours(durationHours);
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

    public LocalDateTime getDesiredStartAt() {
        return desiredStartAt;
    }

    public int getDurationHours() {
        return durationHours;
    }

    public String getComment() {
        return comment;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }
}
