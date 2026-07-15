package com.apna.pgapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.models.User;
import com.squareup.picasso.Picasso;
import de.hdodenhof.circleimageview.CircleImageView;
import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.ViewHolder> {
    
    private Context context;
    private List<User> users;
    private OnUserActionListener listener;
    
    public interface OnUserActionListener {
        void onToggleBlock(User user);
        void onDelete(User user);
    }
    
    public UsersAdapter(Context context, List<User> users, OnUserActionListener listener) {
        this.context = context;
        this.users = users;
        this.listener = listener;
    }
    
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_user, parent, false);
        return new ViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        
        holder.nameText.setText(user.getName());
        holder.emailText.setText(user.getEmail());
        holder.roleText.setText(user.getRole().toUpperCase());
        
        Picasso.get()
            .load(user.getProfileImage())
            .placeholder(R.drawable.ic_person)
            .into(holder.profileImage);
            
        if (user.isBlocked()) {
            holder.blockBtn.setImageResource(R.drawable.ic_lock); // Reusing lock icon for unblock
            holder.statusText.setVisibility(View.VISIBLE);
            holder.statusText.setText("BLOCKED");
        } else {
            holder.blockBtn.setImageResource(R.drawable.ic_info); // Using info as fallback for block action if ic_block missing
            holder.statusText.setVisibility(View.GONE);
        }
        
        holder.blockBtn.setOnClickListener(v -> listener.onToggleBlock(user));
        holder.deleteBtn.setOnClickListener(v -> listener.onDelete(user));
    }
    
    @Override
    public int getItemCount() { return users.size(); }
    
    public static class ViewHolder extends RecyclerView.ViewHolder {
        CircleImageView profileImage;
        TextView nameText, emailText, roleText, statusText;
        ImageButton blockBtn, deleteBtn;
        
        public ViewHolder(View itemView) {
            super(itemView);
            profileImage = itemView.findViewById(R.id.profileImage);
            nameText = itemView.findViewById(R.id.nameText);
            emailText = itemView.findViewById(R.id.emailText);
            roleText = itemView.findViewById(R.id.roleText);
            statusText = itemView.findViewById(R.id.statusText);
            blockBtn = itemView.findViewById(R.id.blockBtn);
            deleteBtn = itemView.findViewById(R.id.deleteBtn);
        }
    }
}
