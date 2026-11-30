package ru.fa.sportrental.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.Client;
import ru.fa.sportrental.domain.EquipmentCategory;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.domain.Rental;
import ru.fa.sportrental.domain.Role;
import ru.fa.sportrental.domain.UserAccount;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.EquipmentCategoryRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.repository.RentalRepository;
import ru.fa.sportrental.repository.UserAccountRepository;
import ru.fa.sportrental.service.PricingService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Первоначальное заполнение справочников при отсутствии данных.
 */
@Component
@Profile("demo")
public class DemoDataInitializer implements CommandLineRunner {

    private final UserAccountRepository userRepository;
    private final ClientRepository clientRepository;
    private final EquipmentCategoryRepository categoryRepository;
    private final EquipmentItemRepository itemRepository;
    private final RentalRepository rentalRepository;
    private final PasswordEncoder passwordEncoder;
    private final PricingService pricingService;

    public DemoDataInitializer(UserAccountRepository userRepository,
                               ClientRepository clientRepository,
                               EquipmentCategoryRepository categoryRepository,
                               EquipmentItemRepository itemRepository,
                               RentalRepository rentalRepository,
                               PasswordEncoder passwordEncoder,
                               PricingService pricingService) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.categoryRepository = categoryRepository;
        this.itemRepository = itemRepository;
        this.rentalRepository = rentalRepository;
        this.passwordEncoder = passwordEncoder;
        this.pricingService = pricingService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        UserAccount admin = userRepository.save(new UserAccount("admin",
                passwordEncoder.encode("Admin123!"), "Администратор пункта проката",
                "admin@sport-rental.local", Role.ADMIN));
        UserAccount employee = userRepository.save(new UserAccount("employee",
                passwordEncoder.encode("Employee123!"), "Марина Соколова",
                "employee@sport-rental.local", Role.EMPLOYEE));
        UserAccount clientUser = userRepository.save(new UserAccount("client",
                passwordEncoder.encode("Client123!"), "Иван Петров",
                "client@example.ru", Role.CLIENT));

        Client client = new Client("Иван Петров", "+7 (916) 555-01-20",
                "client@example.ru", "45 12 345678");
        client.setUser(clientUser);
        clientRepository.save(client);
        clientRepository.save(new Client("Анна Смирнова", "+7 (916) 555-01-21",
                "anna@example.ru", "45 13 456789"));

        EquipmentCategory winter = categoryRepository.save(new EquipmentCategory("Зимний спорт",
                "Лыжи, сноуборды и комплектующие для зимних маршрутов"));
        EquipmentCategory cycle = categoryRepository.save(new EquipmentCategory("Велоспорт",
                "Горные и городские велосипеды, защитная экипировка"));
        EquipmentCategory water = categoryRepository.save(new EquipmentCategory("Водный спорт",
                "Сапборды, вёсла и спасательные жилеты"));
        EquipmentCategory camping = categoryRepository.save(new EquipmentCategory("Туризм",
                "Палатки и снаряжение для походов выходного дня"));

        List<EquipmentItem> items = itemRepository.saveAll(List.of(
                item("SKI-001", "Лыжи Fischer RC4", winter, "350.00", "5000.00"),
                item("SKI-002", "Лыжи Atomic Redster", winter, "380.00", "5000.00"),
                item("SNB-001", "Сноуборд Burton Custom", winter, "450.00", "7000.00"),
                item("BKE-001", "Велосипед Trek Marlin 7", cycle, "300.00", "6000.00"),
                item("BKE-002", "Велосипед Cube Aim", cycle, "280.00", "5500.00"),
                item("BKE-003", "Велосипед Stels Navigator", cycle, "220.00", "4000.00"),
                item("SUP-001", "SUP-доска Gladiator Pro", water, "400.00", "6000.00"),
                item("SUP-002", "SUP-доска Aqua Marina", water, "350.00", "5000.00"),
                item("TNT-001", "Палатка Naturehike Cloud Up", camping, "200.00", "3000.00"),
                item("TNT-002", "Палатка Tramp Lite Camp", camping, "180.00", "2500.00")));

        Rental active = new Rental(client, items.get(0), employee,
                LocalDateTime.now().minusHours(3), LocalDateTime.now().plusHours(3),
                items.get(0).getHourlyRate(), items.get(0).getDeposit());
        items.get(0).setStatus(EquipmentStatus.RENTED);
        rentalRepository.save(active);

        Rental returned = new Rental(client, items.get(3), employee,
                LocalDateTime.now().minusDays(5), LocalDateTime.now().minusDays(5).plusHours(2),
                items.get(3).getHourlyRate(), items.get(3).getDeposit());
        LocalDateTime returnedAt = returned.getDueAt().plusMinutes(75);
        PricingService.PriceBreakdown price = pricingService.calculate(returned.getStartAt(),
                returned.getDueAt(), returnedAt, returned.getHourlyRateSnapshot());
        returned.complete(returnedAt, price.rentalAmount(), price.penaltyAmount(),
                "Состояние исправное, замечаний нет");
        rentalRepository.save(returned);

        items.get(5).setStatus(EquipmentStatus.MAINTENANCE);
        itemRepository.saveAll(items);
        userRepository.save(admin);
    }

    private EquipmentItem item(String number, String name, EquipmentCategory category,
                               String rate, String deposit) {
        return new EquipmentItem(number, name, category, new BigDecimal(rate),
                new BigDecimal(deposit), "Исправно, проверено перед выдачей");
    }
}
