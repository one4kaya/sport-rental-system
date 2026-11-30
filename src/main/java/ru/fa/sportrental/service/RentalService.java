package ru.fa.sportrental.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Booking;
import ru.fa.sportrental.domain.BookingStatus;
import ru.fa.sportrental.domain.Client;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.domain.Rental;
import ru.fa.sportrental.domain.RentalStatus;
import ru.fa.sportrental.domain.UserAccount;
import ru.fa.sportrental.repository.BookingRepository;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.repository.RentalRepository;
import ru.fa.sportrental.repository.UserAccountRepository;
import ru.fa.sportrental.web.form.RentalForm;
import ru.fa.sportrental.web.form.ReturnForm;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**
 * Сценарии проката: выдача, возврат и привязка оплаченной заявки в одной транзакции.
 */
@Service
public class RentalService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "startAt", "dueAt", "returnedAt", "rentalAmount", "status");

    private final RentalRepository rentalRepository;
    private final EquipmentItemRepository itemRepository;
    private final ClientRepository clientRepository;
    private final UserAccountRepository userRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final PricingService pricingService;
    private final SortParser sortParser;

    public RentalService(RentalRepository rentalRepository, EquipmentItemRepository itemRepository,
                         ClientRepository clientRepository, UserAccountRepository userRepository,
                         BookingRepository bookingRepository, BookingService bookingService,
                         PricingService pricingService, SortParser sortParser) {
        this.rentalRepository = rentalRepository;
        this.itemRepository = itemRepository;
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.pricingService = pricingService;
        this.sortParser = sortParser;
    }

    @Transactional(readOnly = true)
    /**
     * Журнал аренд с поиском по связанным полям и сортировкой из белого списка.
     */
    public List<Rental> search(String query, RentalStatus status, String sort, String direction) {
        Sort sorting = sortParser.parse(sort, direction, SORT_FIELDS, "startAt");
        if (sort == null || sort.isBlank()) {
            sorting = Sort.by(Sort.Direction.DESC, "startAt");
        }
        return rentalRepository.search(query == null ? "" : query.trim(), status, sorting);
    }

    @Transactional(readOnly = true)
    /**
     * История аренд клиента по имени его учётной записи.
     */
    public List<Rental> clientHistory(String username) {
        Client client = clientRepository.findByUserUsername(username)
                .orElseThrow(() -> new DomainException("Профиль клиента не найден"));
        return rentalRepository.findByClientId(client.getId(), Sort.by(Sort.Direction.DESC, "startAt"));
    }

    @Transactional(readOnly = true)
    /**
     * Открытая аренда по идентификатору для экрана приёмки возврата.
     */
    public Rental get(Long id) {
        return rentalRepository.findById(id)
                .orElseThrow(() -> new DomainException("Запись об аренде не найдена"));
    }

    @Transactional
    /**
     * Оформляет выдачу: блокирует единицу, повторно проверяет доступность и создаёт аренду со снимком тарифа и залога.
     * @param form данные формы выдачи
     * @param employeeUsername логин сотрудника, оформляющего операцию
     * @return сохранённая аренда
     * @throws DomainException при недоступности инвентаря, занятом периоде или некорректных данных
     */
    public Rental issue(RentalForm form, String employeeUsername) {
        if (form.getStartAt() == null || form.getDueAt() == null
                || !form.getDueAt().isAfter(form.getStartAt())) {
            throw new DomainException("Проверьте период аренды");
        }
        EquipmentItem item = itemRepository.findByIdForUpdate(form.getItemId())
                .orElseThrow(() -> new DomainException("Единица инвентаря не найдена"));
        if (item.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new DomainException("Инвентарь недоступен: он выдан, списан или находится на обслуживании");
        }
        bookingService.ensurePeriodFree(item.getId(), form.getStartAt(), form.getDueAt(),
                form.getBookingId());

        Client client = clientRepository.findById(form.getClientId())
                .orElseThrow(() -> new DomainException("Клиент не найден"));
        markBookingIssued(form, client, item);
        UserAccount employee = userRepository.findByUsernameIgnoreCase(employeeUsername)
                .orElseThrow(() -> new DomainException("Сотрудник не найден"));

        Rental rental = new Rental(client, item, employee, form.getStartAt(), form.getDueAt(),
                item.getHourlyRate(), item.getDeposit());
        item.setStatus(EquipmentStatus.RENTED);
        return rentalRepository.save(rental);
    }

    /**
     * Связывает выдачу с оплаченной заявкой и фиксирует момент её использования; чужая или уже использованная заявка отклоняется.
     */
    private void markBookingIssued(RentalForm form, Client client, EquipmentItem item) {
        if (form.getBookingId() == null) {
            return;
        }
        Booking booking = bookingRepository.findByIdForUpdate(form.getBookingId())
                .orElseThrow(() -> new DomainException("Заявка не найдена"));
        boolean matchesRental = booking.getClient().getId().equals(client.getId())
                && booking.getItem().getId().equals(item.getId());
        if (booking.getStatus() != BookingStatus.APPROVED
                || booking.getIssuedAt() != null || !matchesRental) {
            throw new DomainException("Заявка не одобрена, уже использована или не совпадает с выдачей");
        }
        try {
            booking.markIssued(form.getStartAt());
        } catch (IllegalStateException exception) {
            throw new DomainException(exception.getMessage());
        }
    }

    @Transactional
    /**
     * Принимает возврат: рассчитывает сумму, завершает аренду и переводит единицу в состояние по итогам осмотра.
     * @param rentalId идентификатор открытой аренды
     * @param form время возврата, итог осмотра и примечание
     * @return завершённая аренда с итоговыми суммами
     */
    public Rental acceptReturn(Long rentalId, ReturnForm form) {
        Rental rental = rentalRepository.findByIdForUpdate(rentalId)
                .orElseThrow(() -> new DomainException("Активная аренда не найдена"));
        if (rental.getStatus() != RentalStatus.OPEN) {
            throw new DomainException("Эта аренда уже завершена");
        }
        if (form.getReturnedAt() == null) {
            throw new DomainException("Укажите время возврата");
        }
        if (form.getEquipmentStatus() == EquipmentStatus.RENTED
                || form.getEquipmentStatus() == EquipmentStatus.RETIRED) {
            throw new DomainException("После приёмки выберите «Доступен» или «Обслуживание»");
        }

        PricingService.PriceBreakdown price = pricingService.calculate(rental.getStartAt(),
                rental.getDueAt(), form.getReturnedAt(), rental.getHourlyRateSnapshot());
        rental.complete(form.getReturnedAt(), price.rentalAmount(), price.penaltyAmount(),
                form.getConditionNote().trim());
        EquipmentItem item = rental.getItem();
        item.setStatus(form.getEquipmentStatus());
        return rental;
    }

    @Transactional(readOnly = true)
    public BigDecimal revenue() {
        return rentalRepository.totalRevenue();
    }
}
