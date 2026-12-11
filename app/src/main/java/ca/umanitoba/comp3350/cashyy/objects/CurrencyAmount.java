package ca.umanitoba.comp3350.cashyy.objects;

import java.math.BigDecimal;
import java.util.Objects;

import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;

/**
 * Validates currency input and represents accepted values as exact cents.
 */
public final class CurrencyAmount {

    public static final BigDecimal MAX_AMOUNT = new BigDecimal("999999999.99");

    private CurrencyAmount() {
    }

    public static BigDecimal parse(String text) {
        if (text == null) {
            throw new InvalidAmountException();
        }

        try {
            return normalize(new BigDecimal(text.trim()));
        } catch (NumberFormatException exception) {
            throw new InvalidAmountException();
        }
    }

    public static BigDecimal normalize(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount must not be null.");
        if (amount.signum() < 0 || amount.compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidAmountException();
        }

        BigDecimal decimal = amount.stripTrailingZeros();
        if (decimal.scale() > 2) {
            throw new InvalidAmountException();
        }
        return decimal.setScale(2);
    }
}
