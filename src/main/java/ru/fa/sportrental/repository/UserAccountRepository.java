package ru.fa.sportrental.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.fa.sportrental.domain.UserAccount;

import java.util.Optional;

public interface UserAccountRepository extends JpaRepository<UserAccount, Long> {

    Optional<UserAccount> findByUsernameIgnoreCase(String username);

    boolean existsByUsernameIgnoreCase(String username);
}
