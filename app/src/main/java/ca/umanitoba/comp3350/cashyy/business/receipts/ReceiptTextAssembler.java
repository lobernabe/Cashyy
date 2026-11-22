package ca.umanitoba.comp3350.cashyy.business.receipts;

import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Arranges recognized words into receipt lines.
 */
public final class ReceiptTextAssembler {

    private static final int ROW_TOLERANCE_PIXELS = 10;

    /**
     * This class only provides static methods.
     */
    private ReceiptTextAssembler() {
    }

    /**
     * Groups words within ten vertical pixels of each row's first word, then
     * orders each row left to right.
     *
     * @param words recognized words and their positions; the original list is
     * left unchanged
     * @return rows in top-to-bottom order, separated by newlines
     * @throws EmptyReceiptException if the list is null or empty
     * @throws NullPointerException if a word is null
     */
    public static String assemble(List<ReceiptWord> words) {
        if (words == null || words.isEmpty()) {
            throw new EmptyReceiptException();
        }

        List<ReceiptWord> sortedWords = new ArrayList<>(words);
        sortedWords.sort(Comparator.comparingInt(ReceiptWord::getTop));
        List<List<ReceiptWord>> rows = new ArrayList<>();
        for (ReceiptWord word : sortedWords) {
            List<ReceiptWord> row;
            if (rows.isEmpty()
                    || (long) word.getTop() - rows.get(rows.size() - 1).get(0).getTop()
                    > ROW_TOLERANCE_PIXELS) {
                row = new ArrayList<>();
                rows.add(row);
            } else {
                row = rows.get(rows.size() - 1);
            }
            row.add(word);
        }
        StringBuilder text = new StringBuilder();
        for (List<ReceiptWord> row : rows) {
            row.sort(Comparator.comparingInt(ReceiptWord::getLeft));
            if (text.length() > 0) {
                text.append('\n');
            }
            StringBuilder rowText = new StringBuilder();
            for (ReceiptWord word : row) {
                if (rowText.length() > 0) {
                    rowText.append(' ');
                }
                rowText.append(word.getText());
            }
            text.append(rowText);
        }
        return text.toString();
    }
}
