package ca.umanitoba.comp3350.cashyy.presentation;

import android.annotation.SuppressLint;
import android.content.ClipDescription;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

import ca.umanitoba.comp3350.cashyy.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.CategoryService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;
import ca.umanitoba.comp3350.cashyy.business.receipts.TextExtractor;
import ca.umanitoba.comp3350.cashyy.objects.Category;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidDateException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidNoteException;

/**
 * Reads a receipt photo and lets the user check its details before saving.
 */
public class ScanReceiptActivity extends AppCompatActivity {
    private ImageView receiptPreview;
    private Button uploadButton;
    private TextRecognizer recognizer;
    private ManualExpenseService expenseService;
    private CategoryService categoryService;
    private ArrayList<Category> categories;
    private boolean processingImage;

    private Uri receiptUri;
    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),
                    this::handleMediaResult);

    /**
     * Sets up image selection, drag and drop, and the expense service.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scan_receipt);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        expenseService = ((CashyyApplication) getApplication()).getManualExpenseService();
        categoryService = ((CashyyApplication) getApplication()).getCategoryService();
        categories = (ArrayList<Category>) categoryService.getCategories();
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        receiptPreview = findViewById(R.id.ivPreview);
        uploadButton = findViewById(R.id.btnSelectImage);
        findViewById(R.id.detailsBackButton2).setOnClickListener(view -> finish());
        uploadButton.setOnClickListener(view -> pickMedia.launch(
                new PickVisualMediaRequest.Builder()
                        .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                        .build()));
        receiptPreview.setOnDragListener((view, event) -> handleDrag(event));
    }

    /**
     * Closes the text recognizer when the screen is destroyed.
     */
    @Override
    protected void onDestroy() {
        recognizer.close();
        super.onDestroy();
    }

    /**
     * Reads the selected image. Cancelling image selection leaves the screen unchanged.
     *
     * @param uri readable image URI, or null if the user cancelled
     */
    private void handleMediaResult(Uri uri) {
        if (uri != null && !processingImage) {
            // grant long term read access permission of the image uri
            int takeFlags = Intent.FLAG_GRANT_READ_URI_PERMISSION;

            try {
                getContentResolver().takePersistableUriPermission(uri, takeFlags);

                receiptUri = uri;
                InputImage image = InputImage.fromFilePath(this, uri);
                receiptPreview.setImageURI(uri);
                processingImage = true;
                uploadButton.setEnabled(false);
                recognizer.process(image)
                        .addOnSuccessListener(this, this::showRecognizedExpense)
                        .addOnFailureListener(this,
                                exception -> createErrorAlert(getString(R.string.receipt_unreadable)))
                        .addOnCompleteListener(task -> {
                            processingImage = false;
                            uploadButton.setEnabled(true);
                        });
            } catch (IOException | SecurityException exception) {
                createErrorAlert(getString(R.string.receipt_file_unreadable));
            }
        }
    }

    /**
     * Shows the detected expense, or an error if the receipt cannot be read.
     */
    private void showRecognizedExpense(Text recognizedText) {
        try {
            String receiptText = ReceiptOcrAdapter.toReceiptText(recognizedText);
            TextExtractor extractor = new TextExtractor();
            double total = extractor.getTotalFromScannedText(receiptText);
            LocalDate date = extractor.getDateFromScannedText(receiptText);
            showExpenseReview(total, date);
        } catch (EmptyReceiptException exception) {
                createErrorAlert(getString(R.string.receipt_empty));
        } catch (InvalidReceiptDateException exception) {
            createErrorAlert(getString(R.string.receipt_invalid_date));
        } catch (NoTotalFoundException exception) {
            createErrorAlert(getString(R.string.receipt_missing_total));
        } catch (NoDateFoundException exception) {
            createErrorAlert(getString(R.string.receipt_missing_date));
        }
    }

    /**
     * Opens a form to review and complete the receipt details.
     */
    @SuppressLint("SetTextI18n")
    // Keep a decimal point so the form can read the amount back without changing it.
    private void showExpenseReview(double total, LocalDate date) {
        View dialogView = getLayoutInflater().inflate(R.layout.popup_add_expense, null);
        EditText amountInput = dialogView.findViewById(R.id.detectedPrice);
        EditText dateInput = dialogView.findViewById(R.id.detectedDate);
        amountInput.setText(Double.toString(total));
        dateInput.setText(date.toString());
        Spinner categorySpinner = dialogView.findViewById(R.id.popupCategorySpinner);
        CategorySpinner.setUpCategorySpinner(this, categorySpinner, categories);
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(view -> dialog.dismiss());
        dialogView.findViewById(R.id.popupSaveExpenseInput).setOnClickListener(view ->
                saveReviewedExpense(dialogView, dialog));
        dialog.show();
    }

    /**
     * Saves the reviewed expense, keeping the form open if validation fails.
     */
    private void saveReviewedExpense(View dialogView, AlertDialog dialog) {
        EditText merchantInput = dialogView.findViewById(R.id.popupMerchantInput);
        EditText amountInput = dialogView.findViewById(R.id.detectedPrice);
        EditText dateInput = dialogView.findViewById(R.id.detectedDate);
        Spinner categoryInput = dialogView.findViewById(R.id.popupCategorySpinner);
        EditText notesInput = dialogView.findViewById(R.id.popupNotesInput);
        String[] inputs = {
                merchantInput.getText().toString(), amountInput.getText().toString(),
                dateInput.getText().toString(), categoryInput.getSelectedItem().toString(),
                notesInput.getText().toString()
        };
        try {
            expenseService.createExpense(inputs, receiptUri);
            dialog.dismiss();
            Messages.expenseAddedSuccess(this, getString(R.string.expense_saved_success));
        } catch (InvalidMerchantNameException exception) {
            Messages.expenseAddFailure(this, getString(R.string.invalid_merchant));
        } catch (InvalidAmountException exception) {
            Messages.expenseAddFailure(this, getString(R.string.invalid_amount));
        } catch (InvalidDateException exception) {
            Messages.expenseAddFailure(this, getString(R.string.invalid_date));
        } catch (InvalidCategoryException exception) {
            Messages.expenseAddFailure(this, getString(R.string.invalid_category));
        } catch (InvalidNoteException exception) {
            Messages.expenseAddFailure(this, getString(R.string.invalid_notes));
        }
    }

    /**
     * Shows an error and keeps the selected image on screen.
     */
    private void createErrorAlert(String message) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.receipt_error)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    /**
     * Calls the method that presents the custom category add dialog.
     *
     * @param view the add custom category button
     */
    public void buttonAddCategoryScanR(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        CustomCategoryHelper.showCustomCategoryDialog(this, dialogView, findViewById(R.id.categorySpinner), categoryService);
    }

    /**
     * Calls the method that shows rename or delete options, which allows further modification of custom categories.
     * @param view  the edit categories list button
     */
    public void buttonEditCategoriesScanR(View view) {
        View dialogView = getLayoutInflater().inflate(R.layout.add_custom_category, null);
        CustomCategoryHelper.buttonEditCategoriesInternal(this, view, dialogView, categoryService, findViewById(R.id.categorySpinner));
    }

    /**
     * Handles dropped images using the same steps as image selection.
     */
    private boolean handleDrag(DragEvent event) {
        boolean handled = false;
        switch (event.getAction()) {
            case DragEvent.ACTION_DRAG_STARTED:
                ClipDescription description = event.getClipDescription();
                handled = !processingImage && description != null
                        && (description.hasMimeType(ClipDescription.MIMETYPE_TEXT_URILIST)
                        || description.hasMimeType("image/*"));
                break;
            case DragEvent.ACTION_DRAG_ENTERED:
            case DragEvent.ACTION_DRAG_LOCATION:
            case DragEvent.ACTION_DRAG_EXITED:
            case DragEvent.ACTION_DRAG_ENDED:
                handled = true;
                break;
            case DragEvent.ACTION_DROP:
                requestDragAndDropPermissions(event);
                if (event.getClipData() != null && event.getClipData().getItemCount() > 0) {
                    Uri uri = event.getClipData().getItemAt(0).getUri();
                    if (uri != null) {
                        handleMediaResult(uri);
                        handled = true;
                    }
                }
                break;
            default:
                break;
        }
        return handled;
    }
}
