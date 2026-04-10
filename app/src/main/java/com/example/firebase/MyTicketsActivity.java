package com.example.firebase;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase.adapter.TicketAdapter;
import com.example.firebase.model.Ticket;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MyTicketsActivity extends AppCompatActivity {

    private RecyclerView rvTickets;
    private ProgressBar progressBar;
    private View vEmpty;
    private FirebaseFirestore db;
    private final List<Ticket> ticketList = new ArrayList<>();
    private TicketAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_tickets);

        db = FirebaseFirestore.getInstance();
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        rvTickets = findViewById(R.id.rvTickets);
        progressBar = findViewById(R.id.progressBar);
        vEmpty = findViewById(R.id.tvEmpty);

        adapter = new TicketAdapter(ticketList);
        rvTickets.setLayoutManager(new LinearLayoutManager(this));
        rvTickets.setAdapter(adapter);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        progressBar.setVisibility(View.VISIBLE);
        db.collection("tickets")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener(snapshots -> {
                progressBar.setVisibility(View.GONE);
                ticketList.clear();
                for (QueryDocumentSnapshot doc : snapshots) {
                    Ticket t = doc.toObject(Ticket.class);
                    t.setId(doc.getId());
                    ticketList.add(t);
                }
                adapter.notifyDataSetChanged();
                vEmpty.setVisibility(ticketList.isEmpty() ? View.VISIBLE : View.GONE);
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
