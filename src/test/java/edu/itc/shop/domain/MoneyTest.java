package edu.itc.shop.domain;

import java.math.BigDecimal;
import java.util.Currency;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Money")
class MoneyTest {

    @Test
    @DisplayName("of() keeps two decimals")
    void ofKeepsScale() {
        Money m = Money.of("10.00");
        assertEquals(2, m.amount().scale());
        assertEquals(new BigDecimal("10.00"), m.amount());
    }

    @Test
    @DisplayName("plus() sums two amounts in the same currency")
    void plusAddsTwoAmounts() {
        Money sum = Money.of("12.50").plus(Money.of("7.40"));
        assertThat(sum).isEqualTo(Money.of("19.90"));
    }

    @Test
    @DisplayName("times() multiplies amount by integer quantity")
    void timesMultipliesAmount() {
        Money total = Money.of("15.25").times(3);
        assertThat(total).isEqualTo(Money.of("45.75"));
    }

    @Test
    @DisplayName("negative amount is rejected with clear message")
    void negativeAmountIsRejected() {
        IllegalArgumentException ex = assertThrows(
            IllegalArgumentException.class,
            () -> Money.of("-1.00")
        );
        assertThat(ex.getMessage()).containsIgnoringCase("negative");
    }

    @Test
    @DisplayName("adding different currencies throws")
    void differentCurrenciesThrow() {
        Money eur = Money.of("10.00");
        Money usd = new Money(new BigDecimal("10.00"), Currency.getInstance("USD"));
        assertThrows(IllegalArgumentException.class, () -> eur.plus(usd));
    }

    @Nested
    @DisplayName("rounding")
    class Rounding {

        @Test
        @DisplayName("rounds half-up at scale 2")
        void roundsHalfUp() {
            Money rounded = Money.of("10.005");
            assertThat(rounded).isEqualTo(Money.of("10.01"));
        }

        @Test
        @DisplayName("applies 15% discount on 100.00 to yield 85.00")
        void percentOffFifteenPercent() {
            Money discounted = Money.of("100.00").percentOff(Percent.of(15));
            assertThat(discounted).isEqualTo(Money.of("85.00"));
        }
    }
}