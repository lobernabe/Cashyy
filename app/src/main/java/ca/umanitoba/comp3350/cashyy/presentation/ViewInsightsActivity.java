package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.LinkedHashSet;
import java.util.Set;

import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.InsightService;
import ca.umanitoba.comp3350.cashyy.objects.SpendingSummary;

/**
 * Displays spending totals and category insights.
 */
public class ViewInsightsActivity extends AppCompatActivity {
    private InsightService insightService;
    private TextView currentTotalText;
    private TextView previousTotalText;
    private TextView differenceText;
    private TextView emptyMessage;
    private LinearLayout categoryList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_insights);

        View main = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(main, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        CashyyApplication application = (CashyyApplication) getApplication();
        insightService = application.getInsightService();
        currentTotalText = findViewById(R.id.currentTotalText);
        previousTotalText = findViewById(R.id.previousTotalText);
        differenceText = findViewById(R.id.differenceText);
        emptyMessage = findViewById(R.id.emptyMessage);
        categoryList = findViewById(R.id.categoryList);

        findViewById(R.id.backToMainButton).setOnClickListener(
                view -> finish());
    }

    /**
     * Refreshes the summary whenever the page becomes visible.
     */
    @Override
    protected void onResume() {
        super.onResume();
        displayInsights();
    }

    /**
     * Displays the latest spending totals and category information.
     */
    private void displayInsights() {
        SpendingSummary summary = insightService.getSummary();
        currentTotalText.setText(getString(R.string.insights_current_total,
                summary.getCurrentTotal()));
        previousTotalText.setText(getString(R.string.insights_previous_total,
                summary.getPreviousTotal()));
        differenceText.setText(getString(R.string.insights_difference,
                summary.getDifference()));

        categoryList.removeAllViews();
        Set<String> categoryNames = new LinkedHashSet<>(
                summary.getCurrCategoryTotals().keySet());
        categoryNames.addAll(summary.getPrevCategoryTotals().keySet());
        emptyMessage.setVisibility(categoryNames.isEmpty() ? View.VISIBLE : View.GONE);

        for (String categoryName : categoryNames) {
            BigDecimal currentTotal = summary.getCurrCategoryTotals()
                    .getOrDefault(categoryName, BigDecimal.ZERO);
            BigDecimal previousTotal = summary.getPrevCategoryTotals()
                    .getOrDefault(categoryName, BigDecimal.ZERO);
            addCategoryRow(categoryList, categoryName, currentTotal, previousTotal,
                    summary.getDifferenceMap().get(categoryName));
        }
    }

    /**
     * Adds one category's current total, previous total, and percentage change.
     */
    private void addCategoryRow(LinearLayout categoryList, String categoryName,
                                BigDecimal currentTotal, BigDecimal previousTotal,
                                Double percentageChange) {
        TextView categoryText = new TextView(this);
        String changeText = formatPercentageChange(percentageChange);
        categoryText.setText(getString(R.string.insights_category_row,
                categoryName, currentTotal, previousTotal, changeText));
        categoryText.setTextSize(16);
        categoryText.setPadding(0, 8, 0, 8);
        categoryList.addView(categoryText);
    }

    /**
     * Formats a category's percentage change with a direction indicator.
     */
    private String formatPercentageChange(Double percentageChange) {
        if (percentageChange == null) {
            return getString(R.string.insights_new_spending);
        }
        if (percentageChange > 0) {
            return String.format(Locale.ROOT, "\u2191 +%.1f%%", percentageChange);
        }
        if (percentageChange < 0) {
            return String.format(Locale.ROOT, "\u2193 -%.1f%%",
                    Math.abs(percentageChange));
        }
        return String.format(Locale.ROOT, "0.0%%");
    }

    /**
     * Returns to the previous screen.
     *
     * @param view the back control
     */
    public void buttonBackToMain(View view) {
        finish();
    }
}
