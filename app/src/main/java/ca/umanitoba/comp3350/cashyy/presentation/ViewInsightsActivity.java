package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.math.BigDecimal;
import java.util.Set;
import java.util.TreeSet;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;

/**
 * Displays spending totals and category insights.
 */
public class ViewInsightsActivity extends BaseActivity {
    private InsightService insightService;
    private TextView currentTotalText;
    private TextView previousTotalText;
    private TextView differenceText;
    private TextView emptyMessage;
    private LinearLayout categoryList;

    /**
     * Sets up the screen, including the shared system-bar insets.
     *
     * @param savedInstanceState previous activity state, or null on first creation
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_view_insights, R.id.main);

        CashyyApplication application = (CashyyApplication) getApplication();
        insightService = application.getInsightService();
        currentTotalText = findViewById(R.id.currentTotalText);
        previousTotalText = findViewById(R.id.previousTotalText);
        differenceText = findViewById(R.id.differenceText);
        emptyMessage = findViewById(R.id.emptyMessage);
        categoryList = findViewById(R.id.categoryList);

        findViewById(R.id.backToMainButton).setOnClickListener(view -> finish());
    }

    /**
     * Reloads the summary whenever the screen becomes visible.
     */
    @Override
    protected void onResume() {
        super.onResume();

        try {
            displayInsights(insightService.getSummary());
        } catch (StorageException exception) {
            Messages.storageLoadFailure(this, exception);
        }
    }

    /**
     * Displays the loaded totals and lists categories in alphabetical order.
     */
    private void displayInsights(SpendingSummary summary) {
        currentTotalText.setText(getString(R.string.insights_current_total,
                summary.getCurrentTotal()));
        previousTotalText.setText(getString(R.string.insights_previous_total,
                summary.getPreviousTotal()));
        differenceText.setText(getString(R.string.insights_difference,
                summary.getDifference()));

        categoryList.removeAllViews();
        Set<String> categoryNames = new TreeSet<>(summary.getCategoryPercentageChanges().keySet());
        emptyMessage.setVisibility(categoryNames.isEmpty() ? View.VISIBLE : View.GONE);

        for (String categoryName : categoryNames) {
            BigDecimal currentTotal = summary.getCurrentCategoryTotals()
                    .getOrDefault(categoryName, BigDecimal.ZERO);
            BigDecimal previousTotal = summary.getPreviousCategoryTotals()
                    .getOrDefault(categoryName, BigDecimal.ZERO);
            addCategoryRow(categoryName, currentTotal, previousTotal,
                    summary.getCategoryPercentageChanges().get(categoryName));
        }
    }

    /**
     * Adds one category's current total, previous total, and percentage change.
     */
    private void addCategoryRow(String categoryName, BigDecimal currentTotal,
                                BigDecimal previousTotal, BigDecimal percentageChange) {
        TextView categoryText = (TextView) LayoutInflater.from(this)
                .inflate(R.layout.item_insight_category, categoryList, false);
        categoryText.setText(getString(R.string.insights_category_row,
                categoryName, currentTotal, previousTotal, formatPercentageChange(percentageChange)));
        categoryList.addView(categoryText);
    }

    /**
     * Formats the percentage with a direction indicator or labels new spending
     * when the previous total was zero and no percentage can be calculated.
     */
    private String formatPercentageChange(BigDecimal percentageChange) {
        String changeText;
        if (percentageChange == null) {
            changeText = getString(R.string.insights_new_spending);
        } else if (percentageChange.signum() > 0) {
            changeText = getString(R.string.insights_percentage_increase, percentageChange);
        } else if (percentageChange.signum() < 0) {
            changeText = getString(R.string.insights_percentage_decrease, percentageChange);
        } else {
            changeText = getString(R.string.insights_percentage_unchanged, percentageChange);
        }
        return changeText;
    }
}
