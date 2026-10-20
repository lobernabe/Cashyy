package ca.umanitoba.comp3350.cashyy.presentation;

import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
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

import ca.umanitoba.comp3350.cashyy.R;
import ca.umanitoba.comp3350.cashyy.business.ScanReceiptLogic.TextExtractor;

public class ScanReceiptActivity extends AppCompatActivity {

    TextExtractor textProcessor = new TextExtractor();
    private ImageView ivPreview; // ImageView widget displays the image on screen
    private final ActivityResultLauncher<PickVisualMediaRequest> pickMedia =
            // registerForActivityResult prepares the new activity for config changes
            // ActivityResultContracts.PickVisualMedia() calls the user's media gallery
            // uri is the location of the image
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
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
                                                TextView myTextView = findViewById(R.id.tvExtractedText);
                                                myTextView.setText(textProcessor.showScannedText(visionText));
                                                System.out.println(visionText.getText());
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
            });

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
