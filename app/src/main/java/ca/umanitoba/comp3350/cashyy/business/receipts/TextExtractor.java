package ca.umanitoba.comp3350.cashyy.business.receipts;

import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the purchase date and total from receipt text.
 */
public class TextExtractor {

    private static final int LAST_MONTH = 12;
    private static final int RECEIPT_CENTURY = 2000;
    private static final Pattern TOTAL_LABEL = Pattern.compile("\\btotal\\b\\s*:?", Pattern.CASE_INSENSITIVE);
    private static final Pattern AMOUNT = Pattern.compile("(?:\\d{1,3}(?:,\\d{3})+|\\d+)(?:\\.\\d{1,2})?");
    private static final Pattern DATE = Pattern.compile(
            "(?<![\\w/])(?:\\d{2}|-\\d{1,2})/(?:\\d{2}|-\\d{1,2})/(?:\\d{2}|-\\d{1,2})(?![\\w/])");

    /**
     * Reads the amount after the last TOTAL label. Labels may use any case and
     * an optional colon.
     *
     * @param scannedText receipt text; dollar signs, CAD, and comma thousands
     * separators are supported
     * @return the nonnegative receipt total with two decimal places
     * @throws EmptyReceiptException if input is null or blank
     * @throws NoTotalFoundException if the final total label or amount is
     * missing, or if the amount is malformed, negative, or greater than
     * {@link Expense#MAX_AMOUNT}
     */
    public BigDecimal getTotalFromScannedText(String scannedText) {
        requireText(scannedText);

        Matcher labels = TOTAL_LABEL.matcher(scannedText);
        int amountStart = -1;
        while (labels.find()) {
            amountStart = labels.end();
        }
        if (amountStart < 0) {
            throw new NoTotalFoundException();
        }
        String remainder
                = scannedText
                        .substring(amountStart)
                        .trim()
                        .replaceFirst("(?i)^CAD\\s*", "")
                        .replaceFirst("^\\$\\s*", "");
        String amountText = remainder.split("\\s+")[0];
        if (!AMOUNT.matcher(amountText).matches()) {
            throw new NoTotalFoundException();
        }
        BigDecimal total = new BigDecimal(amountText.replace(",", ""));
        if (total.compareTo(Expense.MAX_AMOUNT) > 0) {
            throw new NoTotalFoundException();
        }
        return total.setScale(2);
    }

    /**
     * Reads the first date token in a supported format from the receipt text.
     *
     * @param scannedText receipt text with a date in DD/MM/YY or MM/DD/YY
     * format
     * @return a valid date in 2000–2099; ambiguous dates are interpreted day
     * first
     * @throws EmptyReceiptException if input is null or blank
     * @throws NoDateFoundException if no date in a supported format was found
     * @throws InvalidReceiptDateException if the detected date is impossible or
     * negative
     */
    public LocalDate getDateFromScannedText(String scannedText) {
        requireText(scannedText);

        Matcher dates = DATE.matcher(scannedText);
        if (!dates.find()) {
            throw new NoDateFoundException();
        }
        return parseDate(dates.group());
    }

    /**
     * Reads the date and rejects invalid days or months.
     */
    private LocalDate parseDate(String token) {
        if (!token.matches("\\d{2}/\\d{2}/\\d{2}")) {
            throw new InvalidReceiptDateException();
        }

        String[] fields = token.split("/");
        int first = Integer.parseInt(fields[0]);
        int second = Integer.parseInt(fields[1]);
        int year = RECEIPT_CENTURY + Integer.parseInt(fields[2]);
        int day = first;
        int month = second;
        // Use day first when both numbers could be months.
        if (second > LAST_MONTH) {
            day = second;
            month = first;
        }
        LocalDate date;
        try {
            date = LocalDate.of(year, month, day);
        } catch (DateTimeException exception) {
            throw new InvalidReceiptDateException();
        }
        return date;
    }

    /**
     * Checks that the receipt contains text before reading it.
     */
    private void requireText(String text) {
        if (text == null || text.isBlank()) {
            throw new EmptyReceiptException();
        }
    }
}
