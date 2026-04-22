package com.example.kinokassa;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TicketActivity extends AppCompatActivity {

    TextView textFilm, textSession, textSeats;
    ImageView imageQr;
    Button buttonHome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.ticketToolbar);
        setSupportActionBar(toolbar);

        textFilm = findViewById(R.id.textFilm);
        textSession = findViewById(R.id.textSession);
        textSeats = findViewById(R.id.textSeats);
        imageQr = findViewById(R.id.imageQr);
        buttonHome = findViewById(R.id.buttonHome);

        // Получаем данные из intent
        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        String session = intent.getStringExtra("date") + " • " +
                intent.getStringExtra("time") + " • " +
                intent.getStringExtra("hall");
        ArrayList<String> seats = intent.getStringArrayListExtra("seats");

        textFilm.setText(title);
        textSession.setText(session);
        textSeats.setText("Места: " + String.join(", ", seats));

        // Содержимое для QR
        String qrContent = title + "\n" + session + "\nМеста: " + String.join(", ", seats);

        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");

            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix bitMatrix = writer.encode(qrContent, BarcodeFormat.QR_CODE, 500, 500, hints);
            Bitmap bitmap = new BarcodeEncoder().createBitmap(bitMatrix);
            imageQr.setImageBitmap(bitmap);
        } catch (Exception e) {
            Toast.makeText(this, "Ошибка создания QR", Toast.LENGTH_SHORT).show();
        }

        buttonHome.setOnClickListener(v -> {
            Intent homeIntent = new Intent(this, MainActivity.class);
            homeIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(homeIntent);
            finish();
        });

        Button buttonHistory = findViewById(R.id.buttonHistory);

        buttonHistory.setOnClickListener(v -> {
            Intent historyIntent = new Intent(this, ProfileActivity.class);
            historyIntent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(historyIntent);
            finish(); // закроем билет
        });
    }
}
