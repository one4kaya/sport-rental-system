package ru.fa.sportrental.web;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.sportrental.domain.Role;
import ru.fa.sportrental.service.AdminService;
import ru.fa.sportrental.service.DomainException;

/**
 * Раздел администрирования пользователей.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", adminService.users());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}")
    public String updateAccess(@PathVariable Long id, @RequestParam Role role,
                               @RequestParam(defaultValue = "false") boolean enabled,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        try {
            adminService.updateAccess(id, role, enabled, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Права пользователя обновлены");
        } catch (DomainException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/admin/users";
    }
}
