package ru.fa.sportrental.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.EquipmentCategory;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.repository.EquipmentCategoryRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.repository.UserAccountRepository;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private EquipmentItemRepository itemRepository;
    @Autowired private EquipmentCategoryRepository categoryRepository;
    @Autowired private UserAccountRepository userRepository;

    @Test
    void catalogAndAuthorPageArePublic() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl("/index.html"));
        mockMvc.perform(get("/styles.css")).andExpect(status().isOk());
        mockMvc.perform(get("/app.js")).andExpect(status().isOk());
        mockMvc.perform(get("/catalog")).andExpect(status().isOk());
        mockMvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("YouRent")));
    }

    @Test
    void clientCannotOpenEmployeePages() throws Exception {
        mockMvc.perform(get("/clients").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/rentals/new").with(user("client").roles("CLIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void employeeCannotManageUsersOrInventory() throws Exception {
        mockMvc.perform(get("/clients").with(user("employee").roles("EMPLOYEE")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/users").with(user("employee").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/equipment/new").with(user("employee").roles("EMPLOYEE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenManagementPages() throws Exception {
        mockMvc.perform(get("/dashboard").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/users").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/equipment/new").with(user("admin").roles("ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void modifyingRequestRequiresCsrfToken() throws Exception {
        mockMvc.perform(post("/register").param("username", "new_client"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registrationCreatesClientAccount() throws Exception {
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Новый Клиент")
                        .param("username", "new_client")
                        .param("email", "new@example.ru")
                        .param("phone", "+79990000002")
                        .param("password", "StrongPass123")
                        .param("passwordConfirmation", "StrongPass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        assertThat(userRepository.findByUsernameIgnoreCase("new_client")).isPresent();
    }

    @Test
    void thymeleafEscapesInventoryName() throws Exception {
        EquipmentCategory category = categoryRepository.save(new EquipmentCategory("Безопасность", "Тест XSS"));
        itemRepository.save(new EquipmentItem("XSS-001", "<script>alert('xss')</script>", category,
                new BigDecimal("100.00"), BigDecimal.ZERO, "Исправно"));

        mockMvc.perform(get("/catalog"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.not(
                        org.hamcrest.Matchers.containsString("<script>alert('xss')</script>"))))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("&lt;script&gt;")));
    }
}
