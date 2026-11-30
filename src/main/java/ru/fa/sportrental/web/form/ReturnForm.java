package ru.fa.sportrental.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import ru.fa.sportrental.domain.EquipmentStatus;

import java.time.LocalDateTime;

/**
 * Поля формы приёма возврата.
 */
public class ReturnForm {

    @NotNull(message = "Укажите фактическое время возврата")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime returnedAt;

    @NotBlank(message = "Опишите состояние после возврата")
    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String conditionNote;

    @NotNull(message = "Укажите состояние инвентаря")
    private EquipmentStatus equipmentStatus = EquipmentStatus.AVAILABLE;

    public LocalDateTime getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDateTime returnedAt) { this.returnedAt = returnedAt; }
    public String getConditionNote() { return conditionNote; }
    public void setConditionNote(String conditionNote) { this.conditionNote = conditionNote; }
    public EquipmentStatus getEquipmentStatus() { return equipmentStatus; }
    public void setEquipmentStatus(EquipmentStatus equipmentStatus) { this.equipmentStatus = equipmentStatus; }
}
