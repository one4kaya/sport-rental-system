package ru.fa.sportrental.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.sportrental.service.DomainException;
import ru.fa.sportrental.service.RegistrationService;
import ru.fa.sportrental.web.form.RegistrationForm;

/**
 * Страницы входа и регистрации.
 */
@Controller
public class AuthController {

    private final RegistrationService registrationService;

    public AuthController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registrationPage() {
        return "register";
    }

    @ModelAttribute("registrationForm")
    public RegistrationForm registrationForm() {
        return new RegistrationForm();
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registrationForm") RegistrationForm form,
                           BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "register";
        }
        try {
            registrationService.register(form);
        } catch (DomainException exception) {
            bindingResult.reject("registration.error", exception.getMessage());
            return "register";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Регистрация завершена. Теперь можно войти.");
        return "redirect:/login";
    }
}
