package ca.umanitoba.comp3350.cashyy.objects;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

/**
 * Stores the spending totals and category breakdown for two consecutive months.
 */
public class SpendingSummary {
    private final BigDecimal currentTotal;
    private final BigDecimal previousTotal;
    private final BigDecimal difference;
    private final YearMonth currentMonth;
    private final YearMonth previousMonth;
    private final Map<String, BigDecimal> currCategoryTotals;
    private final Map<String, BigDecimal> prevCategoryTotals;
    private final Map<String, Double> differenceMap;

    /**
     * Creates a summary for two months.
     */
    public SpendingSummary(BigDecimal currentTotal, BigDecimal previousTotal,
                            YearMonth currentMonth, YearMonth previousMonth,
                            Map<String, BigDecimal> currCategoryTotals,
                            Map<String, BigDecimal> prevCategoryTotals,
                            Map<String, Double> differenceMap) {
        this.currentTotal = currentTotal;
        this.previousTotal = previousTotal;
        this.difference = currentTotal.subtract(previousTotal);
        this.currentMonth = currentMonth;
        this.previousMonth = previousMonth;
        this.currCategoryTotals = currCategoryTotals;
        this.prevCategoryTotals = prevCategoryTotals;
        this.differenceMap = differenceMap;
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
     * Returns the difference between the two totals.
     */
    public BigDecimal getDifference() {
        return difference;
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
     * Returns the current month's category totals.
     */
    public Map<String, BigDecimal> getCurrCategoryTotals() {
        return currCategoryTotals;
    }

    /**
     * Returns the previous month's category totals.
     */
    public Map<String, BigDecimal> getPrevCategoryTotals() {
        return prevCategoryTotals;
    }

    /**
     * Returns percentage differences grouped by normalized category name.
     */
    public Map<String, Double> getDifferenceMap() {
        return differenceMap;
    }
}
