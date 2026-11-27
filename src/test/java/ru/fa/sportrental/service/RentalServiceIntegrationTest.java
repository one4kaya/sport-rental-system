package ru.fa.sportrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Booking;
import ru.fa.sportrental.domain.BookingStatus;
import ru.fa.sportrental.domain.Client;
import ru.fa.sportrental.domain.EquipmentCategory;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.domain.Rental;
import ru.fa.sportrental.domain.RentalStatus;
import ru.fa.sportrental.domain.Role;
import ru.fa.sportrental.domain.UserAccount;
import ru.fa.sportrental.repository.BookingRepository;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.EquipmentCategoryRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.repository.RentalRepository;
import ru.fa.sportrental.repository.UserAccountRepository;
import ru.fa.sportrental.web.form.RentalForm;
import ru.fa.sportrental.web.form.ReturnForm;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RentalServiceIntegrationTest {

    @Autowired private RentalService rentalService;
    @Autowired private RentalRepository rentalRepository;
    @Autowired private EquipmentItemRepository itemRepository;
    @Autowired private EquipmentCategoryRepository categoryRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private UserAccountRepository userRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private StatisticsService statisticsService;

    private Client client;
    private EquipmentItem item;
    private LocalDateTime start;

    @BeforeEach
    void setUp() {
        UserAccount employee = userRepository.save(new UserAccount("staff", "{bcrypt}hash",
                "Сотрудник Тестов", "staff@test.local", Role.EMPLOYEE));
        client = clientRepository.save(new Client("Клиент Тестов", "+79990000001",
                "client@test.local", "123"));
        EquipmentCategory category = categoryRepository.save(new EquipmentCategory("Тест", "Тестовая категория"));
        item = itemRepository.save(new EquipmentItem("TEST-001", "Тестовые лыжи", category,
                new BigDecimal("300.00"), new BigDecimal("5000.00"), "Исправно"));
        start = LocalDateTime.now().minusHours(3).withNano(0);
        employee.setEnabled(true);
    }

    @Test
    void issueLocksItemAndPreventsSecondRental() {
        Rental rental = rentalService.issue(rentalForm(), "staff");

        assertThat(rental.getId()).isNotNull();
        assertThat(item.getStatus()).isEqualTo(EquipmentStatus.RENTED);
        assertThat(rental.getHourlyRateSnapshot()).isEqualByComparingTo("300.00");
        assertThatThrownBy(() -> rentalService.issue(rentalForm(), "staff"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("недоступен");
    }

    @Test
    void returnCalculatesPriceAndReleasesItem() {
        Rental rental = rentalService.issue(rentalForm(), "staff");
        ReturnForm form = new ReturnForm();
        form.setReturnedAt(rental.getDueAt().plusMinutes(75));
        form.setConditionNote("Повреждений нет");
        form.setEquipmentStatus(EquipmentStatus.AVAILABLE);

        Rental completed = rentalService.acceptReturn(rental.getId(), form);

        assertThat(completed.getStatus()).isEqualTo(RentalStatus.RETURNED);
        assertThat(completed.getRentalAmount()).isEqualByComparingTo("1200.00");
        assertThat(completed.getPenaltyAmount()).isEqualByComparingTo("300.00");
        assertThat(completed.getTotalAmount()).isEqualByComparingTo("1500.00");
        assertThat(item.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
        assertThat(rentalRepository.totalRevenue()).isEqualByComparingTo("1500.00");
    }

    @Test
    void damagedItemIsSentToMaintenance() {
        Rental rental = rentalService.issue(rentalForm(), "staff");
        ReturnForm form = new ReturnForm();
        form.setReturnedAt(start.plusHours(1));
        form.setConditionNote("Требуется ремонт крепления");
        form.setEquipmentStatus(EquipmentStatus.MAINTENANCE);

        rentalService.acceptReturn(rental.getId(), form);

        assertThat(item.getStatus()).isEqualTo(EquipmentStatus.MAINTENANCE);
        assertThat(itemRepository.countByStatus(EquipmentStatus.MAINTENANCE)).isOne();
    }

    @Test
    void approvedBookingIsIssuedOnceAndIncludedInWaitStatistics() {
        Booking booking = bookingRepository.save(new Booking(client, item, start, 2,
                "Заявка на лыжи", start.minusHours(4)));
        booking.changeStatus(BookingStatus.APPROVED);
        RentalForm form = rentalForm();
        form.setBookingId(booking.getId());

        Rental rental = rentalService.issue(form, "staff");

        assertThat(rental.getId()).isNotNull();
        assertThat(booking.getIssuedAt()).isEqualTo(start);
        StatisticsService.DashboardStatistics statistics = statisticsService.dashboard();
        assertThat(statistics.totalUsers()).isEqualTo(1);
        assertThat(statistics.averageWaitHours()).isEqualTo(4.0);
    }

    @Test
    void bookingWithDifferentClientIsRejected() {
        Client anotherClient = clientRepository.save(new Client("Другой Клиент", "+79990000002",
                "another@test.local", "456"));
        Booking booking = bookingRepository.save(new Booking(anotherClient, item, start, 2,
                "Чужая заявка", start.minusHours(4)));
        booking.changeStatus(BookingStatus.APPROVED);
        RentalForm form = rentalForm();
        form.setBookingId(booking.getId());

        assertThatThrownBy(() -> rentalService.issue(form, "staff"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("не совпадает");
        assertThat(booking.getIssuedAt()).isNull();
        assertThat(item.getStatus()).isEqualTo(EquipmentStatus.AVAILABLE);
    }

    private RentalForm rentalForm() {
        RentalForm form = new RentalForm();
        form.setClientId(client.getId());
        form.setItemId(item.getId());
        form.setStartAt(start);
        form.setDueAt(start.plusHours(2));
        return form;
    }
}
