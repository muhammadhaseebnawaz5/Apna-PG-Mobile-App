package com.apna.pgapp.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.LoginActivity;
import com.apna.pgapp.activities.EditProfileActivity;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {

    private TextView nameText, emailText, phoneText;
    private de.hdodenhof.circleimageview.CircleImageView profileImage;
    private com.google.android.material.chip.Chip roleChip;
    private Button logoutButton;
    private View editProfileOption;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        profileImage = view.findViewById(R.id.profileImage);
        nameText = view.findViewById(R.id.profileName);
        emailText = view.findViewById(R.id.profileEmail);
        phoneText = view.findViewById(R.id.profilePhone);
        // phoneText = view.findViewById(R.id.profilePhone); // Verify ID in layout later if needed
        roleChip = view.findViewById(R.id.roleChip);
        logoutButton = view.findViewById(R.id.logoutButton);
        editProfileOption = view.findViewById(R.id.editProfileOption);

        loadUserProfile();

        editProfileOption.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), EditProfileActivity.class));
        });

        logoutButton.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadUserProfile(); // Refresh data when returning from EditProfileActivity
    }

    private void loadUserProfile() {
        String userId = FirebaseHelper.getCurrentUserId();
        if (userId == null) return;

        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(userId)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists() && isAdded()) {
                        nameText.setText(doc.getString("name"));
                        emailText.setText(doc.getString("email"));
                        phoneText.setText(doc.getString("phone"));
                        
                        String profileImageUrl = doc.getString("profileImage");
                        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                            com.bumptech.glide.Glide.with(this)
                                    .load(profileImageUrl)
                                    .placeholder(R.drawable.placeholder_avatar)
                                    .into(profileImage);
                        }

                        String role = doc.getString("role");
                        if (role != null) {
                            roleChip.setText(role.substring(0, 1).toUpperCase() + role.substring(1));
                        }
                    }
                });
    }
}
