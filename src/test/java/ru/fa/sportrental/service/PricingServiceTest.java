package ru.fa.sportrental.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();
    private final LocalDateTime start = LocalDateTime.of(2026, 11, 26, 10, 0);

    @Test
    void roundsEveryStartedHourUp() {
        var result = pricingService.calculate(start, start.plusHours(3),
                start.plusHours(2).plusMinutes(1), new BigDecimal("350.00"));

        assertThat(result.rentalAmount()).isEqualByComparingTo("1050.00");
        assertThat(result.penaltyAmount()).isEqualByComparingTo("0.00");
    }

    @Test
    void calculatesPenaltyForEachStartedOverdueHour() {
        var result = pricingService.calculate(start, start.plusHours(2),
                start.plusHours(3).plusMinutes(1), new BigDecimal("300.00"));

        assertThat(result.rentalAmount()).isEqualByComparingTo("1200.00");
        assertThat(result.penaltyAmount()).isEqualByComparingTo("300.00");
        assertThat(result.totalAmount()).isEqualByComparingTo("1500.00");
    }

    @Test
    void immediateReturnHasNoChargeAndNoPenalty() {
        var result = pricingService.calculate(start, start.plusHours(2),
                start, new BigDecimal("200.00"));

        assertThat(result.totalAmount()).isEqualByComparingTo("0.00");
    }

    @Test
    void rejectsReturnBeforeRentalStart() {
        assertThatThrownBy(() -> pricingService.calculate(start, start.plusHours(2),
                start.minusMinutes(1), new BigDecimal("200.00")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("не может предшествовать");
    }

    @Test
    void rejectsInvalidPlannedPeriod() {
        assertThatThrownBy(() -> pricingService.calculate(start, start,
                start.plusHours(1), new BigDecimal("200.00")))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("позже начала");
    }
}
