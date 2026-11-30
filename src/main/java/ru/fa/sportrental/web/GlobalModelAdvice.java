package ru.fa.sportrental.web;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Общие данные для всех страниц, включая имя текущего пользователя.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request == null ? "" : request.getRequestURI();
    }

    @ModelAttribute("authenticated")
    public boolean authenticated() {
        Authentication authentication = authentication();
        return authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken);
    }

    @ModelAttribute("currentUsername")
    public String currentUsername() {
        Authentication authentication = authentication();
        return authentication == null ? "" : authentication.getName();
    }

    @ModelAttribute("admin")
    public boolean admin() {
        return hasRole("ROLE_ADMIN");
    }

    @ModelAttribute("staff")
    public boolean staff() {
        return hasRole("ROLE_ADMIN") || hasRole("ROLE_EMPLOYEE");
    }

    @ModelAttribute("client")
    public boolean client() {
        return hasRole("ROLE_CLIENT");
    }

    private Authentication authentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    private boolean hasRole(String role) {
        Authentication authentication = authentication();
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals(role));
    }
}
