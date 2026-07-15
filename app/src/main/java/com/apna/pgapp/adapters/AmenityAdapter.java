package com.apna.pgapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import java.util.List;

public class AmenityAdapter extends RecyclerView.Adapter<AmenityAdapter.ViewHolder> {

    private List<String> amenities;

    public AmenityAdapter(List<String> amenities) {
        this.amenities = amenities;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_amenity, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String amenity = amenities.get(position);
        holder.label.setText(amenity);
        // Add icon logic here if needed based on string
    }

    @Override
    public int getItemCount() {
        return amenities.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView label;
        ImageView icon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            label = itemView.findViewById(R.id.tv_amenity_label);
            icon = itemView.findViewById(R.id.iv_amenity_icon);
        }
    }
}
