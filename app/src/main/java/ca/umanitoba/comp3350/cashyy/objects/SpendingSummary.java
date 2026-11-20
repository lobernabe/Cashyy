package ca.umanitoba.comp3350.cashyy.objects;

import java.time.YearMonth;
import java.util.Map;

/**
 * Stores the spending totals and category breakdown for two consecutive months.
 */
public class SpendingSummary {
    private final double currentTotal;
    private final double previousTotal;
    private final double difference;
    private final YearMonth currentMonth;
    private final YearMonth previousMonth;
    private final Map<String, Double> currCategoryTotals;
    private final Map<String, Double> prevCategoryTotals;
    private final Map<String, Double> differenceMap;

    /**
     * Creates a summary for two months.
     */
    public SpendingSummary(double currentTotal, double previousTotal,
                            YearMonth currentMonth, YearMonth previousMonth,
                            Map<String, Double> currCategoryTotals,
                            Map<String, Double> prevCategoryTotals,
                            Map<String, Double> differenceMap) {
        this.currentTotal = currentTotal;
        this.previousTotal = previousTotal;
        this.difference = currentTotal - previousTotal;
        this.currentMonth = currentMonth;
        this.previousMonth = previousMonth;
        this.currCategoryTotals = currCategoryTotals;
        this.prevCategoryTotals = prevCategoryTotals;
        this.differenceMap = differenceMap;
    }

    /**
     * Returns the current month's total.
     */
    public double getCurrentTotal() {
        return currentTotal;
    }

    /**
     * Returns the previous month's total.
     */
    public double getPreviousTotal() {
        return previousTotal;
    }

    /**
     * Returns the difference between the two totals.
     */
    public double getDifference() {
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
    public Map<String, Double> getCurrCategoryTotals() {
        return currCategoryTotals;
    }

    /**
     * Returns the previous month's category totals.
     */
    public Map<String, Double> getPrevCategoryTotals() {
        return prevCategoryTotals;
    }

    /**
     * Returns percentage differences grouped by normalized category name.
     */
    public Map<String, Double> getDifferenceMap() {
        return differenceMap;
    }
}
