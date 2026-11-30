package ru.fa.sportrental.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ru.fa.sportrental.domain.EquipmentStatus;

import java.math.BigDecimal;

/**
 * Поля формы карточки инвентаря.
 */
public class EquipmentForm {

    @NotBlank(message = "Укажите инвентарный номер")
    @Size(max = 30, message = "Инвентарный номер не должен превышать 30 символов")
    private String inventoryNumber;

    @NotBlank(message = "Укажите название")
    @Size(max = 120, message = "Название не должно превышать 120 символов")
    private String name;

    @NotNull(message = "Выберите категорию")
    private Long categoryId;

    @NotNull(message = "Укажите тариф")
    @DecimalMin(value = "0.01", message = "Тариф должен быть больше нуля")
    private BigDecimal hourlyRate;

    @NotNull(message = "Укажите залог")
    @DecimalMin(value = "0.00", message = "Залог не может быть отрицательным")
    private BigDecimal deposit;

    @NotNull(message = "Выберите состояние")
    private EquipmentStatus status;

    @NotBlank(message = "Опишите техническое состояние")
    @Size(max = 500, message = "Описание не должно превышать 500 символов")
    private String conditionNote;

    public String getInventoryNumber() { return inventoryNumber; }
    public void setInventoryNumber(String inventoryNumber) { this.inventoryNumber = inventoryNumber; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public BigDecimal getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(BigDecimal hourlyRate) { this.hourlyRate = hourlyRate; }
    public BigDecimal getDeposit() { return deposit; }
    public void setDeposit(BigDecimal deposit) { this.deposit = deposit; }
    public EquipmentStatus getStatus() { return status; }
    public void setStatus(EquipmentStatus status) { this.status = status; }
    public String getConditionNote() { return conditionNote; }
    public void setConditionNote(String conditionNote) { this.conditionNote = conditionNote; }
}
