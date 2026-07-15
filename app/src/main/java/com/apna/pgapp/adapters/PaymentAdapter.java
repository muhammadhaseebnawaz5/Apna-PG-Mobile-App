package com.apna.pgapp.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Payment;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    private Context context;
    private List<Payment> paymentList;
    private boolean isOwnerView;
    private OnPaymentClickListener listener;

    public interface OnPaymentClickListener {
        void onPaymentClick(Payment payment);
    }

    public PaymentAdapter(Context context, List<Payment> paymentList, boolean isOwnerView) {
        this.context = context;
        this.paymentList = paymentList;
        this.isOwnerView = isOwnerView;
    }

    public void setOnPaymentClickListener(OnPaymentClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        Payment payment = paymentList.get(position);

        holder.tvProperty.setText(payment.getPropertyTitle() != null ? payment.getPropertyTitle() : "Property Payment");
        holder.tvAmount.setText("PKR " + String.format("%,.0f", payment.getAmount()));
        holder.tvMethod.setText("via " + payment.getPaymentMethod());
        holder.tvTID.setText("TID: " + payment.getTransactionId());

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
        holder.tvDate.setText(sdf.format(new Date(payment.getTimestamp())));

        holder.tvStatus.setText(payment.getStatus());
        
        switch (payment.getStatus()) {
            case "Pending":
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_pending);
                holder.tvStatus.setTextColor(Color.parseColor("#666666"));
                break;
            case "Verified":
                holder.tvStatus.setBackgroundResource(R.drawable.bg_status_accepted);
                holder.tvStatus.setTextColor(Color.parseColor("#2E7D32"));
                holder.tvStatus.setText("Verified");
                break;
            case "Rejected":
                holder.tvStatus.setBackgroundResource(R.drawable.btn_decline_bg);
                holder.tvStatus.setTextColor(Color.parseColor("#C62828"));
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPaymentClick(payment);
        });
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView tvProperty, tvAmount, tvStatus, tvMethod, tvDate, tvTID;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvProperty = itemView.findViewById(R.id.tvPaymentProperty);
            tvAmount = itemView.findViewById(R.id.tvPaymentAmount);
            tvStatus = itemView.findViewById(R.id.tvPaymentStatus);
            tvMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvDate = itemView.findViewById(R.id.tvPaymentDate);
            tvTID = itemView.findViewById(R.id.tvTID);
        }
    }
}
