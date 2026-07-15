package com.apna.pgapp.activities;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import android.view.View;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.ChatAdapter;
import com.apna.pgapp.models.ChatMessage;
import com.apna.pgapp.models.Conversation;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.apna.pgapp.utils.NetworkUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.WriteBatch;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatActivity extends BaseActivity {

    private RecyclerView chatRecyclerView;
    private EditText messageInput;
    private FloatingActionButton sendButton;
    private ChatAdapter chatAdapter;
    private List<ChatMessage> messageList;
    private ListenerRegistration chatListener;

    private TextView tvUserName, tvDiscussing;
    private ImageView btnBack, btnDeleteChat;

    private String chatId;
    private String senderId;
    private String senderName;
    private String receiverId;
    private String roomId;
    private String ownerId; // passed for conversation logic

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        senderId = FirebaseHelper.getCurrentUserId();
        if (senderId == null) {
            Toast.makeText(this, "Session expired. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        
        receiverId = getIntent().getStringExtra(Constants.KEY_RECEIVER_ID);
        roomId = getIntent().getStringExtra(Constants.KEY_ROOM_ID);
        ownerId = getIntent().getStringExtra(Constants.KEY_OWNER_ID);

        // Robust chatId for 2-way one-to-one communication
        if (senderId.compareTo(receiverId) < 0) {
            chatId = senderId + "_" + receiverId;
        } else {
            chatId = receiverId + "_" + senderId;
        }

        initViews();
        setupRecyclerView();
        loadSenderName(); // To get current user's name
        loadReceiverDetails(); // To get other user's name for header

        sendButton.setOnClickListener(v -> sendMessage());
        btnBack.setOnClickListener(v -> finish());
        btnDeleteChat.setOnClickListener(v -> confirmDeleteFullChat());
        
        findViewById(R.id.btnAttachment).setOnClickListener(v -> openFilePicker());
        findViewById(R.id.btnGallery).setOnClickListener(v -> openGallery());

        loadData();
    }

    private void initViews() {
        chatRecyclerView = findViewById(R.id.recyclerViewChat);
        messageInput = findViewById(R.id.messageInput);
        sendButton = findViewById(R.id.sendButton);
        
        tvUserName = findViewById(R.id.tvUserName);
        tvDiscussing = findViewById(R.id.tvDiscussing);
        btnBack = findViewById(R.id.btnBack);
        btnDeleteChat = findViewById(R.id.btnDeleteChat);
    }

    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        chatAdapter = new ChatAdapter(this, messageList, senderId, this::showDeleteDialog);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        chatRecyclerView.setLayoutManager(layoutManager);
        chatRecyclerView.setAdapter(chatAdapter);

        // Scroll to bottom when keyboard appears
        chatRecyclerView.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (bottom < oldBottom) {
                chatRecyclerView.postDelayed(() -> {
                    if (messageList.size() > 0) {
                        chatRecyclerView.scrollToPosition(messageList.size() - 1);
                    }
                }, 100);
            }
        });
    }

    private void loadSenderName() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(senderId)
                .get()
                .addOnSuccessListener(doc -> {
                    senderName = doc.getString("name");
                });
    }

    private void loadReceiverDetails() {
         FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(receiverId)
                .get()
                .addOnSuccessListener(doc -> {
                    String name = doc.getString("name");
                    String profileImage = doc.getString("profileImage");
                    tvUserName.setText(name != null ? name : "User");
                    
                    if (profileImage != null && !profileImage.isEmpty()) {
                        com.bumptech.glide.Glide.with(this)
                                .load(profileImage)
                                .placeholder(R.drawable.ic_profile)
                                .circleCrop()
                                .into((com.google.android.material.imageview.ShapeableImageView) findViewById(R.id.imgUserAvatar));
                    }
                });

         // Load Property Name for subtitle
         if (roomId != null) {
             FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS).document(roomId)
                     .get()
                     .addOnSuccessListener(doc -> {
                         String roomTitle = doc.getString("title");
                         if (roomTitle != null) {
                             tvDiscussing.setText("Discussing: " + roomTitle);
                         } else {
                             tvDiscussing.setVisibility(View.GONE);
                         }
                     });
         } else {
             tvDiscussing.setVisibility(View.GONE);
         }
    }

    private void openFilePicker() {
        Toast.makeText(this, "Attachment clicked", Toast.LENGTH_SHORT).show();
    }

    private void openGallery() {
        Toast.makeText(this, "Gallery clicked", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void loadData() {
        if (chatListener != null) {
            chatListener.remove();
        }

        // Sub-collection logic
        chatListener = FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId)
                .collection("Messages")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null || value == null) return;

                    messageList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {
                        ChatMessage message = doc.toObject(ChatMessage.class);
                        messageList.add(message);
                    }
                    chatAdapter.notifyDataSetChanged();
                    if (messageList.size() > 0) {
                        chatRecyclerView.scrollToPosition(messageList.size() - 1);
                    }
                });
    }

    private void sendMessage() {
        if (!NetworkUtil.isInternetAvailable(this)) {
            Toast.makeText(this, "Internet required to send messages", Toast.LENGTH_SHORT).show();
            return;
        }

        if (senderId == null) {
            senderId = FirebaseHelper.getCurrentUserId();
            if (senderId == null) {
                Toast.makeText(this, "Authentication error. Cannot send message.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        String message = messageInput.getText().toString().trim();
        if (message.isEmpty()) return;

        String messageId = FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId).collection("Messages").document().getId();
        long timestamp = System.currentTimeMillis();

        // 1. Create Message Object
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setMessageId(messageId);
        chatMessage.setChatId(chatId);
        chatMessage.setSenderId(senderId);
        chatMessage.setSenderName(senderName);
        chatMessage.setReceiverId(receiverId);
        chatMessage.setMessage(message);
        chatMessage.setRead(false);
        chatMessage.setTimestamp(timestamp);

        // 2. Create/Update Conversation Object
        Conversation conversation = new Conversation();
        conversation.setChatId(chatId);
        conversation.setParticipants(Arrays.asList(senderId, receiverId));
        conversation.setLastMessage(message);
        conversation.setTimestamp(timestamp);
        conversation.setRoomId(roomId);

        WriteBatch batch = FirebaseHelper.getDb().batch();
        batch.set(FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId).collection("Messages").document(messageId), chatMessage);
        batch.set(FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS).document(chatId), conversation);

        batch.commit().addOnSuccessListener(aVoid -> {
            messageInput.setText("");
            if (messageList.size() > 0) {
                chatRecyclerView.smoothScrollToPosition(messageList.size() - 1);
            }
            FirebaseHelper.sendNotificationToUser(receiverId,
                    "New Message from " + (senderName != null ? senderName : "User"),
                    message);
        }).addOnFailureListener(e -> {
             Toast.makeText(this, "Failed to send: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
    
    // Initializing custom back button handling if needed (though layout has onClick)
    public void onBackClicked(View view) {
        finish();
    }

    private void showMenu(View view) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenu().add("Clear Chat");
        popup.setOnMenuItemClickListener(item -> {
            if (item.getTitle().equals("Clear Chat")) {
                confirmClearChat();
            }
            return true;
        });
        popup.show();
    }

    private void showDeleteDialog(ChatMessage message) {
        if (!message.getSenderId().equals(senderId)) return; // Only delete own messages

        new AlertDialog.Builder(this)
                .setTitle("Delete Message?")
                .setMessage("Are you sure you want to delete this message?")
                .setPositiveButton("Delete", (dialog, which) -> deleteMessage(message))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteMessage(ChatMessage message) {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId)
                .collection("Messages")
                .document(message.getMessageId())
                .delete()
                .addOnSuccessListener(aVoid -> Toast.makeText(this, "Message deleted", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to delete", Toast.LENGTH_SHORT).show());
    }

    private void confirmClearChat() {
        new AlertDialog.Builder(this)
                .setTitle("Clear Conversation")
                .setMessage("This will delete all messages in this chat. This action cannot be undone.")
                .setPositiveButton("Clear", (dialog, which) -> clearChat())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearChat() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId)
                .collection("Messages")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    WriteBatch batch = FirebaseHelper.getDb().batch();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : querySnapshot) {
                        batch.delete(doc.getReference());
                    }
                    // Also clear last message in conversation
                    Map<String, Object> clearUpdates = new HashMap<>();
                    clearUpdates.put("lastMessage", "Chat cleared");
                    batch.update(FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS).document(chatId), clearUpdates);

                    batch.commit().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Chat cleared", Toast.LENGTH_SHORT).show();
                        messageList.clear();
                        chatAdapter.notifyDataSetChanged();
                    });
                });
    }
    private void confirmDeleteFullChat() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Conversation?")
                .setMessage("Are you sure you want to delete this entire conversation? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteFullChat())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteFullChat() {
        FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId)
                .collection("Messages")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    WriteBatch batch = FirebaseHelper.getDb().batch();
                    // Step 1: Delete all messages
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : querySnapshot) {
                        batch.delete(doc.getReference());
                    }
                    // Step 2: Delete main conversation document
                    batch.delete(FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS).document(chatId));

                    batch.commit().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Chat deleted successfully", Toast.LENGTH_SHORT).show();
                        finish();
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to delete chat: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                });
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (chatListener != null) {
            chatListener.remove();
        }
    }
}