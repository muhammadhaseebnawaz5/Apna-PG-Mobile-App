package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Report;
import java.util.List;

public class ReportsAdapter extends RecyclerView.Adapter<ReportsAdapter.ViewHolder> {
    
    private Context context;
    private List<Report> reports;
    
    public ReportsAdapter(Context context, List<Report> reports) {
        this.context = context;
        this.reports = reports;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_report_admin, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Report report = reports.get(position);
        holder.reasonText.setText(report.getReason());
        holder.statusText.setText(report.getStatus().toUpperCase());
        holder.byText.setText("By: " + report.getReportedBy());
    }
    
    @Override
    public int getItemCount() { return reports.size(); }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView reasonText, statusText, byText;
        public ViewHolder(View itemView) {
            super(itemView);
            reasonText = itemView.findViewById(R.id.reasonText);
            statusText = itemView.findViewById(R.id.statusText);
            byText = itemView.findViewById(R.id.byText);
        }
    }
}
