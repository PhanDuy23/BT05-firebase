package com.example.firebase;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase.adapter.ShowtimeAdapter;
import com.example.firebase.model.Showtime;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MovieDetailActivity extends AppCompatActivity {

    private RecyclerView rvShowtimes;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private List<Showtime> showtimeList = new ArrayList<>();
    private ShowtimeAdapter adapter;
    private String movieId, movieTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_detail);

        movieId = getIntent().getStringExtra("movieId");
        movieTitle = getIntent().getStringExtra("movieTitle");

        db = FirebaseFirestore.getInstance();

        TextView tvMovieTitle = findViewById(R.id.tvMovieTitle);
        tvMovieTitle.setText(movieTitle);

        rvShowtimes = findViewById(R.id.rvShowtimes);
        progressBar = findViewById(R.id.progressBar);

        adapter = new ShowtimeAdapter(showtimeList, showtime -> {
            Intent intent = new Intent(this, BookingActivity.class);
            intent.putExtra("showtimeId", showtime.getId());
            intent.putExtra("movieTitle", movieTitle);
            intent.putExtra("theaterName", showtime.getTheaterName());
            intent.putExtra("date", showtime.getDate());
            intent.putExtra("time", showtime.getTime());
            intent.putExtra("price", showtime.getPrice());
            intent.putExtra("movieId", movieId);
            startActivity(intent);
        });
        rvShowtimes.setLayoutManager(new LinearLayoutManager(this));
        rvShowtimes.setAdapter(adapter);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());

        loadShowtimes();
    }

    private void loadShowtimes() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("showtimes")
            .whereEqualTo("movieId", movieId)
            .get()
            .addOnSuccessListener(snapshots -> {
                progressBar.setVisibility(View.GONE);
                showtimeList.clear();
                for (QueryDocumentSnapshot doc : snapshots) {
                    Showtime s = doc.toObject(Showtime.class);
                    s.setId(doc.getId());
                    showtimeList.add(s);
                }
                adapter.notifyDataSetChanged();
                if (showtimeList.isEmpty()) {
                    Toast.makeText(this, "Chưa có suất chiếu", Toast.LENGTH_SHORT).show();
                }
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
