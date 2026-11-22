package ca.umanitoba.comp3350.cashyy.presentation.helpers;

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

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * Makes bundled demonstration images available in the device photo library.
 */
public final class ReceiptPhotoInstaller {

    /**
     * Makes the bundled sample photos available by their display names.
     *
     * @param context the app context used to read assets and access MediaStore
     * @throws IOException if an asset cannot be read or written to MediaStore
     */
    public static void install(Context context) throws IOException {
        getOrSaveAssetToPhotos(
                context, "homedepot_receipt_example.png", "homedepot_receipt_example.png");
        getOrSaveAssetToPhotos(context, "not_a_receipt_example.png", "not_a_receipt_.png");
    }

    /**
     * Utility class; sample images are installed through install.
     */
    private ReceiptPhotoInstaller() {
    }

    /**
     * Finds a MediaStore image by display name or publishes the matching asset.
     *
     * @return the URI of the existing or newly published image
     */
    private static Uri getOrSaveAssetToPhotos(
            Context context, String assetFileName, String displayName) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI;

        String[] projection = {MediaStore.Images.Media._ID};
        String selection = MediaStore.Images.Media.DISPLAY_NAME + " = ?";
        String[] selectionArgs = {displayName};

        Uri result = null;
        try (Cursor cursor = resolver.query(collection, projection, selection, selectionArgs, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID));
                result = ContentUris.withAppendedId(collection, id);
            }
        }

        // not found in MediaStore yet — save it once
        if (result == null) {
            result = saveAssetToPhotos(context, context, assetFileName, displayName);
        }
        return result;
    }

    /**
     * Copies a bundled PNG into MediaStore and returns its new URI.
     */
    private static Uri saveAssetToPhotos(
            Context assetContext, Context targetContext, String assetFileName, String displayName)
            throws IOException {
        ContentResolver resolver = targetContext.getContentResolver();

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, displayName);
        values.put(
                MediaStore.Images.Media.MIME_TYPE, "image/png"); // Use "image/jpeg" for .jpg files

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    Environment.DIRECTORY_PICTURES + "/CashyyReceipts");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
        }

        Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (imageUri == null) {
            throw new IOException("Failed to create MediaStore record for " + displayName);
        }

        AssetManager assetManager = assetContext.getAssets();
        try (InputStream in = assetManager.open(assetFileName); OutputStream out = resolver.openOutputStream(imageUri)) {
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
}
