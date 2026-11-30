package ru.fa.sportrental.web.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Поля формы карточки клиента.
 */
public class ClientForm {

    @NotBlank(message = "Укажите ФИО клиента")
    @Size(max = 120, message = "ФИО не должно превышать 120 символов")
    private String fullName;

    @NotBlank(message = "Укажите телефон")
    @Pattern(regexp = "^\\+?[0-9() -]{10,30}$", message = "Проверьте формат телефона")
    private String phone;

    @NotBlank(message = "Укажите адрес электронной почты")
    @Email(message = "Проверьте адрес электронной почты")
    @Size(max = 120, message = "Адрес не должен превышать 120 символов")
    private String email;

    @Size(max = 30, message = "Номер документа не должен превышать 30 символов")
    private String documentNumber;

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }
}
