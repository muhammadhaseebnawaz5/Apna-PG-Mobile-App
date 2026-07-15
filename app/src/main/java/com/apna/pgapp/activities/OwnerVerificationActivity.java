package com.apna.pgapp.activities;

import android.app.AlertDialog;
import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.PendingOwnersAdapter;
import com.apna.pgapp.models.User;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import com.squareup.picasso.Picasso;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OwnerVerificationActivity extends AppCompatActivity {
    
    private RecyclerView pendingOwnersRecycler;
    private PendingOwnersAdapter adapter;
    private List<User> pendingOwners;
    private TextView noPendingText;
    private ProgressBar loadingProgress;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_verification);
        
        initViews();
        setupRecyclerView();
        loadPendingOwners();
    }
    
    private void initViews() {
        pendingOwnersRecycler = findViewById(R.id.pendingOwnersRecycler);
        noPendingText = findViewById(R.id.noPendingText);
        loadingProgress = findViewById(R.id.loadingProgress);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Owner Verification");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupRecyclerView() {
        pendingOwners = new ArrayList<>();
        adapter = new PendingOwnersAdapter(this, pendingOwners, new PendingOwnersAdapter.OnOwnerActionListener() {
            @Override
            public void onApprove(User owner) {
                showApproveDialog(owner);
            }
            
            @Override
            public void onReject(User owner) {
                showRejectDialog(owner);
            }
            
            @Override
            public void onViewDetails(User owner) {
                showOwnerDetailsDialog(owner);
            }
        });
        
        pendingOwnersRecycler.setLayoutManager(new LinearLayoutManager(this));
        pendingOwnersRecycler.setAdapter(adapter);
    }
    
    private void loadPendingOwners() {
        loadingProgress.setVisibility(View.VISIBLE);
        
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
            .whereEqualTo("role", "owner")
            .whereEqualTo("verificationStatus", "pending")
            .addSnapshotListener((querySnapshot, error) -> {
                loadingProgress.setVisibility(View.GONE);
                
                if (error != null) {
                    Toast.makeText(this, "Error loading data", Toast.LENGTH_SHORT).show();
                    return;
                }
                
                pendingOwners.clear();
                if (querySnapshot != null) {
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        User owner = doc.toObject(User.class);
                        if (owner != null) {
                            owner.setUserId(doc.getId());
                            pendingOwners.add(owner);
                        }
                    }
                }
                
                adapter.notifyDataSetChanged();
                
                if (pendingOwners.isEmpty()) {
                    noPendingText.setVisibility(View.VISIBLE);
                    pendingOwnersRecycler.setVisibility(View.GONE);
                } else {
                    noPendingText.setVisibility(View.GONE);
                    pendingOwnersRecycler.setVisibility(View.VISIBLE);
                }
            });
    }
    
    private void showApproveDialog(User owner) {
        new AlertDialog.Builder(this)
            .setTitle("Approve Owner")
            .setMessage("Are you sure you want to approve " + owner.getName() + "?")
            .setPositiveButton("Approve", (dialog, which) -> approveOwner(owner))
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void approveOwner(User owner) {
        String adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("verificationStatus", "approved");
        updates.put("verificationDate", System.currentTimeMillis());
        updates.put("verifiedBy", adminId);
        
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
            .document(owner.getUserId())
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Owner approved successfully", Toast.LENGTH_SHORT).show();
                sendNotification(owner.getUserId(), "Account Approved!", "Your account has been verified.");
            });
    }
    
    private void showRejectDialog(User owner) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_reject_reason, null);
        EditText reasonInput = dialogView.findViewById(R.id.reasonInput);
        
        new AlertDialog.Builder(this)
            .setTitle("Reject Owner")
            .setView(dialogView)
            .setPositiveButton("Reject", (dialog, which) -> {
                String reason = reasonInput.getText().toString().trim();
                if (reason.isEmpty()) {
                    Toast.makeText(this, "Please provide a reason", Toast.LENGTH_SHORT).show();
                    return;
                }
                rejectOwner(owner, reason);
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
    
    private void rejectOwner(User owner, String reason) {
        String adminId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        
        Map<String, Object> updates = new HashMap<>();
        updates.put("verificationStatus", "rejected");
        updates.put("rejectionReason", reason);
        updates.put("verificationDate", System.currentTimeMillis());
        updates.put("verifiedBy", adminId);
        
        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
            .document(owner.getUserId())
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Toast.makeText(this, "Owner rejected", Toast.LENGTH_SHORT).show();
                sendNotification(owner.getUserId(), "Verification Rejected", "Reason: " + reason);
            });
    }
    
    private void showOwnerDetailsDialog(User owner) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Material_Light_NoActionBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_owner_details);
        
        ImageView profileImage = dialog.findViewById(R.id.profileImage);
        TextView nameText = dialog.findViewById(R.id.nameText);
        TextView emailText = dialog.findViewById(R.id.emailText);
        TextView phoneText = dialog.findViewById(R.id.phoneText);
        TextView cnicText = dialog.findViewById(R.id.cnicText);
        ImageView cnicFrontImage = dialog.findViewById(R.id.cnicFrontImage);
        ImageView cnicBackImage = dialog.findViewById(R.id.cnicBackImage);
        Button closeBtn = dialog.findViewById(R.id.closeBtn);
        Button approveBtn = dialog.findViewById(R.id.approveBtn);
        Button rejectBtn = dialog.findViewById(R.id.rejectBtn);
        
        nameText.setText(owner.getName());
        emailText.setText(owner.getEmail());
        phoneText.setText(owner.getPhone());
        cnicText.setText(owner.getCnicNumber());
        
        Picasso.get().load(owner.getProfileImage()).placeholder(R.drawable.ic_person).into(profileImage);
        Picasso.get().load(owner.getCnicFrontImageUrl()).placeholder(R.drawable.ic_gallery).into(cnicFrontImage);
        Picasso.get().load(owner.getCnicBackImageUrl()).placeholder(R.drawable.ic_gallery).into(cnicBackImage);
        
        cnicFrontImage.setOnClickListener(v -> showImageZoom(owner.getCnicFrontImageUrl()));
        cnicBackImage.setOnClickListener(v -> showImageZoom(owner.getCnicBackImageUrl()));
        
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        approveBtn.setOnClickListener(v -> { dialog.dismiss(); showApproveDialog(owner); });
        rejectBtn.setOnClickListener(v -> { dialog.dismiss(); showRejectDialog(owner); });
        
        dialog.show();
    }
    
    private void showImageZoom(String imageUrl) {
        Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        dialog.setContentView(R.layout.dialog_image_zoom);
        ImageView zoomImage = dialog.findViewById(R.id.zoomImage);
        Button closeBtn = dialog.findViewById(R.id.closeBtn);
        Picasso.get().load(imageUrl).into(zoomImage);
        closeBtn.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }
    
    private void sendNotification(String userId, String title, String message) {
        Map<String, Object> notification = new HashMap<>();
        notification.put("title", title);
        notification.put("message", message);
        notification.put("timestamp", System.currentTimeMillis());
        notification.put("isRead", false);
        
        FirebaseHelper.getDb().collection("notifications")
            .document(userId)
            .collection("userNotifications")
            .add(notification);
    }
}
