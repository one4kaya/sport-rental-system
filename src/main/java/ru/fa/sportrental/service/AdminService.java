package ru.fa.sportrental.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Role;
import ru.fa.sportrental.domain.UserAccount;
import ru.fa.sportrental.repository.UserAccountRepository;

import java.util.List;

/**
 * Управление учётными записями: назначение ролей и блокировка.
 */
@Service
public class AdminService {

    private final UserAccountRepository userRepository;

    public AdminService(UserAccountRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<UserAccount> users() {
        return userRepository.findAll(Sort.by("fullName"));
    }

    @Transactional
    /**
     * Назначает роль и блокирует или разблокирует учётную запись; действие над собственной записью отклоняется.
     */
    public void updateAccess(Long userId, Role role, boolean enabled, String currentUsername) {
        UserAccount user = userRepository.findById(userId)
                .orElseThrow(() -> new DomainException("Пользователь не найден"));
        if (user.getUsername().equalsIgnoreCase(currentUsername)
                && (role != Role.ADMIN || !enabled)) {
            throw new DomainException("Нельзя снять права или заблокировать собственную учётную запись");
        }
        user.setRole(role);
        user.setEnabled(enabled);
    }
}
