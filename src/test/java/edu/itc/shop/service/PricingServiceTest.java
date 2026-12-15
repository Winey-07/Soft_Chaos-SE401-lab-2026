package edu.itc.shop.service;

import edu.itc.shop.domain.Money;
import java.util.Currency;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("PricingService")
class PricingServiceTest {

    static TaxTable taxes;
    PricingService pricing;

    @BeforeAll
    static void loadTaxTable() {
        taxes = TaxTable.load("eu-2026");
    }

    @BeforeEach
    void setUp() {
        pricing = new PricingService(taxes);
    }

    @AfterEach
    void tearDown() {
        pricing = null;
    }

    @Test
    @DisplayName("gross() calculates German VAT and 3-line breakdown")
    void grossForGermany() {
        Money net = Money.of("10.00");
        Money gross = pricing.gross(net, "DE");
        List<PriceLine> lines = pricing.breakdown(net, "DE");

        assertAll("gross",
            () -> assertEquals(Money.of("11.90"), gross),
            () -> assertEquals(Currency.getInstance("EUR"), gross.currency()),
            () -> assertEquals(3, lines.size())
        );
    }

    @Test
    @DisplayName("breakdown() for DE contains net, VAT 19 %, and gross lines")
    void breakdownForGermany() {
        List<PriceLine> lines = pricing.breakdown(Money.of("10.00"), "DE");

        assertThat(lines)
            .extracting(PriceLine::label, PriceLine::amount)
            .containsExactly(
                tuple("net", Money.of("10.00")),
                tuple("VAT 19 %", Money.of("1.90")),
                tuple("gross", Money.of("11.90"))
            );
    }

    @Test
    @DisplayName("breakdown() for FR contains net, VAT 20 %, and gross lines")
    void breakdownForFrance() {
        List<PriceLine> lines = pricing.breakdown(Money.of("100.00"), "FR");

        assertThat(lines)
            .extracting(PriceLine::label, PriceLine::amount)
            .containsExactly(
                tuple("net", Money.of("100.00")),
                tuple("VAT 20 %", Money.of("20.00")),
                tuple("gross", Money.of("120.00"))
            );
    }

    @Nested
    @DisplayName("when country is unknown")
    class WhenCountryIsUnknown {

        @Test
        @DisplayName("throws IllegalArgumentException containing country code XX")
        void unknownCountryThrows() {
            IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> pricing.gross(Money.of("10.00"), "XX")
            );
            assertThat(ex.getMessage()).contains("XX");
        }
    }
}