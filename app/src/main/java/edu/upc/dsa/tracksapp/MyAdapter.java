package edu.upc.dsa.tracksapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.ViewHolder> {

    public interface OnTrackListener {
        void onTrackClick(Track track);
        void onTrackDelete(Track track);
    }

    private List<Track> values = new ArrayList<>();
    private final OnTrackListener listener;

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView txtTitol;
        public TextView txtCantant;
        public ImageButton btnEsborrar;

        public ViewHolder(View v) {
            super(v);
            txtTitol = v.findViewById(R.id.txtTitol);
            txtCantant = v.findViewById(R.id.txtCantant);
            btnEsborrar = v.findViewById(R.id.btnEsborrar);
        }
    }

    public MyAdapter(OnTrackListener listener) {
        this.listener = listener;
    }

    public void setData(List<Track> tracks) {
        this.values = tracks;
        notifyDataSetChanged();
    }

    public void remove(Track track) {
        int pos = values.indexOf(track);
        if (pos >= 0) {
            values.remove(pos);
            notifyItemRemoved(pos);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.row_track, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Track t = values.get(position);
        holder.txtTitol.setText(t.getTitle());
        holder.txtCantant.setText(t.getSinger());

        holder.itemView.setOnClickListener(v -> listener.onTrackClick(t));
        holder.btnEsborrar.setOnClickListener(v -> listener.onTrackDelete(t));
    }

    @Override
    public int getItemCount() {
        return values.size();
    }
}
