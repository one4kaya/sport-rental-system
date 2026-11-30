package ru.fa.sportrental.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Booking;
import ru.fa.sportrental.domain.BookingStatus;
import ru.fa.sportrental.domain.Client;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.domain.Payment;
import ru.fa.sportrental.payment.PaymentService;
import ru.fa.sportrental.repository.BookingRepository;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.web.form.BookingForm;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ClientRepository clientRepository;
    private final EquipmentItemRepository itemRepository;
    private final PaymentService paymentService;
    private final Duration noShowGrace;

    public BookingService(BookingRepository bookingRepository,
                          ClientRepository clientRepository,
                          EquipmentItemRepository itemRepository,
                          PaymentService paymentService,
                          @Value("${booking.no-show-grace:PT30M}") Duration noShowGrace) {
        this.bookingRepository = bookingRepository;
        this.clientRepository = clientRepository;
        this.itemRepository = itemRepository;
        this.paymentService = paymentService;
        this.noShowGrace = noShowGrace;
    }

    @Transactional(readOnly = true)
    public List<Booking> all() {
        return bookingRepository.findAll(Sort.by(Sort.Direction.DESC, "desiredStartAt"));
    }

    @Transactional(readOnly = true)
    /**
     * Подтверждённые брони, готовые к выдаче.
     */
    public List<Booking> approvedForIssue() {
        return bookingRepository.findByStatusAndIssuedAtIsNull(BookingStatus.APPROVED,
                Sort.by("desiredStartAt"));
    }

    @Transactional(readOnly = true)
    /**
     * Брони клиента со статусом платежа по имени учётной записи.
     */
    public List<Booking> forClient(String username) {
        Client client = getClient(username);
        return bookingRepository.findByClientId(client.getId(),
                Sort.by(Sort.Direction.DESC, "desiredStartAt"));
    }

    @Transactional
    /**
     * Создаёт бронь и связанный платёж в одной транзакции: проверяет период и свободность единицы, сумму определяет по тарифу.
     * @param username логин клиента
     * @param form параметры брони
     * @return созданный ожидающий платёж
     * @throws DomainException при прошедшем начале, недоступной единице или занятом периоде
     */
    public Payment create(String username, BookingForm form) {
        if (form.getDesiredStartAt() == null
                || !form.getDesiredStartAt().isAfter(LocalDateTime.now())) {
            throw new DomainException("Желаемое начало должно быть в будущем");
        }
        EquipmentItem item = itemRepository.findById(form.getItemId())
                .orElseThrow(() -> new DomainException("Единица инвентаря не найдена"));
        if (item.getStatus() == EquipmentStatus.RETIRED
                || item.getStatus() == EquipmentStatus.MAINTENANCE) {
            throw new DomainException("Инвентарь выведен из проката или на обслуживании");
        }
        LocalDateTime start = form.getDesiredStartAt();
        LocalDateTime end = start.plusHours(form.getDurationHours());
        ensurePeriodFree(item.getId(), start, end, null);
        Client client = getClient(username);
        Booking booking = new Booking(client, item, start,
                form.getDurationHours(), form.getComment() == null ? "" : form.getComment().trim());
        bookingRepository.save(booking);
        return paymentService.createPaymentFor(booking);
    }

    @Transactional
    /**
     * Отменяет бронь; если бронь уже оплачена, инициирует возврат денег через платёжный шлюз.
     */
    public void cancel(Long id, String username) {
        Booking booking = get(id);
        Client client = getClient(username);
        if (!booking.getClient().getId().equals(client.getId())) {
            throw new DomainException("Можно отменить только собственную бронь");
        }
        if (booking.getStatus() == BookingStatus.APPROVED) {
            if (!LocalDateTime.now().isBefore(booking.getDesiredStartAt())) {
                throw new DomainException("Отмена с возвратом возможна до начала брони");
            }
            paymentService.refundFor(booking);
        }
        if (booking.getStatus() != BookingStatus.PENDING
                && booking.getStatus() != BookingStatus.APPROVED) {
            throw new DomainException("Бронь уже закрыта");
        }
        booking.changeStatus(BookingStatus.CANCELLED);
    }

    @Transactional
    /**
     * Отмечает неявку клиента; допускается только после истечения времени ожидания.
     */
    public void markNoShow(Long id) {
        Booking booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new DomainException("Бронь не найдена"));
        if (booking.getStatus() != BookingStatus.APPROVED || booking.getIssuedAt() != null) {
            throw new DomainException("Отметить неявку можно только по оплаченной "
                    + "непогашенной брони");
        }
        if (!LocalDateTime.now().isAfter(booking.getDesiredStartAt().plus(noShowGrace))) {
            throw new DomainException("Бронь ещё в пределах времени ожидания");
        }
        booking.changeStatus(BookingStatus.NO_SHOW);
    }

    /**
     * Резерв: период оплаченной брони закрепляется за клиентом, поэтому новые
     * брони и выдачи не должны пересекаться с ним.
     */
    @Transactional(readOnly = true)
    /**
     * Отклоняет период, если он пересекается с подтверждёнными бронями единицы.
     */
    public void ensurePeriodFree(Long itemId, LocalDateTime start, LocalDateTime end,
                                 Long exceptBookingId) {
        List<Booking> reserved = bookingRepository
                .findByItemIdAndStatusAndIssuedAtIsNull(itemId, BookingStatus.APPROVED);
        for (Booking existing : reserved) {
            if (exceptBookingId != null && exceptBookingId.equals(existing.getId())) {
                continue;
            }
            boolean overlaps = existing.getDesiredStartAt().isBefore(end)
                    && start.isBefore(existing.endAt());
            if (overlaps) {
                throw new DomainException("Инвентарь занят бронью №" + existing.getId()
                        + " на выбранный период");
            }
        }
    }

    private Booking get(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new DomainException("Бронь не найдена"));
    }

    private Client getClient(String username) {
        return clientRepository.findByUserUsername(username)
                .orElseThrow(() -> new DomainException("Профиль клиента не найден"));
    }
}
