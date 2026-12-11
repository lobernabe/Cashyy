package ca.umanitoba.comp3350.cashyy.business;

import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import org.junit.Test;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.Map;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.persistence.BudgetPersistence;

public class BudgetServiceTest {

    private static final YearMonth MONTH = YearMonth.of(2026, 12);
    private static final long FOOD = 1L;
    private static final long TRANSIT = 2L;

    private final BudgetPersistence persistence = mock(BudgetPersistence.class);
    private final BudgetService service = new BudgetService(persistence);

    @Test
    public void testOverallBudget_WhenEqualToCategoryLimits_ThenSavesExactAmount() {
        BigDecimal total = new BigDecimal("100.01");
        when(persistence.fetchCategoryBudgets(MONTH))
                .thenReturn(Map.of(FOOD, new BigDecimal("45.75"), TRANSIT, new BigDecimal("54.26")));

        service.setOverallBudget(MONTH, total);

        verify(persistence).saveOverallBudget(MONTH, total);
    }

    @Test
    public void testOverallBudget_WhenLessThanCategoryLimits_ThenRejectsWithoutSaving() {
        when(persistence.fetchCategoryBudgets(MONTH))
                .thenReturn(Map.of(FOOD, new BigDecimal("50.00")));

        assertThrows(IllegalArgumentException.class,
                () -> service.setOverallBudget(MONTH, new BigDecimal("49.99")));

        verify(persistence, never()).saveOverallBudget(any(), any());
    }

    @Test
    public void testCategoryBudget_WhenOverallBudgetIsMissing_ThenRejectsWithoutSaving() {
        assertThrows(IllegalArgumentException.class,
                () -> service.setCategoryBudget(MONTH, FOOD, new BigDecimal("25.00")));

        verify(persistence, never()).saveCategoryBudget(any(), anyLong(), any());
    }

    @Test
    public void testCategoryBudget_WhenReplacementFillsOverallBudget_ThenCreditsOldLimit() {
        BigDecimal replacement = new BigDecimal("60.00");
        when(persistence.fetchOverallBudget(MONTH)).thenReturn(new BigDecimal("100.00"));
        when(persistence.fetchCategoryBudgets(MONTH))
                .thenReturn(Map.of(FOOD, new BigDecimal("30.00"), TRANSIT, new BigDecimal("40.00")));

        service.setCategoryBudget(MONTH, FOOD, replacement);

        verify(persistence).fetchCategoryBudgets(MONTH);
        verify(persistence).saveCategoryBudget(MONTH, FOOD, replacement);
    }

    @Test
    public void testCategoryBudget_WhenNewLimitWouldExceedOverall_ThenDoesNotSave() {
        when(persistence.fetchOverallBudget(MONTH)).thenReturn(new BigDecimal("100.00"));
        when(persistence.fetchCategoryBudgets(MONTH))
                .thenReturn(Map.of(TRANSIT, new BigDecimal("80.00")));

        assertThrows(IllegalArgumentException.class,
                () -> service.setCategoryBudget(MONTH, FOOD, new BigDecimal("20.01")));

        verify(persistence, never()).saveCategoryBudget(any(), anyLong(), any());
    }

    @Test
    public void testCategoryBudget_WhenRemoved_ThenDeletesOnlyThatMonthAndCategory() {
        service.removeCategoryBudget(MONTH, TRANSIT);

        verify(persistence).deleteCategoryBudget(MONTH, TRANSIT);
    }

    @Test
    public void testBudgetInputs_WhenInvalid_ThenRejectsBeforeAccessingStorage() {
        assertThrows(NullPointerException.class,
                () -> service.setOverallBudget(null, BigDecimal.ONE));
        assertThrows(NullPointerException.class, () -> service.setOverallBudget(MONTH, null));
        assertThrows(IllegalArgumentException.class,
                () -> service.setCategoryBudget(MONTH, 0L, BigDecimal.ONE));
        assertThrows(IllegalArgumentException.class, () -> service.removeCategoryBudget(MONTH, -1L));

        verifyNoInteractions(persistence);
    }

    @Test
    public void testBudgetAmounts_WhenInvalid_ThenRejectsBeforeReadingOrWritingStorage() {
        BigDecimal[] invalidAmounts = {
                new BigDecimal("-0.01"),
                new BigDecimal("25.001"),
                new BigDecimal("1000000000.00")
        };

        for (BigDecimal amount : invalidAmounts) {
            assertThrows(InvalidAmountException.class, () -> service.setOverallBudget(MONTH, amount));
            assertThrows(InvalidAmountException.class, () -> service.setCategoryBudget(MONTH, FOOD, amount));
        }

        verifyNoInteractions(persistence);
    }

    @Test
    public void testBudgetAmounts_WhenAtCurrencyBoundaries_ThenSavesExactCents() {
        BigDecimal maximum = new BigDecimal("999999999.99");
        when(persistence.fetchOverallBudget(MONTH)).thenReturn(maximum);

        service.setOverallBudget(MONTH, new BigDecimal("999999999.990"));
        service.setCategoryBudget(MONTH, FOOD, new BigDecimal("0.000"));

        verify(persistence).saveOverallBudget(MONTH, maximum);
        verify(persistence).saveCategoryBudget(MONTH, FOOD, new BigDecimal("0.00"));
    }
}
