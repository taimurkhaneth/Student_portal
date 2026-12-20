package com.szabist.studentcard;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

/**
 * Independent AI/OCR module using Google ML Kit on-device Text Recognition.
 */
public class OcrActivity extends AppCompatActivity {

    private ImageView imgPreview;
    private ProgressBar progressOcr;
    private TextView tvResult;
    private TextRecognizer recognizer;

    private final ActivityResultLauncher<String> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::processImageUri);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ocr);

        Toolbar toolbar = findViewById(R.id.toolbarOcr);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        imgPreview = findViewById(R.id.imgOcrPreview);
        progressOcr = findViewById(R.id.progressOcr);
        tvResult = findViewById(R.id.tvOcrResult);
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        Button btnPick = findViewById(R.id.btnOcrPickImage);
        Button btnSample = findViewById(R.id.btnOcrSampleCard);

        btnPick.setOnClickListener(v -> imagePickerLauncher.launch("image/*"));
        btnSample.setOnClickListener(v -> runOcrOnSampleBitmap());
    }

    private void processImageUri(Uri uri) {
        if (uri == null) return;
        imgPreview.setImageURI(uri);
        progressOcr.setVisibility(View.VISIBLE);
        tvResult.setText("Analyzing image with ML Kit...");

        try {
            InputImage image = InputImage.fromFilePath(this, uri);
            runRecognition(image);
        } catch (Exception e) {
            progressOcr.setVisibility(View.GONE);
            tvResult.setText("Failed to read image: " + e.getMessage());
        }
    }

    private void runOcrOnSampleBitmap() {
        Bitmap bmp = createSampleStudentCardBitmap();
        imgPreview.setImageBitmap(bmp);
        progressOcr.setVisibility(View.VISIBLE);
        tvResult.setText("Analyzing sample student card with ML Kit...");
        InputImage image = InputImage.fromBitmap(bmp, 0);
        runRecognition(image);
    }

    private void runRecognition(InputImage image) {
        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    progressOcr.setVisibility(View.GONE);
                    String extracted = visionText.getText().trim();
                    if (extracted.isEmpty()) {
                        tvResult.setText("No readable text detected in this image.");
                    } else {
                        tvResult.setText(extracted);
                    }
                })
                .addOnFailureListener(e -> {
                    progressOcr.setVisibility(View.GONE);
                    tvResult.setText("OCR Error: " + e.getMessage());
                });
    }

    private Bitmap createSampleStudentCardBitmap() {
        Bitmap bmp = Bitmap.createBitmap(800, 420, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        canvas.drawColor(Color.WHITE);

        Paint headerPaint = new Paint();
        headerPaint.setColor(Color.parseColor("#0D47A1"));
        canvas.drawRect(0, 0, 800, 95, headerPaint);

        Paint titlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        titlePaint.setColor(Color.WHITE);
        titlePaint.setTextSize(34f);
        titlePaint.setFakeBoldText(true);
        canvas.drawText("SZABIST ISLAMABAD", 32, 60, titlePaint);

        Paint bodyPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        bodyPaint.setColor(Color.parseColor("#0F172A"));
        bodyPaint.setTextSize(28f);
        canvas.drawText("Name: Taimur Sultan", 32, 160, bodyPaint);
        canvas.drawText("Program: BS Artificial Intelligence", 32, 215, bodyPaint);
        canvas.drawText("Reg No: SZABIST-2412-AI", 32, 270, bodyPaint);
        canvas.drawText("Valid Thru: 09/2028", 32, 325, bodyPaint);
        return bmp;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (recognizer != null) {
            recognizer.close();
        }
    }
}
