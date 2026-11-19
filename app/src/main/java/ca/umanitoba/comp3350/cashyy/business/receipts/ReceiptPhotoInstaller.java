package ca.umanitoba.comp3350.cashyy.business.receipts;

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

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;

public class ReceiptPhotoInstaller {

    private Uri isAReceiptUri;
    private Uri isNotAReceiptUri;

    public ReceiptPhotoInstaller(CashyyApplication app) throws IOException {
        isAReceiptUri = getOrSaveAssetToPhotos(
                app,
                "homedepot_receipt_example.png",
                "homedepot_receipt_example.png"
        );
        isNotAReceiptUri = getOrSaveAssetToPhotos(
                app,
                "not_a_receipt_example.png",
                "not_a_receipt_.png"
        );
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

    public Uri getIsAReceiptUri() { return isAReceiptUri; }

    public Uri getIsNotAReceiptUri() { return isNotAReceiptUri; }
}
