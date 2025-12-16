package com.app.timetogo;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    private EditText editTextDistance, editTextSpeed;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTimeToGoResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextDistance = findViewById(R.id.editTextDistance);
        editTextSpeed = findViewById(R.id.editTextSpeed);
        btnCalculate = findViewById(R.id.btnCalculateTime);
        btnCopy = findViewById(R.id.btnCopyTime);
        btnShare = findViewById(R.id.btnShareTime);
        btnReset = findViewById(R.id.btnResetTime);
        resultCard = findViewById(R.id.resultCardTimeToGo);
        textTimeToGoResult = findViewById(R.id.textTimeToGoResult);

        resultCard.setVisibility(View.VISIBLE);
        textTimeToGoResult.setText("Travel time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateTime();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void calculateTime() {
        String distanceStr = editTextDistance.getText().toString().trim();
        String speedStr = editTextSpeed.getText().toString().trim();

        if (distanceStr.isEmpty() || speedStr.isEmpty()) {
            Toast.makeText(this, "Enter distance and speed.", Toast.LENGTH_SHORT).show();
            return;
        }

        double distance, speed;
        try {
            distance = Double.parseDouble(distanceStr.replaceAll("[^0-9.]", ""));
            speed = Double.parseDouble(speedStr.replaceAll("[^0-9.]", ""));
            if (speed == 0) throw new ArithmeticException();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers (speed can't be zero).", Toast.LENGTH_SHORT).show();
            return;
        }

        double time = distance / speed;
        int hours = (int) time;
        int minutes = (int) Math.round((time - hours) * 60);

        if (hours == 0 && minutes == 0) {
            resultText = "Travel time: less than one minute";
        } else if (hours == 0) {
            resultText = String.format("Travel time: %d min", minutes);
        } else if (minutes == 0) {
            resultText = String.format("Travel time: %dh", hours);
        } else {
            resultText = String.format("Travel time: %dh %dmin", hours, minutes);
        }

        textTimeToGoResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TimeToGo Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextDistance.setText("");
        editTextSpeed.setText("");
        resultText = "";
        textTimeToGoResult.setText("Travel time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}