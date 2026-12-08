package ca.umanitoba.comp3350.cashyy.presentation;

import android.annotation.SuppressLint;
import android.content.ClipDescription;
import android.net.Uri;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.transition.AutoTransition;
import androidx.transition.TransitionManager;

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
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptImages;
import ca.umanitoba.comp3350.cashyy.presentation.helpers.ReceiptOcrAdapter;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Reads a receipt photo and lets the user check its details before saving.
 */
public class ScanReceiptActivity extends BaseActivity {

    private ImageView receiptPreview;
    private Button uploadButton;
    private TextRecognizer textRecognizer;
    private ExpenseService expenseService;
    private ReceiptService receiptService;
    private boolean isProcessingImage;
    private final ActivityResultLauncher<PickVisualMediaRequest> receiptPicker
            = registerForActivityResult(
                    new ActivityResultContracts.PickVisualMedia(), this::handleMediaResult);

    /**
     * Wires image selection and drag-and-drop to the receipt recognition and
     * review flow.
     *
     * @param savedInstanceState previous activity state, or {@code null} on
     * first creation
     */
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

        Button tipsBtn = findViewById(R.id.tipsBtn);
        LinearLayout tipsSection = findViewById(R.id.tipsSection);

        tipsBtn.setOnClickListener(v -> {
                openTips(tipsSection);
            });

        uploadButton.setOnClickListener(
                view
                -> receiptPicker.launch(
                        new PickVisualMediaRequest.Builder()
                                .setMediaType(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build()));
        receiptPreview.setOnDragListener((view, event) -> handleDrag(event));
    }

    /**
     * Closes the text recognizer when the screen is destroyed.
     */
    @Override
    protected void onDestroy() {
        textRecognizer.close();
        super.onDestroy();
    }

    private void openTips(LinearLayout tipsSection) {

        ViewGroup rootLayout = findViewById(R.id.main);
        if (rootLayout != null) {
            AutoTransition transition = new AutoTransition();
            transition.setDuration(100);
            TransitionManager.beginDelayedTransition(rootLayout, transition);
        }

        if (tipsSection.getVisibility() == View.GONE) {
            tipsSection.setVisibility(View.VISIBLE);
        } else {
            tipsSection.setVisibility(View.GONE);
        }
    }


    /**
     * Reads the selected image. Cancelling image selection leaves the screen
     * unchanged.
     *
     * @param uri readable image URI, or null if the user cancelled
     */
    private void handleMediaResult(Uri uri) {
        if (uri != null && !isProcessingImage) {
            try {
                InputImage image = InputImage.fromFilePath(this, uri);
                receiptPreview.setImageURI(uri);
                isProcessingImage = true;
                uploadButton.setEnabled(false);
                textRecognizer
                        .process(image)
                        .addOnSuccessListener(this, text -> showRecognizedExpense(text, uri))
                        .addOnFailureListener(
                                this,
                                exception
                                -> createErrorAlert(getString(R.string.receipt_unreadable)))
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

    /**
     * Shows the detected expense, or an error if the receipt cannot be read.
     */
    private void showRecognizedExpense(Text recognizedText, Uri source) {
        try {
            ReceiptService.Result receiptDetails
                    = receiptService.read(ReceiptOcrAdapter.toWords(recognizedText));
            showExpenseReview(receiptDetails.getTotal(), receiptDetails.getPurchaseDate(), source);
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

    /**
     * Opens a form to review and complete the receipt details.
     */
    @SuppressLint({"SetTextI18n", "InflateParams"})
    private void showExpenseReview(BigDecimal total, LocalDate date, Uri source) {
        View dialogView = getLayoutInflater().inflate(R.layout.popup_add_expense, null);
        EditText amountInput = dialogView.findViewById(R.id.detectedPrice);
        EditText dateInput = dialogView.findViewById(R.id.detectedDate);
        amountInput.setText(total.toPlainString());
        dateInput.setText(date.toString());
        Spinner categorySpinner = dialogView.findViewById(R.id.popupCategorySpinner);
        new CategoryHelper(this, categorySpinner,
                ((CashyyApplication) getApplication()).getCategoryService(), null)
                .bind(dialogView.findViewById(R.id.addCategoryScanButton),
                        dialogView.findViewById(R.id.editCategoriesScanButton));
        AlertDialog dialog = new AlertDialog.Builder(this).setView(dialogView).create();
        dialogView.findViewById(R.id.btnCancel).setOnClickListener(view -> dialog.dismiss());
        dialogView.findViewById(R.id.popupSaveExpenseInput)
                .setOnClickListener(view -> saveReviewedExpense(dialogView, dialog, source));
        dialog.show();
    }

    /**
     * Validates the form, copies the source image, and saves the expense with
     * its receipt reference. A failure leaves the review form open for retry.
     *
     * @param dialogView the view containing the reviewed fields
     * @param dialog the review dialog to dismiss after a successful save
     * @param source the selected or dropped image to copy
     */
    private void saveReviewedExpense(View dialogView, AlertDialog dialog, Uri source) {
        EditText merchantInput = dialogView.findViewById(R.id.popupMerchantInput);
        EditText amountInput = dialogView.findViewById(R.id.detectedPrice);
        EditText dateInput = dialogView.findViewById(R.id.detectedDate);
        Spinner categoryInput = dialogView.findViewById(R.id.popupCategorySpinner);
        EditText notesInput = dialogView.findViewById(R.id.popupNotesInput);
        Uri savedImage = null;
        try {
            Expense expense
                    = new Expense.ExpenseBuilder()
                            .merchant(merchantInput.getText().toString())
                            .amount(amountInput.getText().toString())
                            .purchaseDate(dateInput.getText().toString())
                            .category(CategorySpinner.selectedCategory(categoryInput))
                            .notes(notesInput.getText().toString())
                            .build();
            savedImage = ReceiptImages.copy(this, source);
            expenseService.addExpense(expense.toBuilder().receiptReference(savedImage.toString()).build());
            dialog.dismiss();
            Messages.expenseAddedSuccess(this, getString(R.string.expense_saved_success));
        } catch (InvalidExpenseException exception) {
            Messages.expenseAddFailure(this, getString(Messages.validationMessage(exception)));
        } catch (IOException | SecurityException exception) {
            createErrorAlert(getString(R.string.receipt_copy_failed));
        } catch (StorageException exception) {
            ReceiptImages.deleteCopy(this, savedImage == null ? null : savedImage.toString());
            Messages.storageOperationFailure(this, exception);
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
     * Accepts supported drag events and sends dropped images to receipt
     * recognition.
     *
     * @param event the drag event delivered to the receipt preview
     * @return whether the event was handled
     */
    private boolean handleDrag(DragEvent event) {
        boolean handled = false;
        int action = event.getAction();
        if (action == DragEvent.ACTION_DRAG_STARTED) {
            ClipDescription description = event.getClipDescription();
            handled
                    = !isProcessingImage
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
            handled
                    = action == DragEvent.ACTION_DRAG_ENTERED
                    || action == DragEvent.ACTION_DRAG_LOCATION
                    || action == DragEvent.ACTION_DRAG_EXITED
                    || action == DragEvent.ACTION_DRAG_ENDED;
        }
        return handled;
    }
}
