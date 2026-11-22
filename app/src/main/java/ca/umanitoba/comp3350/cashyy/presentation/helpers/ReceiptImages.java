package ca.umanitoba.comp3350.cashyy.presentation.helpers;

import android.content.Context;
import android.net.Uri;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * Copies selected receipts into app-private storage and removes only app-owned
 * copies.
 */
public final class ReceiptImages {

    /**
     * Keeps receipt file operations on the static API.
     */
    private ReceiptImages() {
    }

    /**
     * Copies the source into app-private storage while its read access is
     * available.
     *
     * @param context the context that owns the receipt directory
     * @param source the URI of the selected or dropped image
     * @return the file URI of the new copy
     * @throws IOException if the source cannot be opened or the copy cannot be
     * written
     * @throws SecurityException if the source or destination cannot be accessed
     */
    public static Uri copy(Context context, Uri source) throws IOException {
        File directory = receiptDirectory(context);
        Files.createDirectories(directory.toPath());
        File savedImage = File.createTempFile("receipt-", ".image", directory);
        Uri savedUri = Uri.fromFile(savedImage);
        try (InputStream input = context.getContentResolver().openInputStream(source)) {
            if (input == null) {
                throw new IOException("The receipt source could not be opened.");
            }
            Files.copy(input, savedImage.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | SecurityException exception) {
            deleteCopy(context, savedUri.toString());
            throw exception;
        }
        return savedUri;
    }

    /**
     * Attempts to remove an app-owned receipt file and logs deletion failures.
     *
     * @param context the context that owns the receipt directory
     * @param reference the saved receipt URI, or {@code null} when no copy
     * exists
     */
    public static void deleteCopy(Context context, String reference) {
        if (reference != null) {
            Uri uri = Uri.parse(reference);
            String path = uri.getPath();
            if ("file".equals(uri.getScheme()) && path != null) {
                File file = new File(path);
                if (receiptDirectory(context).equals(file.getParentFile())) {
                    try {
                        Files.deleteIfExists(file.toPath());
                    } catch (IOException | SecurityException exception) {
                        Log.w("Cashyy", "Could not remove the saved receipt copy.", exception);
                    }
                }
            }
        }
    }

    /**
     * Resolves the private directory shared by receipt copy and cleanup
     * operations.
     */
    private static File receiptDirectory(Context context) {
        return new File(context.getFilesDir(), "receipts");
    }
}
