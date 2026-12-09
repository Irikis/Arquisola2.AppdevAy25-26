package com.example.arquisola_appdevay2627;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class StationAdapter extends RecyclerView.Adapter<StationAdapter.StationViewHolder> {
    public interface OnStationClickListener {
        void onStationClick(Workstation station);
    }

    private final List<Workstation> stations;
    private final OnStationClickListener listener;

    public StationAdapter(List<Workstation> stations, OnStationClickListener listener) {
        this.stations = stations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_station_card, parent, false);
        return new StationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StationViewHolder holder, int position) {
        Workstation station = stations.get(position);
        holder.tvStationCode.setText(station.getStationCode());
        holder.tvLabRoom.setText(station.getLabRoom());
        holder.tvStationStatus.setText(station.getStatus());
        holder.tvIssueNote.setText(station.getIssueNote());

        int statusColor;
        switch (station.getStatus()) {
            case "Ready":
                statusColor = Color.rgb(88, 190, 125);
                break;
            case "Needs Check":
                statusColor = Color.rgb(239, 184, 75);
                break;
            default:
                statusColor = Color.rgb(238, 105, 105);
                break;
        }
        holder.tvStationStatus.setTextColor(statusColor);
        holder.itemView.setOnClickListener(v -> listener.onStationClick(station));
    }

    @Override
    public int getItemCount() {
        return stations.size();
    }

    static class StationViewHolder extends RecyclerView.ViewHolder {
        TextView tvStationCode, tvLabRoom, tvStationStatus, tvIssueNote;

        StationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStationCode = itemView.findViewById(R.id.tvCardStationCode);
            tvLabRoom = itemView.findViewById(R.id.tvCardLabRoom);
            tvStationStatus = itemView.findViewById(R.id.tvCardStatus);
            tvIssueNote = itemView.findViewById(R.id.tvCardIssueNote);
        }
    }
}
