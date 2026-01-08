package com.ultra4kflags.serbiaflag;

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

    private EditText editTextCurrentTime;
    private AppCompatButton btnGetActivity, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textMoodClockResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextCurrentTime = findViewById(R.id.editTextCurrentTime);
        btnGetActivity = findViewById(R.id.btnGetMoodClockActivity);
        btnCopy = findViewById(R.id.btnCopyMoodClock);
        btnShare = findViewById(R.id.btnShareMoodClock);
        btnReset = findViewById(R.id.btnResetMoodClock);
        resultCard = findViewById(R.id.resultCardMoodClock);
        textMoodClockResult = findViewById(R.id.textMoodClockResult);

        resultCard.setVisibility(View.VISIBLE);
        textMoodClockResult.setText("Suggested activity will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnGetActivity.setOnClickListener(v -> suggestActivity());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void suggestActivity() {
        String timeStr = editTextCurrentTime.getText().toString().trim();

        if (timeStr.isEmpty()) {
            resultText = "Please enter current time in HH:mm format.";
            textMoodClockResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
            return;
        }

        try {
            String[] parts = timeStr.split(":");
            int hour = Integer.parseInt(parts[0]);
            int minute = Integer.parseInt(parts[1]);

            if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
                resultText = "Enter valid time in 24h format.";
            } else if (hour >= 22 || hour < 6) {
                resultText = "Suggested Activity: Rest";
            } else if (hour >= 6 && hour < 12) {
                resultText = "Suggested Activity: Productive Focus";
            } else if (hour >= 12 && hour < 17) {
                resultText = "Suggested Activity: Relax";
            } else if (hour >= 17 && hour < 22) {
                resultText = "Suggested Activity: Leisure / Socialize";
            } else {
                resultText = "Suggested Activity: [No match]";
            }

            textMoodClockResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Suggested Activity:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Suggested Activity:") ? View.VISIBLE : View.GONE);

        } catch (Exception e) {
            resultText = "Please enter time in HH:mm format (e.g., 09:30).";
            textMoodClockResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Suggested Activity:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MoodClock Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Suggested Activity:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextCurrentTime.setText("");
        resultText = "";
        textMoodClockResult.setText("Suggested activity will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}