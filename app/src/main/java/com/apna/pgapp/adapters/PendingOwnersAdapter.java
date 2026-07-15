package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.User;
import com.squareup.picasso.Picasso;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.List;

public class PendingOwnersAdapter extends RecyclerView.Adapter<PendingOwnersAdapter.ViewHolder> {
    
    private Context context;
    private List<User> owners;
    private OnOwnerActionListener listener;
    
    public interface OnOwnerActionListener {
        void onApprove(User owner);
        void onReject(User owner);
        void onViewDetails(User owner);
    }
    
    public PendingOwnersAdapter(Context context, List<User> owners, OnOwnerActionListener listener) {
        this.context = context;
        this.owners = owners;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pending_owner, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User owner = owners.get(position);
        
        holder.nameText.setText(owner.getName());
        holder.emailText.setText(owner.getEmail());
        holder.phoneText.setText(owner.getPhone());
        holder.cnicText.setText("CNIC: " + owner.getCnicNumber());
        
        Picasso.get()
            .load(owner.getProfileImage())
            .placeholder(R.drawable.ic_person)
            .into(holder.profileImage);
        
        holder.approveBtn.setOnClickListener(v -> listener.onApprove(owner));
        holder.rejectBtn.setOnClickListener(v -> listener.onReject(owner));
        holder.viewDetailsBtn.setOnClickListener(v -> listener.onViewDetails(owner));
    }
    
    @Override
    public int getItemCount() { return owners.size(); }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profileImage;
        TextView nameText, emailText, phoneText, cnicText;
        Button approveBtn, rejectBtn, viewDetailsBtn;
        
        public ViewHolder(View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            nameText = itemView.findViewById(R.id.nameText);
            emailText = itemView.findViewById(R.id.emailText);
            phoneText = itemView.findViewById(R.id.phoneText);
            cnicText = itemView.findViewById(R.id.cnicText);
            approveBtn = itemView.findViewById(R.id.approveBtn);
            rejectBtn = itemView.findViewById(R.id.rejectBtn);
            viewDetailsBtn = itemView.findViewById(R.id.viewDetailsBtn);
        }
    }
}
