package com.example.kinokassa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;

public class PaymentActivity extends AppCompatActivity {

    TextView textMovieInfo, textSelectedSeats, textTotal;
    EditText editCardNumber, editCardName, editCardCVC;
    Button buttonPay;

    String movieId, sessionKey;
    ArrayList<String> selectedSeats;
    int pricePerSeat;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.paymentToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        textMovieInfo = findViewById(R.id.textMovieInfo);
        textSelectedSeats = findViewById(R.id.textSelectedSeats);
        textTotal = findViewById(R.id.textTotal);
        editCardNumber = findViewById(R.id.editCardNumber);
        editCardName = findViewById(R.id.editCardName);
        editCardCVC = findViewById(R.id.editCardCVC);
        buttonPay = findViewById(R.id.buttonPay);

        // Получение данных
        Intent intent = getIntent();
        movieId = intent.getStringExtra("movieId");
        sessionKey = intent.getStringExtra("sessionKey");
        selectedSeats = intent.getStringArrayListExtra("selectedSeats");
        String movieInfo = intent.getStringExtra("movieInfo");
        pricePerSeat = intent.getIntExtra("price", 0);

        // Отображение
        textMovieInfo.setText(movieInfo);
        textSelectedSeats.setText("Места: " + String.join(", ", selectedSeats));
        int total = pricePerSeat * selectedSeats.size();
        textTotal.setText("Итого: " + total + "₽");

        // Обработка оплаты
        buttonPay.setOnClickListener(v -> {
            if (editCardNumber.getText().toString().isEmpty()
                    || editCardName.getText().toString().isEmpty()
                    || editCardCVC.getText().toString().isEmpty()) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show();
                return;
            }

            // Сохраняем места в Firebase
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            FirebaseDatabase.getInstance().getReference("bookings")
                    .child(movieId)
                    .child(sessionKey)
                    .child(userId)
                    .setValue(selectedSeats)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Оплата прошла успешно!", Toast.LENGTH_SHORT).show();
                        Intent ticketIntent = new Intent(this, TicketActivity.class);
                        ticketIntent.putExtra("title", getIntent().getStringExtra("title"));
                        ticketIntent.putExtra("date", getIntent().getStringExtra("date"));
                        ticketIntent.putExtra("time", getIntent().getStringExtra("time"));
                        ticketIntent.putExtra("hall", getIntent().getStringExtra("hall"));
                        ticketIntent.putStringArrayListExtra("seats", selectedSeats);
                        startActivity(ticketIntent);
                        finish();

                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Ошибка при оплате: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
