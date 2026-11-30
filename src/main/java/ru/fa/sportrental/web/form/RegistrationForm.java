package ru.fa.sportrental.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Поля формы регистрации клиента.
 */
public class RegistrationForm {

    @NotBlank(message = "Укажите ФИО")
    @Size(max = 120, message = "ФИО не должно превышать 120 символов")
    private String fullName;

    @NotBlank(message = "Придумайте логин")
    @Pattern(regexp = "^[A-Za-z0-9._-]{3,50}$", message = "Логин: 3–50 латинских букв, цифр, точек или дефисов")
    private String username;

    @NotBlank(message = "Укажите адрес электронной почты")
    @Email(message = "Проверьте адрес электронной почты")
    @Size(max = 120, message = "Адрес не должен превышать 120 символов")
    private String email;

    @NotBlank(message = "Укажите телефон")
    @Pattern(regexp = "^\\+?[0-9() -]{10,30}$", message = "Проверьте формат телефона")
    private String phone;

    @NotBlank(message = "Придумайте пароль")
    @Size(min = 10, max = 72, message = "Пароль должен содержать от 10 до 72 символов")
    private String password;

    @NotBlank(message = "Повторите пароль")
    private String passwordConfirmation;

    @AssertTrue(message = "Пароли не совпадают")
    public boolean isPasswordConfirmed() {
        return password != null && password.equals(passwordConfirmation);
    }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPasswordConfirmation() { return passwordConfirmation; }
    public void setPasswordConfirmation(String passwordConfirmation) { this.passwordConfirmation = passwordConfirmation; }
}
