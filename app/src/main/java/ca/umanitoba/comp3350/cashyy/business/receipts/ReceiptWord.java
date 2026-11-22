package ca.umanitoba.comp3350.cashyy.business.receipts;

import java.util.Objects;

/**
 * A word read from a receipt and its position in the image.
 */
public final class ReceiptWord {

    private final String text;
    private final int left;
    private final int top;

    /**
     * Creates a word with its image position. Cropped images may have negative
     * coordinates.
     */
    public ReceiptWord(String text, int left, int top) {
        Objects.requireNonNull(text, "Receipt word text must not be null.");

        this.text = text;
        this.left = left;
        this.top = top;
    }

    /**
     * Returns the word.
     */
    public String getText() {
        return text;
    }

    /**
     * Returns the word's horizontal position in pixels.
     */
    public int getLeft() {
        return left;
    }

    /**
     * Returns the word's vertical position in pixels.
     */
    public int getTop() {
        return top;
    }
}
