package ca.umanitoba.comp3350.cashyy.business.receipts;

import java.time.LocalDate;
import java.util.List;

/** Reads the amount and date from positioned OCR words without depending on Android. */
public final class ReceiptService {
    private final TextExtractor extractor = new TextExtractor();

    /** Assembles words in reading order and returns the values for the review form. */
    public Result read(List<ReceiptWord> words) {
        String text = ReceiptTextAssembler.assemble(words);
        double total = extractor.getTotalFromScannedText(text);
        LocalDate date = extractor.getDateFromScannedText(text);
        return new Result(total, date);
    }

    /** Values detected on a receipt; the user reviews them before saving an expense. */
    public static final class Result {
        private final double total;
        private final LocalDate purchaseDate;

        /**
         * Captures parsed receipt values for user review without saving an expense.
         */
        private Result(double total, LocalDate purchaseDate) {
            this.total = total;
            this.purchaseDate = purchaseDate;
        }

        /**
         * Returns the total detected from the receipt.
         */
        public double getTotal() {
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
