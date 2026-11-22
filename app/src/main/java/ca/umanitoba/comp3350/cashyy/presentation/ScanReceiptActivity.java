package ca.umanitoba.comp3350.cashyy.presentation;

import android.annotation.SuppressLint;
import android.content.ClipDescription;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.application.CashyyApplication;
import ca.umanitoba.comp3350.cashyy.business.ExpenseService;
import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;
import ca.umanitoba.comp3350.cashyy.business.receipts.ReceiptService;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
import ca.umanitoba.comp3350.cashyy.objects.exceptions.InvalidExpenseException;
import ca.umanitoba.comp3350.cashyy.persistence.exceptions.StorageException;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.CategoryHelper;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.CategorySpinner;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.Messages;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptOcrAdapter;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Reads a receipt photo and lets the user check its details before saving. */
public class ScanReceiptActivity extends BaseActivity {
    private ImageView receiptPreview;
    private Button uploadButton;
    private TextRecognizer textRecognizer;
    private ExpenseService expenseService;
    private ReceiptService receiptService;
    private boolean isProcessingImage;
    private Uri receiptUri;
    private final ActivityResultLauncher<PickVisualMediaRequest> receiptPicker =
            registerForActivityResult(
                    new ActivityResultContracts.PickVisualMedia(), this::handleMediaResult);

    /** Sets up image selection, drag and drop, and the expense service. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(R.layout.activity_scan_receipt, R.id.main);
        expenseService = ((CashyyApplication) getApplication()).getExpenseService();
        receiptService = ((CashyyApplication) getApplication()).getReceiptService();
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        receiptPreview = findViewById(R.id.ivPreview);
        uploadButton = findViewById(R.id.btnSelectImage);
        findViewById(R.id.detailsBackButton2).setOnClickListener(view -> finish());
        uploadButton.setOnClickListener(
                view ->
                        receiptPicker.launch(
                                new PickVisualMediaRequest.Builder()
                                        .setMediaType(
                                                ActivityResultContracts.PickVisualMedia.ImageOnly
                                                        .INSTANCE)
                                        .build()));
        receiptPreview.setOnDragListener((view, event) -> handleDrag(event));
    }

    /** Closes the text recognizer when the screen is destroyed. */
    @Override
    protected void onDestroy() {
        textRecognizer.close();
        super.onDestroy();
    }

    /**
     * Reads the selected image. Cancelling image selection leaves the screen unchanged.
     *
     * @param uri readable image URI, or null if the user cancelled
     */
    private void handleMediaResult(Uri uri) {
        if (uri != null && !isProcessingImage) {
            try {
                // App-owned fixture URIs need no grant. Picker URIs retain access after restart.
                if (!(getPackageName() + ".test.receipts").equals(uri.getAuthority())) {
                    getContentResolver()
                            .takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                }
                receiptUri = uri;
                InputImage image = InputImage.fromFilePath(this, uri);
                receiptPreview.setImageURI(uri);
                isProcessingImage = true;
                uploadButton.setEnabled(false);
                textRecognizer
                        .process(image)
                        .addOnSuccessListener(this, this::showRecognizedExpense)
                        .addOnFailureListener(
                                this,
                                exception ->
                                        createErrorAlert(getString(R.string.receipt_unreadable)))
                        .addOnCompleteListener(
                                task -> {
                                    isProcessingImage = false;
                                    uploadButton.setEnabled(true);
                                });
            } catch (IOException | SecurityException exception) {
                createErrorAlert(getString(R.string.receipt_file_unreadable));
            }
        }
    }

    /** Shows the detected expense, or an error if the receipt cannot be read. */
    private void showRecognizedExpense(Text recognizedText) {
        try {
            ReceiptService.Result receiptDetails =
                    receiptService.read(ReceiptOcrAdapter.toWords(recognizedText));
            showExpenseReview(receiptDetails.getTotal(), receiptDetails.getPurchaseDate());
        } catch (StorageException exception) {
            Messages.storageOperationFailure(this, exception);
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

    /** Opens a form to review and complete the receipt details. */
    @SuppressLint({"SetTextI18n", "InflateParams"})
    private void showExpenseReview(BigDecimal total, LocalDate date) {
        View dialogView = getLayoutInflater().inflate(R.layout.popup_add_expense, null);
        EditText amountInput = dialogView.findViewById(R.id.detectedPrice);
        EditText dateInput = dialogView.findViewById(R.id.detectedDate);
        amountInput.setText(total.toPlainString());
        dateInput.setText(date.toString());
        Spinner categorySpinner = dialogView.findViewById(R.id.popupCategorySpinner);
        CategorySpinner.setUpCategorySpinner(
                categorySpinner,
                ((CashyyApplication) getApplication()).getCategoryService().getCategories());
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(view -> dialog.dismiss());
        dialogView
                .findViewById(R.id.popupSaveExpenseInput)
                .setOnClickListener(view -> saveReviewedExpense(dialogView, dialog));
        dialogView
                .findViewById(R.id.addCategoryScanButton)
                .setOnClickListener(
                        view ->
                                CategoryHelper.showCategoryDialog(
                                        this,
                                        getLayoutInflater().inflate(R.layout.category_form, null),
                                        categorySpinner,
                                        ((CashyyApplication) getApplication())
                                                .getCategoryService()));
        dialogView
                .findViewById(R.id.editCategoriesScanButton)
                .setOnClickListener(
                        view ->
                                CategoryHelper.buttonEditCategoriesInternal(
                                        this,
                                        view,
                                        getLayoutInflater().inflate(R.layout.category_form, null),
                                        ((CashyyApplication) getApplication()).getCategoryService(),
                                        categorySpinner));
        dialog.show();
    }

    /** Saves the reviewed expense, keeping the form open if validation fails. */
    private void saveReviewedExpense(View dialogView, AlertDialog dialog) {
        EditText merchantInput = dialogView.findViewById(R.id.popupMerchantInput);
        EditText amountInput = dialogView.findViewById(R.id.detectedPrice);
        EditText dateInput = dialogView.findViewById(R.id.detectedDate);
        Spinner categoryInput = dialogView.findViewById(R.id.popupCategorySpinner);
        EditText notesInput = dialogView.findViewById(R.id.popupNotesInput);
        try {
            Expense expense =
                    new Expense.ExpenseBuilder()
                            .merchant(merchantInput.getText().toString())
                            .amount(amountInput.getText().toString())
                            .purchaseDate(dateInput.getText().toString())
                            .category(CategorySpinner.selectedCategory(categoryInput))
                            .notes(notesInput.getText().toString())
                            .receiptReference(receiptUri == null ? null : receiptUri.toString())
                            .build();
            expenseService.addExpense(expense);
            dialog.dismiss();
            Messages.expenseAddedSuccess(this, getString(R.string.expense_saved_success));
        } catch (InvalidExpenseException exception) {
            Messages.expenseAddFailure(this, getString(Messages.validationMessage(exception)));
        } catch (StorageException exception) {
            Messages.storageOperationFailure(this, exception);
        }
    }

    /** Shows an error and keeps the selected image on screen. */
    private void createErrorAlert(String message) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.receipt_error)
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    /** Handles dropped images using the same steps as image selection. */
    private boolean handleDrag(DragEvent event) {
        boolean handled = false;
        int action = event.getAction();
        if (action == DragEvent.ACTION_DRAG_STARTED) {
            ClipDescription description = event.getClipDescription();
            handled =
                    !isProcessingImage
                            && description != null
                            && (description.hasMimeType(ClipDescription.MIMETYPE_TEXT_URILIST)
                                    || description.hasMimeType("image/*"));
        } else if (action == DragEvent.ACTION_DROP) {
            requestDragAndDropPermissions(event);
            if (event.getClipData() != null && event.getClipData().getItemCount() > 0) {
                Uri uri = event.getClipData().getItemAt(0).getUri();
                if (uri != null) {
                    handleMediaResult(uri);
                    handled = true;
                }
            }
        } else {
            handled =
                    action == DragEvent.ACTION_DRAG_ENTERED
                            || action == DragEvent.ACTION_DRAG_LOCATION
                            || action == DragEvent.ACTION_DRAG_EXITED
                            || action == DragEvent.ACTION_DRAG_ENDED;
        }
        return handled;
    }
}
