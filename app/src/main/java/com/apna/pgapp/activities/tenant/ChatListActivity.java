package com.apna.pgapp.activities.tenant;

import android.os.Bundle;
import android.widget.Toast;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.BaseActivity;
import com.apna.pgapp.adapters.ChatListAdapter;
import com.apna.pgapp.models.Conversation;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatListActivity extends BaseActivity {

    private RecyclerView recyclerViewChats;
    private ChatListAdapter chatListAdapter;
    private List<Conversation> conversationList;
    private ListenerRegistration conversationListener;
    private String currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        currentUserId = FirebaseHelper.getCurrentUserId();

        recyclerViewChats = findViewById(R.id.recyclerViewChats);
        conversationList = new ArrayList<>();
        chatListAdapter = new ChatListAdapter(this, conversationList, currentUserId, this::showDeleteConfirmation);
        
        recyclerViewChats.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewChats.setAdapter(chatListAdapter);

        loadData();
    }

    @Override
    protected void loadData() {
        if (conversationListener != null) {
            conversationListener.remove();
        }

        conversationListener = FirebaseHelper.getDb().collection(Constants.COLLECTION_CONVERSATIONS)
                .whereArrayContains("participants", currentUserId)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Error loading chats: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value == null) return;

                    conversationList.clear();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {
                        Conversation conversation = doc.toObject(Conversation.class);
                        
                        // Determine the 'other' user to display
                        String otherId = null;
                        for (String id : conversation.getParticipants()) {
                            if (!id.equals(currentUserId)) {
                                otherId = id;
                                break;
                            }
                        }
                        
                        if (otherId != null) {
                            conversation.setOtherUserId(otherId);
                            
                            final String finalOtherId = otherId;
                            // Fetch other user details if not already present
                            if (conversation.getOtherUserName() == null || conversation.getOtherUserName().equals("User")) {
                                FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(finalOtherId)
                                        .get()
                                        .addOnSuccessListener(userDoc -> {
                                            if (userDoc.exists()) {
                                                conversation.setOtherUserName(userDoc.getString("name"));
                                                conversation.setOtherUserImage(userDoc.getString("profileImage"));
                                                chatListAdapter.notifyDataSetChanged();
                                            }
                                        });
                            }
                            conversationList.add(conversation);
                        }
                    }
                    
                    // Sort locally by timestamp descending
                    java.util.Collections.sort(conversationList, (c1, c2) -> Long.compare(c2.getTimestamp(), c1.getTimestamp()));
                    
                    chatListAdapter.notifyDataSetChanged();
                });
    }

    private void showDeleteConfirmation(Conversation conversation) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Conversation?")
                .setMessage("Are you sure you want to delete this entire conversation? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> deleteChat(conversation))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteChat(Conversation conversation) {
        com.google.firebase.firestore.FirebaseFirestore db = FirebaseHelper.getDb();
        String chatId = conversation.getChatId();

        // Step 1: Delete Messages sub-collection
        db.collection(Constants.COLLECTION_CONVERSATIONS)
                .document(chatId)
                .collection("Messages")
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    com.google.firebase.firestore.WriteBatch batch = db.batch();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : querySnapshot) {
                        batch.delete(doc.getReference());
                    }
                    // Step 2: Delete Conversation document
                    batch.delete(db.collection(Constants.COLLECTION_CONVERSATIONS).document(chatId));

                    batch.commit().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Chat deleted successfully", Toast.LENGTH_SHORT).show();
                        // List will be updated by snapshot listener automatically
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
                });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (conversationListener != null) {
            conversationListener.remove();
        }
    }
}
