package com.example.firebase.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase.R;
import com.example.firebase.model.Showtime;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class ShowtimeAdapter extends RecyclerView.Adapter<ShowtimeAdapter.ViewHolder> {

    public interface OnShowtimeClickListener {
        void onSelectClick(Showtime showtime);
    }

    private final List<Showtime> showtimes;
    private final OnShowtimeClickListener listener;
    private final NumberFormat currencyFormat = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    public ShowtimeAdapter(List<Showtime> showtimes, OnShowtimeClickListener listener) {
        this.showtimes = showtimes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_showtime, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Showtime s = showtimes.get(position);
        holder.tvTheater.setText(s.getTheaterName());
        holder.tvDateTime.setText(s.getDate() + " | " + s.getTime());
        holder.tvSeats.setText(s.getAvailableSeats() + " ghế trống");
        holder.tvPrice.setText(currencyFormat.format(s.getPrice()) + "đ");
        holder.btnSelect.setOnClickListener(v -> listener.onSelectClick(s));
    }

    @Override
    public int getItemCount() { return showtimes.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTheater, tvDateTime, tvSeats, tvPrice;
        Button btnSelect;

        ViewHolder(View itemView) {
            super(itemView);
            tvTheater = itemView.findViewById(R.id.tvTheater);
            tvDateTime = itemView.findViewById(R.id.tvDateTime);
            tvSeats = itemView.findViewById(R.id.tvSeats);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            btnSelect = itemView.findViewById(R.id.btnSelect);
        }
    }
}
