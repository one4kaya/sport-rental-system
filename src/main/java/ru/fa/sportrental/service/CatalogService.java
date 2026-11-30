package ru.fa.sportrental.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.EquipmentCategory;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.repository.EquipmentCategoryRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.web.form.EquipmentForm;

import java.util.List;
import java.util.Set;

/**
 * Справочник инвентаря: поиск, карточки и доступность для брони.
 */
@Service
public class CatalogService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "inventoryNumber", "name", "hourlyRate", "deposit", "status");

    private final EquipmentItemRepository itemRepository;
    private final EquipmentCategoryRepository categoryRepository;
    private final SortParser sortParser;

    public CatalogService(EquipmentItemRepository itemRepository,
                          EquipmentCategoryRepository categoryRepository,
                          SortParser sortParser) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.sortParser = sortParser;
    }

    @Transactional(readOnly = true)
    /**
     * Каталог с фильтрами по запросу, состоянию и категории.
     */
    public List<EquipmentItem> search(String query, EquipmentStatus status,
                                      String sort, String direction) {
        return search(query, status, null, sort, direction);
    }

    @Transactional(readOnly = true)
    public List<EquipmentItem> search(String query, EquipmentStatus status, Long categoryId,
                                      String sort, String direction) {
        Sort sorting = sortParser.parse(sort, direction, SORT_FIELDS, "inventoryNumber");
        String normalizedQuery = query == null ? "" : query.trim();
        return itemRepository.searchWithCategory(normalizedQuery, status, categoryId, sorting);
    }

    @Transactional(readOnly = true)
    public List<EquipmentItem> availableItems() {
        return itemRepository.findByStatus(EquipmentStatus.AVAILABLE, Sort.by("name"));
    }

    @Transactional(readOnly = true)
    /**
     * Единицы, доступные для онлайн-брони: не списанные и не на обслуживании.
     */
    public List<EquipmentItem> bookableItems() {
        return itemRepository.findByStatusIn(
                List.of(EquipmentStatus.AVAILABLE, EquipmentStatus.RENTED), Sort.by("name"));
    }

    @Transactional(readOnly = true)
    public EquipmentItem getItem(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new DomainException("Единица инвентаря не найдена"));
    }

    @Transactional(readOnly = true)
    public List<EquipmentCategory> getCategories() {
        return categoryRepository.findAll(Sort.by("name"));
    }

    @Transactional
    /**
     * Создаёт новую карточку инвентаря по данным формы.
     */
    public EquipmentItem create(EquipmentForm form) {
        String inventoryNumber = form.getInventoryNumber().trim().toUpperCase();
        if (itemRepository.existsByInventoryNumberIgnoreCase(inventoryNumber)) {
            throw new DomainException("Такой инвентарный номер уже зарегистрирован");
        }
        EquipmentItem item = new EquipmentItem(inventoryNumber, form.getName().trim(),
                getCategory(form.getCategoryId()), form.getHourlyRate(), form.getDeposit(),
                form.getConditionNote().trim());
        item.setStatus(form.getStatus() == EquipmentStatus.RENTED
                ? EquipmentStatus.AVAILABLE : form.getStatus());
        return itemRepository.save(item);
    }

    @Transactional
    /**
     * Обновляет карточку инвентаря; прошлые аренды сохраняют снимок условий и не меняются.
     */
    public EquipmentItem update(Long id, EquipmentForm form) {
        EquipmentItem item = getItem(id);
        try {
            item.update(form.getName().trim(), getCategory(form.getCategoryId()),
                    form.getHourlyRate(), form.getDeposit(), form.getStatus(),
                    form.getConditionNote().trim());
        } catch (IllegalStateException exception) {
            throw new DomainException(exception.getMessage());
        }
        return itemRepository.save(item);
    }

    @Transactional
    public void delete(Long id) {
        EquipmentItem item = getItem(id);
        if (item.getStatus() == EquipmentStatus.RENTED) {
            throw new DomainException("Нельзя удалить инвентарь, который находится у клиента");
        }
        itemRepository.delete(item);
    }

    public EquipmentForm toForm(EquipmentItem item) {
        EquipmentForm form = new EquipmentForm();
        form.setInventoryNumber(item.getInventoryNumber());
        form.setName(item.getName());
        form.setCategoryId(item.getCategory().getId());
        form.setHourlyRate(item.getHourlyRate());
        form.setDeposit(item.getDeposit());
        form.setStatus(item.getStatus());
        form.setConditionNote(item.getConditionNote());
        return form;
    }

    private EquipmentCategory getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new DomainException("Категория инвентаря не найдена"));
    }
}
