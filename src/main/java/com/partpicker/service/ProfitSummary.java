package com.partpicker.service;

import java.math.BigDecimal;

/**
 * Aggregated numbers shown at the bottom of the main window.
 *
 * @param stockValueAtCost money currently tied up in unsold parts
 * @param revenue          total sell price of sold parts
 * @param realizedProfit   revenue minus the cost of the sold parts
 */
public record ProfitSummary(int soldCount, int unsoldCount,
                            BigDecimal stockValueAtCost,
                            BigDecimal revenue,
                            BigDecimal realizedProfit) {
}
