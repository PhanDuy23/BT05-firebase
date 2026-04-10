package com.example.firebase.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.firebase.R;
import com.example.firebase.model.Ticket;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class TicketAdapter extends RecyclerView.Adapter<TicketAdapter.ViewHolder> {

    private final List<Ticket> tickets;
    private final NumberFormat currencyFormat = NumberFormat.getNumberInstance(new Locale("vi", "VN"));

    public TicketAdapter(List<Ticket> tickets) {
        this.tickets = tickets;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Ticket t = tickets.get(position);
        holder.tvMovie.setText(t.getMovieTitle());
        holder.tvTheater.setText(t.getTheaterName());
        holder.tvDateTime.setText(t.getDate() + "  " + t.getTime());
        holder.tvSeat.setText(t.getSeatNumber());
        holder.tvPrice.setText(currencyFormat.format(t.getPrice()) + "đ");
    }

    @Override
    public int getItemCount() { return tickets.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMovie, tvTheater, tvDateTime, tvSeat, tvPrice;

        ViewHolder(View itemView) {
            super(itemView);
            tvMovie = itemView.findViewById(R.id.tvTicketMovie);
            tvTheater = itemView.findViewById(R.id.tvTicketTheater);
            tvDateTime = itemView.findViewById(R.id.tvTicketDateTime);
            tvSeat = itemView.findViewById(R.id.tvTicketSeat);
            tvPrice = itemView.findViewById(R.id.tvTicketPrice);
        }
    }
}
