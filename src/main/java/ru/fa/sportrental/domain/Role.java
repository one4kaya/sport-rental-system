package ru.fa.sportrental.domain;

/**
 * Роли пользователей: клиент, сотрудник, администратор.
 */
public enum Role {
    ADMIN("Администратор"),
    EMPLOYEE("Сотрудник"),
    CLIENT("Клиент");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
