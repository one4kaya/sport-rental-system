package ru.fa.sportrental.web.form;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Поля формы новой брони.
 */
public class BookingForm {

    @NotNull(message = "Выберите инвентарь")
    private Long itemId;

    @NotNull(message = "Укажите желаемое время начала")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime desiredStartAt;

    @Min(value = 1, message = "Минимальная длительность: 1 час")
    @Max(value = 720, message = "Максимальная длительность: 720 часов")
    private int durationHours = 2;

    @Size(max = 500, message = "Комментарий не должен превышать 500 символов")
    private String comment;

    public Long getItemId() { return itemId; }
    public void setItemId(Long itemId) { this.itemId = itemId; }
    public LocalDateTime getDesiredStartAt() { return desiredStartAt; }
    public void setDesiredStartAt(LocalDateTime desiredStartAt) { this.desiredStartAt = desiredStartAt; }
    public int getDurationHours() { return durationHours; }
    public void setDurationHours(int durationHours) { this.durationHours = durationHours; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}
