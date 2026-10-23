package ca.umanitoba.comp3350.cashyy.presentation;

import android.content.ClipDescription;
import android.net.Uri;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.time.LocalDate;

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.ScanReceiptLogic.TextExtractor;
import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;
import ca.umanitoba.comp3350.cashyy.objects.ExpenseCategory;

public class ScanReceiptActivity extends AppCompatActivity {

    private ImageView ivPreview; // ImageView widget displays the image on screen
    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), this::handleMediaResult);

    private void handleMediaResult(Uri uri) {
        if (uri != null) {
            ivPreview.setImageURI(uri); // displays the image into the preview

            // recognizer is the OCR technology
            TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

            InputImage image;
            try {
                image = InputImage.fromFilePath(this, uri); // convert selected image URI into a processable InputImage for ML Kit

                Task<Text> result = recognizer.process(image) // process image to perform OCR
                    // trigger if processing succeeds
                    .addOnSuccessListener(new OnSuccessListener<Text>() {
                        @Override
                        public void onSuccess(Text visionText) {
                            // update view
                            try {
                                TextExtractor textProcessor = new TextExtractor();
                                textProcessor.extractText(visionText);
                                String processedText = textProcessor.getProcessedText();

                                double total = textProcessor.getTotalFromScannedText(processedText);
                                LocalDate stringDate = textProcessor.getDateFromScannedText(processedText);

                                // initiate the popup
                                expenseDetectedPopup(total, stringDate);

                            } catch(EmptyReceiptException | InvalidReceiptDateException | NoTotalFoundException | NoDateFoundException re) {
                                createErrorAlert(re.getMessage());
                            }
                        }
                    })
                    // trigger if processing fails (asynchronous errors)
                    .addOnFailureListener(
                            new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    createErrorAlert("Unsupported file type");
                                }
                            });
            } catch (IOException e) {
                createErrorAlert("File path could not be read");
            }
        }
        else {
            createErrorAlert("Image could not be found");
        }
    }

    // popup screen for when an expense is detected from the receipt
    public void expenseDetectedPopup(double total, LocalDate stringDate) throws EmptyReceiptException, InvalidReceiptDateException, NoTotalFoundException, NoDateFoundException{
        View dialogView = getLayoutInflater().inflate(R.layout.popup_add_expense, null);

        TextView detectedPricePopup = dialogView.findViewById(R.id.detectedPrice);
        detectedPricePopup.setText("Price: $" + total);

        TextView detectedDatePopup = dialogView.findViewById(R.id.detectedDate);
        detectedDatePopup.setText("Date: " + stringDate);

        // set up the category spinner for the popup
        Spinner categorySpinner = dialogView.findViewById(R.id.popupCategorySpinner);
        ArrayAdapter<ExpenseCategory> categoryAdapter = new ArrayAdapter<>(ScanReceiptActivity.this, android.R.layout.simple_spinner_item, ExpenseCategory.values());
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);

        // get user input
        EditText etMerchant = dialogView.findViewById(R.id.popupMerchantInput);
        EditText etNotes = dialogView.findViewById(R.id.popupNotesInput);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnSave = dialogView.findViewById(R.id.popupSaveExpenseInput); // matches XML ID

        // build the dialog
        AlertDialog dialog = new AlertDialog.Builder(ScanReceiptActivity.this)
                .setView(dialogView)
                .create();

        // cancel button dismisses the popup
        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            recreate();
        });

        // save button triggers logic with the input text
        btnSave.setOnClickListener(v -> {
            // make a new expense object
            try {
                ManualExpenseService mes = new ManualExpenseService();

                String[] expenseInputs = new String[5];
                expenseInputs[0] = etMerchant.getText().toString();
                expenseInputs[1] = total + "";
                expenseInputs[2] = stringDate.toString();
                expenseInputs[3] = categorySpinner.getSelectedItem().toString();
                expenseInputs[4] = etNotes.getText().toString();

                mes.createExpense(expenseInputs);

                // close the popup only on successful creation and show success message
                dialog.dismiss();
                Messages.expenseAddedSuccess(ScanReceiptActivity.this, "Success!");

            } catch (InvalidMerchantNameException imne) {
                Messages.expenseAddFailure(ScanReceiptActivity.this, "Please enter a merchant name.");
            } catch (InvalidCategoryException ice) {
                Messages.expenseAddFailure(ScanReceiptActivity.this, "Please select a category.");
            }
        });

        dialog.show();
    }

    // create a popup alert when an error is caught
    public void createErrorAlert(String errorMessage) {
        new androidx.appcompat.app.AlertDialog.Builder(ScanReceiptActivity.this)
                .setTitle("Error")
                .setMessage(errorMessage)
                .setPositiveButton("OK", (dialog, which) -> {
                    dialog.dismiss();
                    recreate();
                })
                .show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_scan_receipt);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // back button
        findViewById(R.id.detailsBackButton2).setOnClickListener(
                v -> finish()
        );

        ivPreview = findViewById(R.id.ivPreview);

        // Enable Drag and Drop on ivPreview
        ivPreview.setOnDragListener((v, event) -> {
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    // check if the dragged item is an image or URI
                    return event.getClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_URILIST) || event.getClipDescription().hasMimeType("image/*");

                case DragEvent.ACTION_DRAG_ENTERED:
                case DragEvent.ACTION_DRAG_EXITED:
                case DragEvent.ACTION_DRAG_ENDED:
                    return true; // keep listening

                case DragEvent.ACTION_DROP:
                    requestDragAndDropPermissions(event);

                    // extract the dropped item's Uri
                    if (event.getClipData() != null && event.getClipData().getItemCount() > 0) {
                        Uri droppedUri = event.getClipData().getItemAt(0).getUri();
                        if (droppedUri != null) {
                            // feed the URI straight into existing OCR and display logic
                            handleMediaResult(droppedUri);
                            return true;
                        }
                    }
                    return false;

                default:
                    return false;
            }
        });

        Button btnSelectImage = findViewById(R.id.btnSelectImage);

        // set up listener for "select image" button
        btnSelectImage.setOnClickListener(v -> {
            // launch system photo picker
            pickMedia.launch(new PickVisualMediaRequest.Builder()
                    .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                    .build());
        });
    }
}

// add update gitlab issues