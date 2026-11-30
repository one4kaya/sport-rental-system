package ru.fa.sportrental.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Client;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.web.form.ClientForm;

import java.util.List;
import java.util.Set;

/**
 * Ведение карточек клиентов.
 */
@Service
public class ClientService {

    private static final Set<String> SORT_FIELDS = Set.of("fullName", "phone", "email");

    private final ClientRepository clientRepository;
    private final SortParser sortParser;

    public ClientService(ClientRepository clientRepository, SortParser sortParser) {
        this.clientRepository = clientRepository;
        this.sortParser = sortParser;
    }

    @Transactional(readOnly = true)
    /**
     * Список клиентов с поиском и сортировкой.
     */
    public List<Client> search(String query, String sort, String direction) {
        Sort sorting = sortParser.parse(sort, direction, SORT_FIELDS, "fullName");
        String normalized = query == null ? "" : query.trim();
        return normalized.isEmpty()
                ? clientRepository.findAll(sorting)
                : clientRepository.search(normalized, sorting);
    }

    @Transactional(readOnly = true)
    public Client get(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new DomainException("Клиент не найден"));
    }

    @Transactional(readOnly = true)
    public Client getByUsername(String username) {
        return clientRepository.findByUserUsername(username)
                .orElseThrow(() -> new DomainException("Профиль клиента не привязан к учётной записи"));
    }

    @Transactional
    /**
     * Создаёт карточку клиента по данным формы.
     */
    public Client create(ClientForm form) {
        validateUnique(form);
        return clientRepository.save(new Client(form.getFullName().trim(), form.getPhone().trim(),
                form.getEmail().trim().toLowerCase(), normalizeDocument(form.getDocumentNumber())));
    }

    @Transactional
    /**
     * Обновляет карточку клиента.
     */
    public Client update(Long id, ClientForm form) {
        Client client = get(id);
        client.setFullName(form.getFullName().trim());
        client.setPhone(form.getPhone().trim());
        client.setEmail(form.getEmail().trim().toLowerCase());
        client.setDocumentNumber(normalizeDocument(form.getDocumentNumber()));
        return clientRepository.save(client);
    }

    @Transactional
    public void delete(Long id) {
        clientRepository.delete(get(id));
    }

    public ClientForm toForm(Client client) {
        ClientForm form = new ClientForm();
        form.setFullName(client.getFullName());
        form.setPhone(client.getPhone());
        form.setEmail(client.getEmail());
        form.setDocumentNumber(client.getDocumentNumber());
        return form;
    }

    private void validateUnique(ClientForm form) {
        if (clientRepository.existsByEmailIgnoreCase(form.getEmail().trim())) {
            throw new DomainException("Клиент с такой электронной почтой уже зарегистрирован");
        }
        if (clientRepository.existsByPhone(form.getPhone().trim())) {
            throw new DomainException("Клиент с таким телефоном уже зарегистрирован");
        }
    }

    private String normalizeDocument(String documentNumber) {
        return documentNumber == null || documentNumber.isBlank() ? null : documentNumber.trim();
    }
}
