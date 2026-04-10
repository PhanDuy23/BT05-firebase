package com.example.firebase;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.firebase.model.Ticket;
import com.example.firebase.service.NotificationHelper;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;

import java.text.NumberFormat;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity {

    private TextInputEditText etSeatNumber;
    private Button btnConfirm;
    private ProgressBar progressBar;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private String showtimeId, movieTitle, theaterName, date, time, movieId;
    private double price;
    private final NumberFormat currencyFormat = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        showtimeId = getIntent().getStringExtra("showtimeId");
        movieTitle = getIntent().getStringExtra("movieTitle");
        theaterName = getIntent().getStringExtra("theaterName");
        date = getIntent().getStringExtra("date");
        time = getIntent().getStringExtra("time");
        price = getIntent().getDoubleExtra("price", 0);
        movieId = getIntent().getStringExtra("movieId");

        ((TextView) findViewById(R.id.tvBookMovieTitle)).setText(movieTitle);
        ((TextView) findViewById(R.id.tvBookTheater)).setText("📍 " + theaterName);
        ((TextView) findViewById(R.id.tvBookDateTime)).setText("🗓 " + date + "  ⏰ " + time);
        ((TextView) findViewById(R.id.tvBookPrice)).setText(currencyFormat.format(price) + "đ");

        etSeatNumber = findViewById(R.id.etSeatNumber);
        btnConfirm = findViewById(R.id.btnConfirmBooking);
        progressBar = findViewById(R.id.progressBar);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        btnConfirm.setOnClickListener(v -> validateAndBook());
    }

    private void validateAndBook() {
        String seat = etSeatNumber.getText().toString().trim().toUpperCase();
        if (seat.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập số ghế", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        // Kiểm tra ghế đã được đặt chưa
        db.collection("tickets")
            .whereEqualTo("showtimeId", showtimeId)
            .whereEqualTo("seatNumber", seat)
            .get()
            .addOnSuccessListener(snapshots -> {
                if (!snapshots.isEmpty()) {
                    setLoading(false);
                    Toast.makeText(this, "Ghế " + seat + " đã được đặt, vui lòng chọn ghế khác",
                            Toast.LENGTH_LONG).show();
                } else {
                    confirmBooking(seat);
                }
            })
            .addOnFailureListener(e -> {
                setLoading(false);
                Toast.makeText(this, "Lỗi kiểm tra ghế: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }

    private void confirmBooking(String seat) {
        String userId = mAuth.getCurrentUser().getUid();

        Ticket ticket = new Ticket();
        ticket.setUserId(userId);
        ticket.setMovieId(movieId);
        ticket.setMovieTitle(movieTitle);
        ticket.setShowtimeId(showtimeId);
        ticket.setTheaterName(theaterName);
        ticket.setDate(date);
        ticket.setTime(time);
        ticket.setSeatNumber(seat);
        ticket.setPrice(price);
        ticket.setBookedAt(Timestamp.now());

        WriteBatch batch = db.batch();
        var ticketRef = db.collection("tickets").document();
        batch.set(ticketRef, ticket);
        batch.update(db.collection("showtimes").document(showtimeId),
                "availableSeats", FieldValue.increment(-1));

        batch.commit()
            .addOnSuccessListener(unused -> {
                setLoading(false);
                // Schedule local notification nhắc trước 1 giờ
                NotificationHelper.scheduleShowtimeReminder(
                        this, ticketRef.getId(), movieTitle, theaterName, date, time);

                Toast.makeText(this, "Đặt vé thành công! Bạn sẽ được nhắc trước 1 giờ chiếu.",
                        Toast.LENGTH_LONG).show();
                startActivity(new Intent(this, MyTicketsActivity.class));
                finish();
            })
            .addOnFailureListener(e -> {
                setLoading(false);
                Toast.makeText(this, "Lỗi đặt vé: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnConfirm.setEnabled(!loading);
    }
}
