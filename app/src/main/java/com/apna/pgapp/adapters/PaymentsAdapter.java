package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Payment;
import java.util.List;

public class PaymentsAdapter extends RecyclerView.Adapter<PaymentsAdapter.ViewHolder> {
    
    private Context context;
    private List<Payment> payments;
    private OnPaymentActionListener listener;
    
    public interface OnPaymentActionListener {
        void onViewPayment(Payment payment);
    }
    
    public PaymentsAdapter(Context context, List<Payment> payments, OnPaymentActionListener listener) {
        this.context = context;
        this.payments = payments;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_admin, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Payment payment = payments.get(position);
        
        holder.amountText.setText("PKR " + String.format("%,.0f", payment.getAmount()));
        holder.methodText.setText(payment.getPaymentMethod());
        holder.statusText.setText(payment.getStatus().toUpperCase());
        holder.dateText.setText(payment.getPaymentDate());
        
        holder.itemView.setOnClickListener(v -> listener.onViewPayment(payment));
    }
    
    @Override
    public int getItemCount() { return payments.size(); }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView amountText, methodText, statusText, dateText;
        
        public ViewHolder(View itemView) {
            super(itemView);
            amountText = itemView.findViewById(R.id.amountText);
            methodText = itemView.findViewById(R.id.methodText);
            statusText = itemView.findViewById(R.id.statusText);
            dateText = itemView.findViewById(R.id.dateText);
        }
    }
}
