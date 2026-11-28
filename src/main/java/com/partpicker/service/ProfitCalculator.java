package com.partpicker.service;

import com.partpicker.model.Part;
import com.partpicker.model.Status;

import java.math.BigDecimal;
import java.util.List;

public final class ProfitCalculator {

    private ProfitCalculator() {
    }

    public static ProfitSummary summarize(List<Part> parts) {
        int sold = 0;
        int unsold = 0;
        BigDecimal stockValue = BigDecimal.ZERO;
        BigDecimal revenue = BigDecimal.ZERO;
        BigDecimal profit = BigDecimal.ZERO;

        for (Part p : parts) {
            if (p.getStatus() == Status.SOLD && p.getSellPrice() != null) {
                sold++;
                revenue = revenue.add(p.getSellPrice());
                profit = profit.add(p.getSellPrice().subtract(p.getBuyPrice()));
            } else if (p.getStatus() != Status.SOLD) {
                unsold++;
                stockValue = stockValue.add(p.getBuyPrice());
            }
        }
        return new ProfitSummary(sold, unsold, stockValue, revenue, profit);
    }
}
