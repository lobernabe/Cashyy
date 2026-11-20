package ca.umanitoba.comp3350.cashyy;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDBServiceTest;
import ca.umanitoba.comp3350.cashyy.business.ReceiptTextAssemblerTest;
import ca.umanitoba.comp3350.cashyy.business.TextExtractorTest;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistenceStubTest;
import ca.umanitoba.comp3350.cashyy.tests.business.ExpenseServiceTest;
import ca.umanitoba.comp3350.cashyy.tests.business.InsightServiceTest;
import ca.umanitoba.comp3350.cashyy.tests.objects.ExpenseTest;

/**
 * Runs all unit tests.
 */
@RunWith(Suite.class)
@Suite.SuiteClasses({
        ExpenseTest.class,
        ExpensePersistenceStubTest.class,
        ExpenseDBServiceTest.class,
        ExpenseServiceTest.class,
        TextExtractorTest.class,
        ReceiptTextAssemblerTest.class,
        InsightServiceTest.class
})
public class AllTests {

}
