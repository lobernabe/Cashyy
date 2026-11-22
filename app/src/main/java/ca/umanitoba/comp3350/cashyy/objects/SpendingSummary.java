package ca.umanitoba.comp3350.cashyy.objects;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Stores the spending totals and category breakdown for two consecutive months.
 */
public final class SpendingSummary {
    private final BigDecimal currentTotal;
    private final BigDecimal previousTotal;
    private final YearMonth currentMonth;
    private final YearMonth previousMonth;
    private final Map<String, BigDecimal> currentCategoryTotals;
    private final Map<String, BigDecimal> previousCategoryTotals;
    private final Map<String, BigDecimal> categoryPercentageChanges;

    /**
     * Copies the totals and category breakdown for two months.
     *
     * @param currentTotal the current month's total
     * @param previousTotal the previous month's total
     * @param currentMonth the month being summarized
     * @param previousMonth the month used for comparison
     * @param currentCategoryTotals current totals keyed by normalized category name
     * @param previousCategoryTotals previous totals keyed by normalized category name
     * @param categoryPercentageChanges percentage changes by normalized category name,
     * with null values for categories with new spending and a zero previous total
     * @throws NullPointerException if any argument is null
     */
    public SpendingSummary(BigDecimal currentTotal, BigDecimal previousTotal,
                           YearMonth currentMonth, YearMonth previousMonth,
                           Map<String, BigDecimal> currentCategoryTotals,
                           Map<String, BigDecimal> previousCategoryTotals,
                           Map<String, BigDecimal> categoryPercentageChanges) {
        Objects.requireNonNull(currentTotal, "Current total must not be null.");
        Objects.requireNonNull(previousTotal, "Previous total must not be null.");
        Objects.requireNonNull(currentMonth, "Current month must not be null.");
        Objects.requireNonNull(previousMonth, "Previous month must not be null.");
        Objects.requireNonNull(currentCategoryTotals, "Current category totals must not be null.");
        Objects.requireNonNull(previousCategoryTotals, "Previous category totals must not be null.");
        Objects.requireNonNull(categoryPercentageChanges, "Category percentage changes must not be null.");

        this.currentTotal = currentTotal;
        this.previousTotal = previousTotal;
        this.currentMonth = currentMonth;
        this.previousMonth = previousMonth;
        this.currentCategoryTotals = Collections.unmodifiableMap(new HashMap<>(currentCategoryTotals));
        this.previousCategoryTotals = Collections.unmodifiableMap(new HashMap<>(previousCategoryTotals));
        this.categoryPercentageChanges =
                Collections.unmodifiableMap(new HashMap<>(categoryPercentageChanges));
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
     * Returns the current month's category totals by normalized name.
     */
    public Map<String, BigDecimal> getCurrentCategoryTotals() {
        return currentCategoryTotals;
    }

    /**
     * Returns the previous month's category totals by normalized name.
     */
    public Map<String, BigDecimal> getPreviousCategoryTotals() {
        return previousCategoryTotals;
    }

    /**
     * Returns changes by normalized category name, including null for new spending.
     */
    public Map<String, BigDecimal> getCategoryPercentageChanges() {
        return categoryPercentageChanges;
    }
}
