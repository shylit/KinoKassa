package com.example.kinokassa;

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.*;
import com.example.kinokassa.models.Session;
import com.google.firebase.database.FirebaseDatabase;

public class Dialogs {
    public static void showAddSessionDialog(Context context, String movieId) {
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_add_session, null);

        EditText editDate = view.findViewById(R.id.editSessionDate);
        EditText editTime = view.findViewById(R.id.editSessionTime);
        EditText editHall = view.findViewById(R.id.editSessionHall);
        EditText editFormat = view.findViewById(R.id.editSessionFormat);
        EditText editPrice = view.findViewById(R.id.editSessionPrice);

        new AlertDialog.Builder(context)
                .setTitle("Добавить сеанс")
                .setView(view)
                .setPositiveButton("Добавить", (dialog, which) -> {
                    String date = editDate.getText().toString().trim();
                    String time = editTime.getText().toString().trim();
                    String hall = editHall.getText().toString().trim();
                    String format = editFormat.getText().toString().trim();
                    String priceStr = editPrice.getText().toString().trim();

                    if (date.isEmpty() || time.isEmpty() || hall.isEmpty() || format.isEmpty() || priceStr.isEmpty()) {
                        Toast.makeText(context, "Заполните все поля", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int price;
                    try {
                        price = Integer.parseInt(priceStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(context, "Неверная цена", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Session session = new Session(date, time, hall, price, format);
                    String key = date + "_" + time + "_" + hall;

                    FirebaseDatabase.getInstance().getReference("sessions")
                            .child(movieId)
                            .child(key)
                            .setValue(session);

                    Toast.makeText(context, "Сеанс добавлен", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }
}
