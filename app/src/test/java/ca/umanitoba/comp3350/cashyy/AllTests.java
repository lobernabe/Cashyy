package ca.umanitoba.comp3350.cashyy;

import ca.umanitoba.comp3350.cashyy.business.BudgetServiceTest;
import ca.umanitoba.comp3350.cashyy.business.CategoryServiceTest;
import ca.umanitoba.comp3350.cashyy.business.ExpenseServiceTest;
import ca.umanitoba.comp3350.cashyy.business.InsightServiceTest;
import ca.umanitoba.comp3350.cashyy.business.ReceiptServiceTest;
import ca.umanitoba.comp3350.cashyy.business.ReceiptTextAssemblerTest;
import ca.umanitoba.comp3350.cashyy.business.TextExtractorTest;
import ca.umanitoba.comp3350.cashyy.objects.CategoryTest;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseTest;
import ca.umanitoba.comp3350.cashyy.persistence.CategoryPersistenceStubTest;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistenceStubTest;
import ca.umanitoba.comp3350.cashyy.persistence.defaults.DefaultExpensesTest;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

/**
 * Groups the JVM tests for running as a suite in the IDE.
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
    CategoryTest.class,
    CategoryPersistenceStubTest.class,
    CategoryServiceTest.class,
    BudgetServiceTest.class,
    ExpenseServiceTest.class,
    InsightServiceTest.class,
    ReceiptServiceTest.class,
    ReceiptTextAssemblerTest.class,
    TextExtractorTest.class,
    ExpenseTest.class,
    ExpensePersistenceStubTest.class,
    DefaultExpensesTest.class
})

public class AllTests {
}
