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
import ru.fa.sportrental.domain.Payment;
import ru.fa.sportrental.domain.PaymentStatus;
import ru.fa.sportrental.domain.Role;
import ru.fa.sportrental.domain.UserAccount;
import ru.fa.sportrental.payment.PaymentService;
import ru.fa.sportrental.repository.BookingRepository;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.EquipmentCategoryRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.repository.PaymentRepository;
import ru.fa.sportrental.repository.UserAccountRepository;
import ru.fa.sportrental.web.form.BookingForm;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingPaymentIntegrationTest {

    @Autowired private BookingService bookingService;
    @Autowired private PaymentService paymentService;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private PaymentRepository paymentRepository;
    @Autowired private ClientRepository clientRepository;
    @Autowired private EquipmentItemRepository itemRepository;
    @Autowired private EquipmentCategoryRepository categoryRepository;
    @Autowired private UserAccountRepository userRepository;

    private Client client;
    private EquipmentItem item;
    private LocalDateTime start;

    @BeforeEach
    void setUp() {
        UserAccount account = userRepository.save(new UserAccount("client1", "{bcrypt}hash",
                "Клиент Тестов", "client1@test.local", Role.CLIENT));
        client = clientRepository.save(new Client("Клиент Тестов", "+79990000011",
                "client1@test.local", "123"));
        client.setUser(account);
        clientRepository.save(client);
        EquipmentCategory category = categoryRepository.save(
                new EquipmentCategory("Велосипеды", "Горные велосипеды"));
        item = itemRepository.save(new EquipmentItem("BIKE-001", "Горный велосипед", category,
                new BigDecimal("350.00"), new BigDecimal("5000.00"), "Исправно"));
        start = LocalDateTime.now().plusDays(1).withNano(0);
    }

    @Test
    void bookingCreatesPendingPaymentWithCalculatedAmount() {
        Payment payment = bookingService.create("client1", form(start, 3));

        assertThat(payment.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(payment.getAmount()).isEqualByComparingTo("1050.00");
        assertThat(payment.getBooking().getStatus()).isEqualTo(BookingStatus.PENDING);
        assertThat(payment.getProviderPaymentId()).startsWith("demo-");
    }

    @Test
    void successfulPaymentApprovesBookingAndIsIdempotent() {
        Payment payment = bookingService.create("client1", form(start, 2));
        String providerId = payment.getProviderPaymentId();

        paymentService.handleSucceeded(providerId);
        paymentService.handleSucceeded(providerId);

        Payment updated = paymentRepository.findById(payment.getId()).orElseThrow();
        Booking booking = bookingRepository.findById(payment.getBooking().getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
        assertThat(booking.getStatus()).isEqualTo(BookingStatus.APPROVED);
    }

    @Test
    void paidBookingReservesPeriodAndBlocksOverlappingBookings() {
        Payment first = bookingService.create("client1", form(start, 3));
        paymentService.handleSucceeded(first.getProviderPaymentId());

        assertThatThrownBy(() -> bookingService.create("client1", form(start.plusHours(2), 2)))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("занят бронью");

        Payment nonOverlapping = bookingService.create("client1", form(start.plusHours(4), 1));
        assertThat(nonOverlapping.getId()).isNotNull();
    }

    @Test
    void cancelOfPaidBookingRefundsAndReleasesPeriod() {
        Payment payment = bookingService.create("client1", form(start, 2));
        paymentService.handleSucceeded(payment.getProviderPaymentId());

        bookingService.cancel(payment.getBooking().getId(), "client1");

        Payment refunded = paymentRepository.findById(payment.getId()).orElseThrow();
        Booking cancelled = bookingRepository.findById(payment.getBooking().getId()).orElseThrow();
        assertThat(refunded.getStatus()).isEqualTo(PaymentStatus.REFUNDED);
        assertThat(cancelled.getStatus()).isEqualTo(BookingStatus.CANCELLED);

        Payment next = bookingService.create("client1", form(start, 2));
        assertThat(next.getId()).isNotNull();
    }

    @Test
    void noShowIsMarkedOnlyAfterGraceTimeAndKeepsMoney() {
        Payment payment = bookingService.create("client1", form(start, 2));
        paymentService.handleSucceeded(payment.getProviderPaymentId());
        Long bookingId = payment.getBooking().getId();

        assertThatThrownBy(() -> bookingService.markNoShow(bookingId))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("времени ожидания");

        Booking booking = bookingRepository.findById(bookingId).orElseThrow();
        moveStartToPast(booking);

        bookingService.markNoShow(bookingId);

        Booking updated = bookingRepository.findById(bookingId).orElseThrow();
        Payment kept = paymentRepository.findById(payment.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(BookingStatus.NO_SHOW);
        assertThat(kept.getStatus()).isEqualTo(PaymentStatus.SUCCEEDED);
    }

    @Test
    void unpaidBookingIsCancelledWithoutRefund() {
        Payment payment = bookingService.create("client1", form(start, 2));

        bookingService.cancel(payment.getBooking().getId(), "client1");

        Payment updated = paymentRepository.findById(payment.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(bookingRepository.findById(payment.getBooking().getId()).orElseThrow()
                .getStatus()).isEqualTo(BookingStatus.CANCELLED);
    }

    private void moveStartToPast(Booking booking) {
        org.springframework.test.util.ReflectionTestUtils.setField(
                booking, "desiredStartAt", LocalDateTime.now().minusHours(2));
        bookingRepository.save(booking);
    }

    private BookingForm form(LocalDateTime startAt, int hours) {
        BookingForm form = new BookingForm();
        form.setItemId(item.getId());
        form.setDesiredStartAt(startAt);
        form.setDurationHours(hours);
        form.setComment("");
        return form;
    }
}
