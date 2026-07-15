package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import java.util.ArrayList;
import java.util.List;

public class CityAdapter extends RecyclerView.Adapter<CityAdapter.ViewHolder> {

    private final List<String> cities;
    private final List<String> selectedCities;
    private final Context context;

    public CityAdapter(Context context, List<String> cities, List<String> selectedCities) {
        this.context = context;
        this.cities = cities;
        this.selectedCities = selectedCities;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_city_chip, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String city = cities.get(position);
        holder.tvCity.setText(city);

        boolean isSelected = selectedCities.contains(city);
        if (isSelected) {
            holder.tvCity.setBackgroundResource(R.drawable.bg_city_chip_selected);
            holder.tvCity.setTextColor(ContextCompat.getColor(context, R.color.white));
        } else {
            holder.tvCity.setBackgroundResource(R.drawable.bg_city_chip_unselected);
            holder.tvCity.setTextColor(ContextCompat.getColor(context, R.color.black));
        }

        holder.itemView.setOnClickListener(v -> {
            if (selectedCities.contains(city)) {
                selectedCities.remove(city);
            } else {
                selectedCities.add(city);
            }
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return cities.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCity;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCity = itemView.findViewById(R.id.tvCity);
        }
    }
}
