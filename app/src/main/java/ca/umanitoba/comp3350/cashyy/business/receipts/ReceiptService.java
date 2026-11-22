package ca.umanitoba.comp3350.cashyy.business.receipts;

import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Reads the amount and date from positioned OCR words without depending on
 * Android.
 */
public final class ReceiptService {

    private final TextExtractor extractor = new TextExtractor();

    /**
     * Assembles OCR words into reading order and extracts both values for
     * review.
     *
     * @param words recognized words and their positions on the receipt
     * @return the detected decimal total and purchase date
     * @throws EmptyReceiptException if there are no readable words
     * @throws NoTotalFoundException if a supported total cannot be read
     * @throws NoDateFoundException if no date is found in a supported format
     * @throws InvalidReceiptDateException if the detected date is invalid
     * @throws NullPointerException if an entry in {@code words} is null
     */
    public Result read(List<ReceiptWord> words) {
        String text = ReceiptTextAssembler.assemble(words);
        BigDecimal total = extractor.getTotalFromScannedText(text);
        LocalDate date = extractor.getDateFromScannedText(text);
        return new Result(total, date);
    }

    /**
     * Values detected on a receipt; the user reviews them before saving an
     * expense.
     */
    public static final class Result {

        private final BigDecimal total;
        private final LocalDate purchaseDate;

        /**
         * Captures parsed receipt values for user review without saving an
         * expense.
         */
        private Result(BigDecimal total, LocalDate purchaseDate) {
            this.total = total;
            this.purchaseDate = purchaseDate;
        }

        /**
         * Returns the total detected from the receipt.
         */
        public BigDecimal getTotal() {
            return total;
        }

        /**
         * Returns the purchase date detected from the receipt.
         */
        public LocalDate getPurchaseDate() {
            return purchaseDate;
        }
    }
}
