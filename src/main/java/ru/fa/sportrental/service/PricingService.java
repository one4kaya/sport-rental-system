package ru.fa.sportrental.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Расчёт стоимости аренды по начатым часам и отдельная доплата за просрочку.
 */
@Service
public class PricingService {

    private static final BigDecimal PENALTY_RATE = new BigDecimal("0.50");
    private static final int SECONDS_PER_HOUR = 3600;

    /**
     * Рассчитывает стоимость аренды и доплату за просрочку по сохранённому тарифу.
     * @param startAt момент начала аренды
     * @param dueAt плановый срок возврата
     * @param returnedAt фактическое время возврата
     * @param hourlyRate часовой тариф, зафиксированный при выдаче
     * @return составляющие итоговой суммы
     * @throws DomainException если срок не позже начала либо возврат предшествует началу
     */
    public PriceBreakdown calculate(LocalDateTime startAt, LocalDateTime dueAt,
                                    LocalDateTime returnedAt, BigDecimal hourlyRate) {
        if (dueAt.isAfter(startAt) == false) {
            throw new DomainException("Срок возврата должен быть позже начала аренды");
        }
        Duration actualDuration = Duration.between(startAt, returnedAt);
        if (actualDuration.isNegative()) {
            throw new DomainException("Возврат не может предшествовать началу аренды");
        }

        long rentalHours = billableHours(actualDuration);
        long overdueHours = billableHours(Duration.between(dueAt, returnedAt));
        BigDecimal rental = hourlyRate.multiply(BigDecimal.valueOf(rentalHours));
        BigDecimal penalty = hourlyRate.multiply(BigDecimal.valueOf(overdueHours))
                .multiply(PENALTY_RATE);

        return new PriceBreakdown(money(rental), money(penalty));
    }

    /**
     * Количество оплачиваемых часов: положительная длительность округляется вверх до целого часа.
     */
    private long billableHours(Duration duration) {
        if (duration.isNegative() || duration.isZero()) {
            return 0;
        }
        return Math.max(1, (duration.getSeconds() + SECONDS_PER_HOUR - 1) / SECONDS_PER_HOUR);
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Стоимость аренды и доплата за просрочку как неизменяемый результат расчёта.
     */
    public record PriceBreakdown(BigDecimal rentalAmount, BigDecimal penaltyAmount) {
        /**
         * Итоговая сумма: стоимость аренды и доплата вместе.
         */
        public BigDecimal totalAmount() {
            return rentalAmount.add(penaltyAmount);
        }
    }
}
