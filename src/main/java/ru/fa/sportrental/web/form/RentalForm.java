package ru.fa.sportrental.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Поля формы выдачи: клиент, единица, период и заявка.
 */
public class RentalForm {

    @NotNull(message = "Выберите клиента")
    private Long clientId;

    @NotNull(message = "Выберите инвентарь")
    private Long itemId;

    private Long bookingId;

    @NotNull(message = "Укажите начало аренды")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startAt;

    @NotNull(message = "Укажите срок возврата")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dueAt;

    @AssertTrue(message = "Срок возврата должен быть позже начала аренды")
    public boolean isPeriodValid() {
        return startAt == null || dueAt == null || dueAt.isAfter(startAt);
    }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public LocalDateTime getStartAt() { return startAt; }
    public void setStartAt(LocalDateTime startAt) { this.startAt = startAt; }
    public LocalDateTime getDueAt() { return dueAt; }
    public void setDueAt(LocalDateTime dueAt) { this.dueAt = dueAt; }
}
