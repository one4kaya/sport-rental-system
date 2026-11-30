package ru.fa.sportrental.service;

/**
 * Нарушение предметного правила; сообщение показывается пользователю как есть.
 */
public class DomainException extends RuntimeException {

    /**
     * @param message сообщение, показываемое пользователю без изменений
     */
    public DomainException(String message) {
        super(message);
    }
}
