package ru.fa.sportrental.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import ru.fa.sportrental.service.DomainException;

/**
 * Преобразование ожидаемых исключений в понятные сообщения для пользователя.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DomainException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String domainError(DomainException exception, Model model) {
        model.addAttribute("errorTitle", "Операция не выполнена");
        model.addAttribute("errorMessage", exception.getMessage());
        return "error/domain";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String integrityError(Model model) {
        model.addAttribute("errorTitle", "Данные связаны с другими записями");
        model.addAttribute("errorMessage",
                "Изменение нарушает уникальность или используется в истории операций. Проверьте введённые данные.");
        return "error/domain";
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public String unexpectedError(Exception exception, Model model) {
        log.error("Непредвиденная ошибка веб-запроса", exception);
        model.addAttribute("errorTitle", "Внутренняя ошибка");
        model.addAttribute("errorMessage",
                "Действие не выполнено. Данные не потеряны; повторите операцию или обратитесь к администратору.");
        return "error/domain";
    }
}
