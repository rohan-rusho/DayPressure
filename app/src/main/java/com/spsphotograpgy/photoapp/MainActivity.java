package com.spsphotograpgy.photoapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextAppointments, editTextFreeSlots;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textDayPressureResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextAppointments = findViewById(R.id.editTextAppointments);
        editTextFreeSlots = findViewById(R.id.editTextFreeSlots);
        btnCalculate = findViewById(R.id.btnCalculateDayPressure);
        btnCopy = findViewById(R.id.btnCopyDayPressure);
        btnShare = findViewById(R.id.btnShareDayPressure);
        btnReset = findViewById(R.id.btnResetDayPressure);
        resultCard = findViewById(R.id.resultCardDayPressure);
        textDayPressureResult = findViewById(R.id.textDayPressureResult);

        resultCard.setVisibility(View.VISIBLE);
        textDayPressureResult.setText("Day pressure score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateDayPressure());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    /**
     * Calculation logic:
     * - Day pressure score = (appointments * 10) - (free slots * 7)
     *   Minimum score is 0 (cannot go negative).
     */
    private void calculateDayPressure() {
        String appStr = editTextAppointments.getText().toString().trim();
        String slotStr = editTextFreeSlots.getText().toString().trim();

        if (appStr.isEmpty() || slotStr.isEmpty()) {
            Toast.makeText(this, "Enter both appointments and free slots.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int apps = Integer.parseInt(appStr);
            int slots = Integer.parseInt(slotStr);

            if (apps < 0 || slots < 0) {
                resultText = "Values must be zero or positive.";
            } else {
                int score = apps * 10 - slots * 7;
                if (score < 0) score = 0;
                resultText = "Day Pressure Score: " + score;
            }

            textDayPressureResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Day Pressure Score:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Day Pressure Score:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter valid numbers.";
            textDayPressureResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Day Pressure Score:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DayPressure Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Day Pressure Score:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextAppointments.setText("");
        editTextFreeSlots.setText("");
        resultText = "";
        textDayPressureResult.setText("Day pressure score will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}