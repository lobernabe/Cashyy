package ca.umanitoba.comp3350.cashyy.objects;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Stores the spending totals and category breakdown for two consecutive months.
 */
public final class SpendingSummary {
    private final BigDecimal currentTotal;
    private final BigDecimal previousTotal;
    private final YearMonth currentMonth;
    private final YearMonth previousMonth;
    private final List<CategorySpending> spendingByCategory;

    /**
     * Spending for one stored category. The percentage is null when new spending
     * has no previous total to compare against.
     */
    public record CategorySpending(long categoryId, String name, BigDecimal currentTotal,
                                   BigDecimal previousTotal, BigDecimal percentageChange) {
    }

    /**
     * Copies the totals and category breakdown for two months.
     *
     * @param currentTotal the current month's total
     * @param previousTotal the previous month's total
     * @param currentMonth the month being summarized
     * @param previousMonth the month used for comparison
     * @param spendingByCategory spending for each current category, including those with no expenses
     * @throws NullPointerException if any argument is null
     */
    public SpendingSummary(BigDecimal currentTotal, BigDecimal previousTotal,
                           YearMonth currentMonth, YearMonth previousMonth,
                           List<CategorySpending> spendingByCategory) {
        Objects.requireNonNull(currentTotal, "Current total must not be null.");
        Objects.requireNonNull(previousTotal, "Previous total must not be null.");
        Objects.requireNonNull(currentMonth, "Current month must not be null.");
        Objects.requireNonNull(previousMonth, "Previous month must not be null.");
        Objects.requireNonNull(spendingByCategory, "Spending by category must not be null.");

        this.currentTotal = currentTotal;
        this.previousTotal = previousTotal;
        this.currentMonth = currentMonth;
        this.previousMonth = previousMonth;
        this.spendingByCategory = Collections.unmodifiableList(new ArrayList<>(spendingByCategory));
    }

    /**
     * Returns the current month's total.
     */
    public BigDecimal getCurrentTotal() {
        return currentTotal;
    }

    /**
     * Returns the previous month's total.
     */
    public BigDecimal getPreviousTotal() {
        return previousTotal;
    }

    /**
     * Returns the current total minus the previous total.
     */
    public BigDecimal getDifference() {
        return currentTotal.subtract(previousTotal);
    }

    /**
     * Returns the current month.
     */
    public YearMonth getCurrentMonth() {
        return currentMonth;
    }

    /**
     * Returns the previous month.
     */
    public YearMonth getPreviousMonth() {
        return previousMonth;
    }

    /**
     * Returns spending for each current category.
     */
    public List<CategorySpending> getSpendingByCategory() {
        return spendingByCategory;
    }
}
