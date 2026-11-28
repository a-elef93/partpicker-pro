package com.partpicker;

import com.partpicker.model.Category;
import com.partpicker.model.Part;
import com.partpicker.model.Status;
import com.partpicker.service.ProfitCalculator;
import com.partpicker.service.ProfitSummary;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProfitCalculatorTest {

    private static Part part(Status status, String buy, String sell, LocalDate purchased) {
        return new Part(null, "Test", Category.GPU, status,
                new BigDecimal(buy), sell == null ? null : new BigDecimal(sell),
                "", purchased, null, "");
    }

    @Test
    void profitOnlyForSoldParts() {
        Part sold = part(Status.SOLD, "100", "150", LocalDate.now());
        Part listed = part(Status.LISTED, "100", "150", LocalDate.now());

        assertEquals(0, new BigDecimal("50").compareTo(sold.profit().orElseThrow()));
        assertTrue(listed.profit().isEmpty());
    }

    @Test
    void summaryAddsUpCorrectly() {
        List<Part> parts = List.of(
                part(Status.SOLD, "100", "150", LocalDate.now()),
                part(Status.SOLD, "80", "70", LocalDate.now()),     // sold at a loss
                part(Status.IN_STOCK, "200", null, LocalDate.now()),
                part(Status.LISTED, "50", "90", LocalDate.now()));

        ProfitSummary s = ProfitCalculator.summarize(parts);

        assertEquals(2, s.soldCount());
        assertEquals(2, s.unsoldCount());
        assertEquals(0, new BigDecimal("250").compareTo(s.stockValueAtCost()));
        assertEquals(0, new BigDecimal("220").compareTo(s.revenue()));
        assertEquals(0, new BigDecimal("40").compareTo(s.realizedProfit()));
    }

    @Test
    void emptyInventoryGivesZeros() {
        ProfitSummary s = ProfitCalculator.summarize(List.of());
        assertEquals(0, s.soldCount());
        assertEquals(0, BigDecimal.ZERO.compareTo(s.realizedProfit()));
    }

    @Test
    void stalePartsAreDetected() {
        LocalDate today = LocalDate.of(2026, 11, 27);
        assertFalse(part(Status.IN_STOCK, "10", null, today.minusDays(30)).isStale(today));
        assertTrue(part(Status.IN_STOCK, "10", null, today.minusDays(31)).isStale(today));
        assertFalse(part(Status.SOLD, "10", "20", today.minusDays(90)).isStale(today));
    }
}
