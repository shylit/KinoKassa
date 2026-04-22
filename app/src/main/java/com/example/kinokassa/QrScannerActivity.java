package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.auth.FirebaseAuth;
import com.google.zxing.ResultPoint;
import com.journeyapps.barcodescanner.*;

public class QrScannerActivity extends AppCompatActivity {

    private DecoratedBarcodeView barcodeScannerView;
    private CaptureManager capture;
    private TextView textResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qr_scanner);

        Toolbar toolbar = findViewById(R.id.scannerToolbar);
        setSupportActionBar(toolbar);

        barcodeScannerView = findViewById(R.id.barcodeScannerView);
        textResult = findViewById(R.id.textResult);

        capture = new CaptureManager(this, barcodeScannerView);
        capture.initializeFromIntent(getIntent(), savedInstanceState);
        capture.decode();

        barcodeScannerView.decodeContinuous(new BarcodeCallback() {
            @Override
            public void barcodeResult(BarcodeResult result) {
                textResult.setText("QR: " + result.getText());
                // TODO: тут можно сразу проверить билет и отобразить статус
            }

            @Override
            public void possibleResultPoints(java.util.List<ResultPoint> resultPoints) {}
        });
        Button buttonLogout = findViewById(R.id.buttonLogoutStaff);

        buttonLogout.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(QrScannerActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        capture.onResume();
        barcodeScannerView.resume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        capture.onPause();
        barcodeScannerView.pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        capture.onDestroy();
    }
}
