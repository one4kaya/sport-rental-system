package ru.fa.sportrental.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Client;
import ru.fa.sportrental.domain.Role;
import ru.fa.sportrental.domain.UserAccount;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.UserAccountRepository;
import ru.fa.sportrental.web.form.RegistrationForm;

/**
 * Регистрация клиента с созданием учётной записи и карточки.
 */
@Service
public class RegistrationService {

    private final UserAccountRepository userRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserAccountRepository userRepository,
                               ClientRepository clientRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    /**
     * Регистрирует клиента: хеширует пароль и создаёт учётную запись с карточкой клиента.
     */
    public void register(RegistrationForm form) {
        if (userRepository.existsByUsernameIgnoreCase(form.getUsername().trim())) {
            throw new DomainException("Этот логин уже занят");
        }
        if (clientRepository.existsByEmailIgnoreCase(form.getEmail().trim())) {
            throw new DomainException("Эта электронная почта уже зарегистрирована");
        }
        if (clientRepository.existsByPhone(form.getPhone().trim())) {
            throw new DomainException("Этот телефон уже зарегистрирован");
        }

        UserAccount user = new UserAccount(form.getUsername().trim(),
                passwordEncoder.encode(form.getPassword()), form.getFullName().trim(),
                form.getEmail().trim().toLowerCase(), Role.CLIENT);
        userRepository.save(user);

        Client client = new Client(form.getFullName().trim(), form.getPhone().trim(),
                form.getEmail().trim().toLowerCase(), null);
        client.setUser(user);
        clientRepository.save(client);
    }
}
