package com.etake.storeplanadjustment.model;

import java.math.BigDecimal;

/**
 * A store's average daily sales (СДП) for one calendar month: the month's turnover divided by the
 * number of days in it that had any sales.
 */
public record StoreMonthSales(
        String storeId,
        int year,
        int month,
        BigDecimal averageDailySales
) {
}
