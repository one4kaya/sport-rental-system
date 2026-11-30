package ru.fa.sportrental.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.sportrental.domain.BookingStatus;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.domain.RentalStatus;
import ru.fa.sportrental.repository.BookingRepository;
import ru.fa.sportrental.repository.ClientRepository;
import ru.fa.sportrental.repository.EquipmentItemRepository;
import ru.fa.sportrental.repository.RentalRepository;
import ru.fa.sportrental.repository.UserAccountRepository;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

/**
 * Сводные показатели пункта: состояния, выручка и среднее ожидание выдачи.
 */
@Service
public class StatisticsService {

    private final EquipmentItemRepository itemRepository;
    private final ClientRepository clientRepository;
    private final RentalRepository rentalRepository;
    private final BookingRepository bookingRepository;
    private final UserAccountRepository userRepository;

    public StatisticsService(EquipmentItemRepository itemRepository,
                             ClientRepository clientRepository,
                             RentalRepository rentalRepository,
                             BookingRepository bookingRepository,
                             UserAccountRepository userRepository) {
        this.itemRepository = itemRepository;
        this.clientRepository = clientRepository;
        this.rentalRepository = rentalRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    /**
     * Сводка состояния пункта: единицы по статусам, клиенты, открытые аренды, ожидающие брони, выручка и среднее ожидание выдачи.
     */
    public DashboardStatistics dashboard() {
        long availableItems = itemRepository.countByStatus(EquipmentStatus.AVAILABLE);
        long rentedItems = itemRepository.countByStatus(EquipmentStatus.RENTED);
        long maintenanceItems = itemRepository.countByStatus(EquipmentStatus.MAINTENANCE);
        double averageWaitHours = bookingRepository.findByIssuedAtIsNotNull().stream()
                .mapToDouble(booking -> Duration.between(
                        booking.getCreatedAt(), booking.getIssuedAt()).toMillis() / 3_600_000.0)
                .average()
                .orElse(0.0);
        List<ChartValue> equipmentValues = List.of(
                new ChartValue("Доступно", availableItems),
                new ChartValue("Выдано", rentedItems),
                new ChartValue("Обслуживание", maintenanceItems));
        List<ChartValue> revenueValues = rentalRepository.revenueByCategory().stream()
                .map(value -> new ChartValue(value.getLabel(), value.getValue()))
                .toList();
        return new DashboardStatistics(
                itemRepository.count(), availableItems, rentedItems, maintenanceItems,
                clientRepository.count(), userRepository.count(),
                rentalRepository.countByStatus(RentalStatus.OPEN),
                bookingRepository.countByStatus(BookingStatus.PENDING), averageWaitHours,
                rentalRepository.totalRevenue(), equipmentValues, revenueValues);
    }

    public record DashboardStatistics(long totalItems, long availableItems, long rentedItems,
                                      long maintenanceItems, long clients, long totalUsers,
                                      long activeRentals, long pendingBookings,
                                      double averageWaitHours, BigDecimal revenue,
                                      List<ChartValue> equipmentValues,
                                      List<ChartValue> revenueValues) {
    }

    public record ChartValue(String label, Number value) {
    }
}
