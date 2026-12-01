package com.szabist.studentcard;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * RecyclerView adapter for displaying campus facilities and student card services.
 */
public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ServiceViewHolder> {

    private final List<CampusService> services;

    public ServiceAdapter(List<CampusService> services) {
        this.services = services;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        CampusService service = services.get(position);
        holder.tvServiceTitle.setText(service.getTitle());
        holder.tvServiceDesc.setText(service.getDescription());
        holder.tvServiceStatus.setText(service.getStatus());
        holder.tvServiceLocation.setText(service.getLocation());

        holder.itemView.setOnClickListener(v -> new AlertDialog.Builder(v.getContext())
                .setTitle(service.getTitle())
                .setMessage(service.getDescription()
                        + "\n\nLocation: " + service.getLocation()
                        + "\nCard Access: " + service.getStatus())
                .setPositiveButton("Close", null)
                .show());
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        final TextView tvServiceTitle;
        final TextView tvServiceDesc;
        final TextView tvServiceStatus;
        final TextView tvServiceLocation;

        ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceTitle = itemView.findViewById(R.id.tvServiceTitle);
            tvServiceDesc = itemView.findViewById(R.id.tvServiceDesc);
            tvServiceStatus = itemView.findViewById(R.id.tvServiceStatus);
            tvServiceLocation = itemView.findViewById(R.id.tvServiceLocation);
        }
    }
}
