package ca.umanitoba.comp3350.cashyy.presentation;

import android.net.Uri;
import android.os.Bundle;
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
import ca.umanitoba.comp3350.cashyy.business.ExpenseDBService;
import ca.umanitoba.comp3350.cashyy.business.ManualExpenseService;
import ca.umanitoba.comp3350.cashyy.business.ScanReceiptLogic.TextExtractor;
import ca.umanitoba.comp3350.cashyy.business.exceptions.EmptyReceiptException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidAmountException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidCategoryException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidMerchantNameException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.InvalidReceiptDateException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoDateFoundException;
import ca.umanitoba.comp3350.cashyy.business.exceptions.NoTotalFoundException;
import ca.umanitoba.comp3350.cashyy.objects.Expense;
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

                Task<Text> result =
                        recognizer.process(image) // process image to perform OCR
                                // trigger if processing succeeds
                                .addOnSuccessListener(new OnSuccessListener<Text>() {
                                    @Override
                                    public void onSuccess(Text visionText) {
                                        // update view

                                        try {
                                            TextExtractor textProcessor = new TextExtractor(visionText);

                                            double total = textProcessor.getTotalFromScannedText();
                                            LocalDate stringDate = textProcessor.getDateFromScannedText();

                                            TextView myTextView = findViewById(R.id.tvExtractedText);
                                            myTextView.setText(total + "\n" + stringDate);

                                            // todo: add error handling for empty/invalid input for categoryspinner & merchant

                                            // initiate the popup
                                            View dialogView = getLayoutInflater().inflate(R.layout.popup_add_expense, null);

                                            TextView detectedPricePopup = dialogView.findViewById(R.id.detectedPrice);
                                            detectedPricePopup.setText("Price: $" + total);

                                            TextView detectedDatePopup = dialogView.findViewById(R.id.detectedDate);
                                            detectedDatePopup.setText("Date: " + stringDate);

                                            // Set up the category spinner for the popup
                                            Spinner categorySpinner = dialogView.findViewById(R.id.popupCategorySpinner);
                                            ArrayAdapter<ExpenseCategory> categoryAdapter = new ArrayAdapter<>(ScanReceiptActivity.this, android.R.layout.simple_spinner_item, ExpenseCategory.values());
                                            categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                                            categorySpinner.setAdapter(categoryAdapter);

                                            // Match these IDs to your XML layout
                                            EditText etMerchant = dialogView.findViewById(R.id.popupMerchantInput);
                                            EditText etNotes = dialogView.findViewById(R.id.popupNotesInput);
                                            Button btnCancel = dialogView.findViewById(R.id.btnCancel);
                                            Button btnSave = dialogView.findViewById(R.id.popupSaveExpenseInput); // matches XML ID

                                            // Build the dialog
                                            AlertDialog dialog = new AlertDialog.Builder(ScanReceiptActivity.this)
                                                    .setView(dialogView)
                                                    .create();

                                            // Cancel button dismisses the popup
                                            btnCancel.setOnClickListener(v -> dialog.dismiss());

                                            // Save button triggers your logic with the input text
                                            btnSave.setOnClickListener(v -> {
                                                // todo: move expense creation to logic

//                                                String merchant = etMerchant.getText().toString();
//                                                String notes = etNotes.getText().toString();
                                                ExpenseCategory selectedCategory = (ExpenseCategory) categorySpinner.getSelectedItem();

                                                // make a new expense object
                                                // Expense scannedExpense = new Expense(merchant, total, stringDate, selectedCategory, notes);
                                                ManualExpenseService mes = new ManualExpenseService();

                                                String[]  expenseInputs = new String[5];
                                                expenseInputs[0] = etMerchant.getText().toString();
                                                expenseInputs[1] = total + "";
                                                expenseInputs[2] = stringDate.toString();
                                                expenseInputs[3] = categorySpinner.getSelectedItem().toString();
                                                expenseInputs[4] = etNotes.getText().toString();

                                                mes.createExpense(expenseInputs);

                                                // ExpenseDBService edbs = new ExpenseDBService();
                                                // edbs.addExpense(scannedExpense);

                                                dialog.dismiss(); // Close the popup
                                            });

                                            // Show the popup on screen
                                            dialog.show();

                                        } catch(EmptyReceiptException | InvalidReceiptDateException | NoTotalFoundException | NoDateFoundException re) {
                                            new androidx.appcompat.app.AlertDialog.Builder(ScanReceiptActivity.this)
                                                    .setTitle("Error in Receipt")
                                                    .setMessage(re.getMessage())
                                                    .setPositiveButton("OK", (dialog, which) -> {
                                                        dialog.dismiss();
                                                    })
                                                    .show();
                                            // todo: make custom exception for nfe
                                        } catch(NumberFormatException nfe) {
                                            new androidx.appcompat.app.AlertDialog.Builder(ScanReceiptActivity.this)
                                                    .setTitle("Error in Receipt")
                                                    .setMessage("Total amount was not found")
                                                    .setPositiveButton("OK", (dialog, which) -> {
                                                        dialog.dismiss();
                                                    })
                                                    .show();
                                        } catch(InvalidMerchantNameException ) {
                                            // something like this....
                                            Messages.expenseAddFailure(this, "...."); // not pulled from branch yet...
                                        } catch(InvalidCategoryException) {

                                        }
                                    }
                                })
                                // trigger if processing fails (asynchronous errors)
                                .addOnFailureListener(
                                        new OnFailureListener() {
                                            @Override
                                            public void onFailure(@NonNull Exception e) {
                                                System.out.println("failed");
                                            }
                                        });
            } catch (IOException e) {
                // if file path cannot be read
                e.printStackTrace();
            }
        }
        else {
            System.out.println("failed");
        }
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

        ivPreview = findViewById(R.id.ivPreview);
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
