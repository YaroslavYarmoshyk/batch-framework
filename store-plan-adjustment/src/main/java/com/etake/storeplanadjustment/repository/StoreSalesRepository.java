package com.etake.storeplanadjustment.repository;

import com.etake.storeplanadjustment.model.StoreMonthSales;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class StoreSalesRepository {
    private final JdbcClient jdbcClient;

    /**
     * Returns each store's average daily sales (СДП) per calendar month within
     * {@code [fromDate, toDateExclusive)}: the month's turnover ({@code SUM(units * discount_price)})
     * divided by the number of days that had positive sales, so days the store was closed don't drag
     * the average down. A store/month with no sales at all is absent from the result. Read-only.
     */
    public List<StoreMonthSales> findAverageDailySales(final Collection<String> storeIds,
                                                       final LocalDate fromDate,
                                                       final LocalDate toDateExclusive) {
        if (storeIds.isEmpty()) {
            return List.of();
        }
        return jdbcClient.sql("""
                        SELECT d.store_id                AS store_id,
                               YEAR(d.sales_date)        AS year,
                               MONTH(d.sales_date)       AS month,
                               AVG(d.turnover)           AS average_daily_sales
                        FROM (SELECT t.location_id                    AS store_id,
                                     CONVERT(DATE, t.datetime)        AS sales_date,
                                     SUM(t.units * t.discount_price)  AS turnover
                              FROM transactions t
                              WHERE t.location_id IN (:storeIds)
                                AND t.datetime >= :fromDate
                                AND t.datetime < :toDate
                              GROUP BY t.location_id, CONVERT(DATE, t.datetime)) d
                        WHERE d.turnover > 0
                        GROUP BY d.store_id, YEAR(d.sales_date), MONTH(d.sales_date);
                        """)
                .param("storeIds", storeIds)
                .param("fromDate", fromDate)
                .param("toDate", toDateExclusive)
                .query(StoreMonthSales.class)
                .list();
    }
}
