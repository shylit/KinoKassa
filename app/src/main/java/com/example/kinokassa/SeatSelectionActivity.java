package com.example.kinokassa;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.*;

import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

public class SeatSelectionActivity extends AppCompatActivity {

    GridLayout gridLayout;
    TextView textInfo;
    Button buttonNext;

    TextView textSelectedSeats;

    Set<String> selectedSeats = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        Toolbar toolbar = findViewById(R.id.seatToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }


        gridLayout = findViewById(R.id.gridSeats);
        buttonNext = findViewById(R.id.buttonNext);

        // Получаем данные сеанса
        String title = getIntent().getStringExtra("title");
        String genre = getIntent().getStringExtra("genre");
        String poster = getIntent().getStringExtra("poster");
        String date = getIntent().getStringExtra("date");
        String time = getIntent().getStringExtra("time");
        String hall = getIntent().getStringExtra("hall");
        int price = getIntent().getIntExtra("price", 0);
        String format = getIntent().getStringExtra("format");

        String movieId = getIntent().getStringExtra("movieId");
        String sessionKey = date + "_" + time + "_" + hall; // например: 2025-05-24_18:00_Зал 1

        TextView textTitle = findViewById(R.id.textTitle);
        TextView textGenre = findViewById(R.id.textGenre);
        TextView textSession = findViewById(R.id.textSession);
        TextView textPrice = findViewById(R.id.textPrice);
        TextView textFormat = findViewById(R.id.textFormat);
        ImageView imagePoster = findViewById(R.id.imagePoster);

        textSelectedSeats = findViewById(R.id.textSelectedSeats);

        textTitle.setText(title);
        textGenre.setText("Жанр: " + genre);
        textSession.setText(date + " • " + time + " • " + hall);
        textPrice.setText("Цена: " + price + "₽");
        textFormat.setText("Формат: " + format);

        Glide.with(this)
                .load(poster)
                .placeholder(R.drawable.ic_launcher_background)
                .into(imagePoster);



        Set<String> takenSeats = new HashSet<>();

        if (movieId == null || sessionKey == null) {
            Toast.makeText(this, "Ошибка: не передан movieId или sessionKey", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        DatabaseReference dbRef = FirebaseDatabase.getInstance()
                .getReference("bookings")
                .child(movieId)
                .child(sessionKey);

        dbRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    for (DataSnapshot seatSnapshot : userSnapshot.getChildren()) {
                        takenSeats.add(seatSnapshot.getValue(String.class));
                    }
                }

                buildSeatGrid(takenSeats); // ✅ вызываем после загрузки
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(SeatSelectionActivity.this, "Ошибка загрузки мест", Toast.LENGTH_SHORT).show();
            }
        });





        buttonNext.setOnClickListener(v -> {
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, "Выберите хотя бы одно место", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Вы выбрали: " + selectedSeats, Toast.LENGTH_LONG).show();
                Intent intent = new Intent(this, PaymentActivity.class);
                intent.putExtra("movieId", movieId);
                intent.putExtra("sessionKey", sessionKey);
                intent.putExtra("title", title);
                intent.putExtra("date", date);
                intent.putExtra("time", time);
                intent.putExtra("hall", hall);
                intent.putExtra("price", price);
                intent.putExtra("movieInfo", title + " • " + date + " • " + time + " • " + hall);
                intent.putStringArrayListExtra("selectedSeats", new ArrayList<>(selectedSeats));
                startActivity(intent);

            }
        });
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void buildSeatGrid(Set<String> takenSeats) {
        gridLayout.removeAllViews();
        // Строим сетку мест (5 рядов по 6 мест)
        for (int row = 1; row <= 5; row++) {
            for (int col = 1; col <= 6; col++) {
                String seatId = row + "-" + col;

                Button seat = new Button(this);
//                seat.setText(seatId); // показываем номер места
                seat.setTextSize(12);
                seat.setTextColor(Color.WHITE);
                seat.setBackground(ContextCompat.getDrawable(this, R.drawable.circle_free));

                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                int seatSize = getResources().getDisplayMetrics().widthPixels / 8; // делим ширину экрана

                params.width = seatSize;
                params.height = seatSize;
                params.setMargins(8, 8, 8, 8);
                seat.setLayoutParams(params);

// Занятые места
                if (takenSeats.contains(seatId)) {
                    seat.setBackground(ContextCompat.getDrawable(this, R.drawable.circle_taken));
                    seat.setEnabled(false);
                } else {
                    String finalSeatId = seatId;

                    seat.setOnClickListener(v -> {
                        if (selectedSeats.contains(finalSeatId)) {
                            selectedSeats.remove(finalSeatId);
                            seat.setBackground(ContextCompat.getDrawable(this, R.drawable.circle_free));
                            seat.setText("");
                        } else {
                            selectedSeats.add(finalSeatId);
                            seat.setBackground(ContextCompat.getDrawable(this, R.drawable.circle_selected));

                            String[] parts = finalSeatId.split("-");
                            String placeNumber = parts[1];
                            seat.setText(placeNumber);
                        }

                        textSelectedSeats.setText("Вы выбрали: " + String.join(", ", selectedSeats));
                    });
                }

                gridLayout.addView(seat);

            }
        }

    }
}
