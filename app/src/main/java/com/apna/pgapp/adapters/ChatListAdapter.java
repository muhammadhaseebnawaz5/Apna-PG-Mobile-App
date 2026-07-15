package com.apna.pgapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.ChatActivity;
import com.apna.pgapp.models.Conversation;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.DateUtil;
import java.util.List;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ConversationViewHolder> {

    private Context context;
    private List<Conversation> conversationList;
    private String currentUserId;
    private OnDeleteClickListener deleteListener;

    public interface OnDeleteClickListener {
        void onDeleteClick(Conversation conversation);
    }

    public ChatListAdapter(Context context, List<Conversation> conversationList, String currentUserId, OnDeleteClickListener deleteListener) {
        this.context = context;
        this.conversationList = conversationList;
        this.currentUserId = currentUserId;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ConversationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chat_list, parent, false);
        return new ConversationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ConversationViewHolder holder, int position) {
        Conversation conversation = conversationList.get(position);

        holder.userName.setText(conversation.getOtherUserName() != null ? conversation.getOtherUserName() : "User");
        holder.lastMessage.setText(conversation.getLastMessage());
        holder.timestamp.setText(DateUtil.formatTime(conversation.getTimestamp()));

        if (conversation.getOtherUserImage() != null && !conversation.getOtherUserImage().isEmpty()) {
            com.bumptech.glide.Glide.with(context)
                    .load(conversation.getOtherUserImage())
                    .placeholder(R.drawable.ic_profile)
                    .circleCrop()
                    .into(holder.userAvatar);
        } else {
            holder.userAvatar.setImageResource(R.drawable.ic_profile);
        }

        // Simple click listener to open chat
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChatActivity.class);
            // Pass necessary data to open existing chat
            // We need receiverId, which is otherUserId
            intent.putExtra(Constants.KEY_RECEIVER_ID, conversation.getOtherUserId());
            intent.putExtra(Constants.KEY_ROOM_ID, conversation.getRoomId());
            intent.putExtra(Constants.KEY_OWNER_ID, conversation.getOtherUserId()); // Assuming other is owner/tenant
            context.startActivity(intent);
        });

        holder.itemView.setOnLongClickListener(v -> {
            android.widget.PopupMenu popup = new android.widget.PopupMenu(context, v);
            popup.getMenu().add("Delete Chat");
            popup.setOnMenuItemClickListener(item -> {
                if (item.getTitle().equals("Delete Chat") && deleteListener != null) {
                    deleteListener.onDeleteClick(conversation);
                }
                return true;
            });
            popup.show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return conversationList.size();
    }

    static class ConversationViewHolder extends RecyclerView.ViewHolder {
        ImageView userAvatar;
        TextView userName, lastMessage, timestamp;

        public ConversationViewHolder(@NonNull View itemView) {
            super(itemView);
            userAvatar = itemView.findViewById(R.id.iv_user_avatar);
            userName = itemView.findViewById(R.id.tv_user_name);
            lastMessage = itemView.findViewById(R.id.tv_last_message);
            timestamp = itemView.findViewById(R.id.tv_timestamp);
        }
    }
}
