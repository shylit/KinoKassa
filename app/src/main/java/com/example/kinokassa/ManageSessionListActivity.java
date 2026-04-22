package com.example.kinokassa;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import com.example.kinokassa.adapters.AdminSessionAdapter;
import com.example.kinokassa.models.Session;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ManageSessionListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    Button buttonAddSession;
    List<Session> sessionList = new ArrayList<>();
    AdminSessionAdapter adapter;

    String movieId;
    String movieTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_session_list);

        Toolbar toolbar = findViewById(R.id.manageSessionListToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }



        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("movieTitle");

        TextView textTitle = findViewById(R.id.textManageTitle);
        textTitle.setText("Сеансы фильма: " + movieTitle);

        recyclerView = findViewById(R.id.recyclerManageSessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminSessionAdapter(this, sessionList, movieId);
        recyclerView.setAdapter(adapter);

        buttonAddSession = findViewById(R.id.buttonAddSession);
        buttonAddSession.setOnClickListener(v -> Dialogs.showAddSessionDialog(this, movieId));

        loadSessions();
    }

    private void loadSessions() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("sessions").child(movieId);
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                sessionList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    Session s = snap.getValue(Session.class);
                    sessionList.add(s);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(ManageSessionListActivity.this, "Ошибка загрузки", Toast.LENGTH_SHORT).show();
            }
        });
    }
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }


}
