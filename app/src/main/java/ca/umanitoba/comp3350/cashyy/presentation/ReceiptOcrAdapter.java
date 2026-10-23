package ca.umanitoba.comp3350.cashyy.presentation;

import android.graphics.Rect;

import com.google.mlkit.vision.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptTextAssembler;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptWord;

/**
 * Turns ML Kit results into receipt words.
 */
final class ReceiptOcrAdapter {
    /**
     * This class only provides static methods.
     */
    private ReceiptOcrAdapter() {
    }

    /**
     * Arranges the recognized words into receipt text.
     * Skips words without positions because their reading order is unknown.
     *
     * @return the receipt text
     * @throws ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException if no words with image positions were found
     */
    static String toReceiptText(Text scannedText) {
        Objects.requireNonNull(scannedText);
        List<ReceiptWord> words = new ArrayList<>();
        for (Text.TextBlock block : scannedText.getTextBlocks()) {
            for (Text.Line line : block.getLines()) {
                for (Text.Element element : line.getElements()) {
                    Rect bounds = element.getBoundingBox();
                    if (bounds != null) {
                        words.add(new ReceiptWord(element.getText(), bounds.left, bounds.top));
                    }
                }
            }
        }
        return ReceiptTextAssembler.assemble(words);
    }
}
