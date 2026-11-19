package ca.umanitoba.comp3350.cashyy;

import android.app.Application;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.Context;
import android.content.res.AssetManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.appcompat.app.AlertDialog;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.persistence.ExpensePersistenceSQLite;
import ca.umanitoba.comp3350.cashyy.persistence.databases.ExpenseSQL;
import ca.umanitoba.comp3350.cashyy.persistence.stubs.ExpensePersistenceStub;

/**
 * Sets up the expense store and services used by the app.
 */
public final class CashyyApplication extends Application {
    private ExpenseDBService expenseDBService;
    private ManualExpenseService manualExpenseService;

    private Uri isAReceiptUri;
    private Uri isNotAReceiptUri;

    /**
     * Loads the sample data when the app starts. Reopening a screen does not reset it.
     */
    @Override
    public void onCreate() {
        super.onCreate();
        expenseDBService = new ExpenseDBService(new ExpensePersistenceSQLite(this));
        manualExpenseService = new ManualExpenseService(expenseDBService);

        // pre-install a valid and non-valid receipt image into the phone's photo picker for testing
        try {
            isAReceiptUri = isAReceiptUri = getOrSaveAssetToPhotos(
                    this,
                    "homedepot_receipt_example.png",
                    "homedepot_receipt_" + System.currentTimeMillis() + ".png"
            );
            isNotAReceiptUri = isNotAReceiptUri = getOrSaveAssetToPhotos(
                    this,
                    "not_a_receipt_example.png",
                    "not_a_receipt_" + System.currentTimeMillis() + ".png"
            );
        }
        catch (IOException ioe) {
            new AlertDialog.Builder(this)
                    .setMessage(R.string.test_receipts_not_found)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }

    }

    /**
     * Returns the existing MediaStore URI if the image is already saved, or saves it from assets once
     */
    private static Uri getOrSaveAssetToPhotos(Context context, String assetFileName,
                                              String displayName) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        String[] projection = { MediaStore.Images.Media._ID };
        String selection = MediaStore.Images.Media.DISPLAY_NAME + " = ?";
        String[] selectionArgs = { displayName };

        try (Cursor cursor = resolver.query(
                collection, projection, selection, selectionArgs, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID));
                return ContentUris.withAppendedId(collection, id);
            }
        }

        // not found in MediaStore yet — save it once
        return saveAssetToPhotos(context, context, assetFileName, displayName);
    }

    /**
     * Store image saved from "assets" folder into the phones media picker for testing
     */
    public static Uri saveAssetToPhotos(Context assetContext, Context targetContext,
                                        String assetFileName, String displayName) throws IOException {
        ContentResolver resolver = targetContext.getContentResolver();

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, displayName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png"); // Use "image/jpeg" for .jpg files

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/CashyyReceipts");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
        }

        Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (imageUri == null) {
            throw new IOException("Failed to create MediaStore record for " + displayName);
        }

        AssetManager assetManager = assetContext.getAssets();
        try (InputStream in = assetManager.open(assetFileName);
             OutputStream out = resolver.openOutputStream(imageUri)) {
            if (out == null) {
                throw new IOException("Failed to open output stream for " + imageUri);
            }
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear();
            values.put(MediaStore.Images.Media.IS_PENDING, 0);
            resolver.update(imageUri, values, null, null);
        }

        return imageUri;
    }

    /**
     * Returns the app's expense database service.
     */
    public ExpenseDBService getExpenseDBService() {
        return expenseDBService;
    }

    /**
     * Returns the app's expense entry service.
     */
    public ManualExpenseService getManualExpenseService() {
        return manualExpenseService;
    }

    public Uri getIsAReceiptUri() { return isAReceiptUri; }

    public Uri getIsNotAReceiptUri() { return isNotAReceiptUri; }
}
