package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Room;
import com.squareup.picasso.Picasso;
import java.util.List;

public class AdminPropertyAdapter extends RecyclerView.Adapter<AdminPropertyAdapter.ViewHolder> {
    
    private Context context;
    private List<Room> properties;
    private OnPropertyActionListener listener;
    
    public interface OnPropertyActionListener {
        void onDelete(Room property);
        void onToggleStatus(Room property);
    }
    
    public AdminPropertyAdapter(Context context, List<Room> properties, OnPropertyActionListener listener) {
        this.context = context;
        this.properties = properties;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_property, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Room property = properties.get(position);
        
        holder.titleText.setText(property.getTitle());
        holder.addressText.setText(property.getAddress());
        holder.priceText.setText("PKR " + String.format("%,.0f", property.getPricePerMonth()));
        holder.statusText.setText(property.getAvailabilityStatus().toUpperCase());
        
        if (property.getImages() != null && !property.getImages().isEmpty()) {
            Picasso.get().load(property.getImages().get(0)).placeholder(R.drawable.ic_launcher_background).into(holder.propertyImage);
        } else {
            holder.propertyImage.setImageResource(R.drawable.ic_launcher_background);
        }
        
        holder.toggleStatusBtn.setText("available".equals(property.getAvailabilityStatus()) ? "Deactivate" : "Activate");
        
        holder.toggleStatusBtn.setOnClickListener(v -> listener.onToggleStatus(property));
        holder.deleteBtn.setOnClickListener(v -> listener.onDelete(property));
    }
    
    @Override
    public int getItemCount() { return properties.size(); }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView propertyImage;
        TextView titleText, addressText, priceText, statusText;
        Button toggleStatusBtn, deleteBtn;
        
        public ViewHolder(View itemView) {
            super(itemView);
            propertyImage = itemView.findViewById(R.id.propertyImage);
            titleText = itemView.findViewById(R.id.titleText);
            addressText = itemView.findViewById(R.id.addressText);
            priceText = itemView.findViewById(R.id.priceText);
            statusText = itemView.findViewById(R.id.statusText);
            toggleStatusBtn = itemView.findViewById(R.id.toggleStatusBtn);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}
