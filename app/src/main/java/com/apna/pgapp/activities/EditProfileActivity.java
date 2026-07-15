package com.apna.pgapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import com.apna.pgapp.R;

public class EditProfileActivity extends AppCompatActivity {
    
    private ImageView profileImage;
    private EditText nameInput, emailInput, phoneInput;
    private Button saveButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        
        initViews();
        loadCurrentProfile();
        setupListeners();
    }
    
    private void initViews() {
        profileImage = findViewById(R.id.profileImage);
        nameInput = findViewById(R.id.nameInput);
        emailInput = findViewById(R.id.emailInput);
        phoneInput = findViewById(R.id.phoneInput);
        saveButton = findViewById(R.id.saveButton);
    }
    
    private void loadCurrentProfile() {
        // Load current user data
    }
    
    private void setupListeners() {
        saveButton.setOnClickListener(v -> saveProfile());
        profileImage.setOnClickListener(v -> changeProfilePicture());
    }
    
    private void saveProfile() {
        String name = nameInput.getText().toString();
        String email = emailInput.getText().toString();
        String phone = phoneInput.getText().toString();
        
        // Save to Firebase
        // TODO: Implement save logic
    }
    
    private void changeProfilePicture() {
        // Open image picker
        // TODO: Implement image selection
    }
}
