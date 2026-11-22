package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.graphics.Rect;

import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptWord;

import com.google.mlkit.vision.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Turns ML Kit results into receipt words.
 */
public final class ReceiptOcrAdapter {

    /**
     * This class only provides static methods.
     */
    private ReceiptOcrAdapter() {
    }

    /**
     * Converts recognized words into Android-independent values. Skips words
     * without positions because their reading order is unknown.
     *
     * @param scannedText the recognition result from ML Kit
     * @return positioned words in the order provided by the OCR SDK
     * @throws NullPointerException if {@code scannedText} is null
     */
    public static List<ReceiptWord> toWords(Text scannedText) {
        Objects.requireNonNull(scannedText, "Scanned receipt text must not be null.");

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
        return words;
    }
}
