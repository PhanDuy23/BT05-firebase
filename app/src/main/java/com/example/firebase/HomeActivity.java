package com.example.firebase;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase.adapter.MovieAdapter;
import com.example.firebase.model.Movie;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends AppCompatActivity {

    private RecyclerView rvMovies;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private List<Movie> movieList = new ArrayList<>();
    private MovieAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rvMovies = findViewById(R.id.rvMovies);
        progressBar = findViewById(R.id.progressBar);

        adapter = new MovieAdapter(movieList, movie -> {
            Intent intent = new Intent(this, MovieDetailActivity.class);
            intent.putExtra("movieId", movie.getId());
            intent.putExtra("movieTitle", movie.getTitle());
            startActivity(intent);
        });
        rvMovies.setLayoutManager(new LinearLayoutManager(this));
        rvMovies.setAdapter(adapter);

        findViewById(R.id.tvLogout).setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });

        findViewById(R.id.tvMyTickets).setOnClickListener(v ->
            startActivity(new Intent(this, MyTicketsActivity.class))
        );

        loadMovies();
    }

    private void loadMovies() {
        progressBar.setVisibility(View.VISIBLE);
        db.collection("movies").get()
            .addOnSuccessListener(snapshots -> {
                progressBar.setVisibility(View.GONE);
                movieList.clear();
                for (QueryDocumentSnapshot doc : snapshots) {
                    Movie movie = doc.toObject(Movie.class);
                    movie.setId(doc.getId());
                    movieList.add(movie);
                }
                // Nếu chưa có dữ liệu, seed dữ liệu mẫu
                if (movieList.isEmpty()) seedSampleData();
                else adapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(this, "Lỗi tải phim: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }

    private void seedSampleData() {
        // Seed theaters
        seedTheater("CGV Vincom", "72 Lê Thánh Tôn, Q.1, TP.HCM", 120);
        seedTheater("Lotte Cinema", "469 Nguyễn Hữu Thọ, Q.7, TP.HCM", 100);

        // Seed movies
        seedMovie("Avengers: Endgame", "Hành động / Phiêu lưu", "181 phút",
                "Sau sự kiện Infinity War, các Avengers tập hợp lại để đảo ngược hành động của Thanos.",
                "https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg", 8.4f);
        seedMovie("Interstellar", "Khoa học viễn tưởng", "169 phút",
                "Một nhóm phi hành gia du hành qua lỗ sâu để tìm kiếm ngôi nhà mới cho nhân loại.",
                "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg", 8.6f);
        seedMovie("The Dark Knight", "Hành động / Tội phạm", "152 phút",
                "Batman đối mặt với Joker - kẻ phản diện hỗn loạn muốn hủy diệt Gotham.",
                "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg", 9.0f);
    }

    private void seedMovie(String title, String genre, String duration, String desc, String poster, float rating) {
        Movie movie = new Movie();
        movie.setTitle(title);
        movie.setGenre(genre);
        movie.setDuration(duration);
        movie.setDescription(desc);
        movie.setPosterUrl(poster);
        movie.setRating(rating);

        db.collection("movies").add(movie)
            .addOnSuccessListener(ref -> {
                movie.setId(ref.getId());
                movieList.add(movie);
                adapter.notifyDataSetChanged();
                // Seed showtimes cho mỗi phim
                seedShowtime(ref.getId(), title, "CGV Vincom", "2025-04-15", "18:00", 120000);
                seedShowtime(ref.getId(), title, "CGV Vincom", "2025-04-15", "21:00", 120000);
                seedShowtime(ref.getId(), title, "Lotte Cinema", "2025-04-16", "19:30", 110000);
            });
    }

    private void seedTheater(String name, String address, int seats) {
        com.example.firebase.model.Theater theater = new com.example.firebase.model.Theater();
        theater.setName(name);
        theater.setAddress(address);
        theater.setTotalSeats(seats);
        db.collection("theaters").add(theater);
    }

    private void seedShowtime(String movieId, String movieTitle, String theaterName,
                               String date, String time, double price) {
        com.example.firebase.model.Showtime showtime = new com.example.firebase.model.Showtime();
        showtime.setMovieId(movieId);
        showtime.setTheaterName(theaterName);
        showtime.setDate(date);
        showtime.setTime(time);
        showtime.setPrice(price);
        showtime.setAvailableSeats(50);
        db.collection("showtimes").add(showtime);
    }
}
