package ca.umanitoba.comp3350.cashyy.objects;

import java.time.YearMonth;
import java.util.Map;

/**
 * Stores the spending totals and category breakdown for two consecutive months.
 */
public class SpendingSummary 
{
    private final double currentTotal;
    private final double previousTotal;
    private final double difference;
    private final YearMonth currentMonth;
    private final YearMonth previousMonth;
    private final Map<ExpenseCategory, Double> currCategoryTotals;
    private final Map<ExpenseCategory, Double> prevCategoryTotals;
    private final Map<ExpenseCategory, Double> differenceMap;

    /**
     * Creates a spending summary.
     *
     * @param currentTotal       total spending in the current month
     * @param previousTotal      total spending in the previous month
     * @param difference         difference between current and previous totals
     * @param currentMonth       month represented by the current totals
     * @param previousMonth      month represented by the previous totals
     * @param currCategoryTotals current-month totals grouped by category
     * @param prevCategoryTotals previous-month totals grouped by category
     */
    public SpendingSummary(double currentTotal, double previousTotal, double difference, YearMonth currentMonth, YearMonth previousMonth,
                             Map<ExpenseCategory, Double> currCategoryTotals, Map<ExpenseCategory, Double> prevCategoryTotals, 
                            Map<ExpenseCategory, Double> differenceMap) 
    {
        this.currentTotal = currentTotal;
        this.previousTotal = previousTotal;
        this.difference = difference;
        this.currentMonth = currentMonth;
        this.previousMonth = previousMonth;
        this.currCategoryTotals = currCategoryTotals;
        this.prevCategoryTotals = prevCategoryTotals;
        this.differenceMap = differenceMap;
    }

    /**
     * Returns total spending in the current month.
     */
    public double getCurrentTotal() 
    {
        return currentTotal;
    }

    /**
     * Returns total spending in the previous month.
     */
    public double getPreviousTotal() 
    {
        return previousTotal;
    }

    /**
     * Returns the current month's total minus the previous month's total.
     */
    public double getDifference() 
    {
        return difference;
    }

    /**
     * Returns the month represented by the current totals.
     */
    public YearMonth getCurrentMonth() 
    {
        return currentMonth;
    }

    /**
     * Returns the month represented by the previous totals.
     */
    public YearMonth getPreviousMonth() 
    {
        return previousMonth;
    }

    /**
     * Returns current-month totals grouped by category.
     */
    public Map<ExpenseCategory, Double> getCurrCategoryTotals() 
    {
        return currCategoryTotals;
    }

    /**
     * Returns previous-month totals grouped by category.
     */
    public Map<ExpenseCategory, Double> getPrevCategoryTotals() 
    {
        return prevCategoryTotals;
    }

    /**
     * Returns the percentage differences grouped by category.
     * A null value means the category has current-month spending but no
     * previous-month spending to establish a percentage baseline.
     */
    public Map<ExpenseCategory, Double> getDifferenceMap()
    {
        return differenceMap;
    }
}
