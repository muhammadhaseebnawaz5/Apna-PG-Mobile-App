package com.apna.pgapp.activities.owner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.apna.pgapp.R;
import com.apna.pgapp.models.Room;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.github.dhaval2404.imagepicker.ImagePicker;
import com.apna.pgapp.adapters.ImagePickerAdapter;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import android.location.Geocoder;
import android.location.Address;
import com.google.android.gms.location.Priority;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddRoomActivity extends AppCompatActivity {

    private EditText titleInput, descriptionInput, locationInput, priceInput, bedsInput;
    private CheckBox checkWifi, checkAC, checkMeals;
    private RecyclerView imageRecyclerView;
    private androidx.cardview.widget.CardView imagePickerCard;
    private Button btnSaveRoom, btnFetchLocation;
    private List<Uri> selectedImageUris = new ArrayList<>();
    private List<String> existingImages = new ArrayList<>();
    private ImagePickerAdapter imageAdapter;
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private FusedLocationProviderClient fusedLocationClient;
    private boolean isEditing = false;
    private Room roomToEdit;

    // ML Services
    private com.apna.pgapp.services.ImageAnalysisService imageAnalysisService;
    private com.apna.pgapp.services.DescriptionGenerator descriptionGenerator;
    private com.apna.pgapp.services.SmartPricingEngine smartPricingEngine;
    private com.apna.pgapp.services.FraudDetectionSystem fraudDetectionSystem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        // Initialize ML Services
        imageAnalysisService = new com.apna.pgapp.services.ImageAnalysisService();
        descriptionGenerator = new com.apna.pgapp.services.DescriptionGenerator();
        smartPricingEngine = new com.apna.pgapp.services.SmartPricingEngine();
        fraudDetectionSystem = new com.apna.pgapp.services.FraudDetectionSystem();

        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        locationInput = findViewById(R.id.locationInput); // Replaces address/city/street
        priceInput = findViewById(R.id.priceInput);
        bedsInput = findViewById(R.id.bedsInput); // Replaces bedroomInput

        // Chips
        checkWifi = findViewById(R.id.checkWifi);
        checkAC = findViewById(R.id.checkAC);
        checkMeals = findViewById(R.id.checkMeals);

        imageRecyclerView = findViewById(R.id.imageRecyclerView);
        imagePickerCard = findViewById(R.id.imagePickerCard);
        btnSaveRoom = findViewById(R.id.btnSaveRoom);
        btnFetchLocation = findViewById(R.id.btnFetchLocation);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        setupImagePicker();

        btnFetchLocation.setOnClickListener(v -> fetchLocation());

        // AI Feature Buttons
        findViewById(R.id.btnGenerateDesc).setOnClickListener(v -> generateDescription());
        findViewById(R.id.btnSuggestPrice).setOnClickListener(v -> suggestPrice());

        // CHECK IF EDITING
        if (getIntent().hasExtra("isEditing")) {
            isEditing = getIntent().getBooleanExtra("isEditing", false);
            roomToEdit = getIntent().getParcelableExtra("roomData");
            if (isEditing && roomToEdit != null) {
                populateUIForEdit();
            }
        }
        btnSaveRoom.setOnClickListener(v -> addRoom());
    }

    private void generateDescription() {
        if (titleInput.getText().toString().isEmpty() && locationInput.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter at least a Title or Location first.", Toast.LENGTH_SHORT).show();
            return;
        }

        Room tempRoom = new Room();
        tempRoom.setTitle(titleInput.getText().toString());
        tempRoom.setCity(locationInput.getText().toString()); // Approximation
        tempRoom.setArea(locationInput.getText().toString());
        
        try {
            String bedStr = bedsInput.getText().toString().replaceAll("[^0-9]", "");
            if (!bedStr.isEmpty()) tempRoom.setBedroomCount(Integer.parseInt(bedStr));
        } catch (Exception e) {}

        List<String> features = new ArrayList<>();
        if (checkWifi.isChecked()) features.add("WiFi");
        if (checkAC.isChecked()) features.add("AC");
        if (checkMeals.isChecked()) features.add("Meals");
        tempRoom.setFeatures(features);

        String generated = descriptionGenerator.generateDescription(tempRoom);
        descriptionInput.setText(generated);
        Toast.makeText(this, "✨ Description Generated!", Toast.LENGTH_SHORT).show();
    }

    private void suggestPrice() {
        if (locationInput.getText().toString().isEmpty()) {
            Toast.makeText(this, "Please enter a Location for price suggestion.", Toast.LENGTH_SHORT).show();
            return;
        }

        Room tempRoom = new Room();
        tempRoom.setCity(locationInput.getText().toString());
        
        try {
            String bedStr = bedsInput.getText().toString().replaceAll("[^0-9]", "");
            if (!bedStr.isEmpty()) tempRoom.setBedroomCount(Integer.parseInt(bedStr));
        } catch (Exception e) {}

        List<String> features = new ArrayList<>();
        if (checkWifi.isChecked()) features.add("WiFi");
        if (checkAC.isChecked()) features.add("AC");
        tempRoom.setFeatures(features);

        com.apna.pgapp.models.PriceRecommendation recommendation = smartPricingEngine.getPriceRecommendation(tempRoom);
        
        new androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("💰 Price Suggestion")
            .setMessage(recommendation.getMessage() + "\n\nOptimal Price: " + (int)recommendation.getOptimalPrice() + "\nRange: " + (int)recommendation.getMinPrice() + " - " + (int)recommendation.getMaxPrice())
            .setPositiveButton("Use Optimal", (dialog, which) -> priceInput.setText(String.valueOf((int)recommendation.getOptimalPrice())))
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void setupImagePicker() {
        imageAdapter = new ImagePickerAdapter(this, selectedImageUris, position -> {
            selectedImageUris.remove(position);
            imageAdapter.notifyItemRemoved(position);
        });
        imageRecyclerView.setAdapter(imageAdapter);

        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Intent data = result.getData();
                        List<Uri> newImages = new ArrayList<>();
                        
                        // Check for Multiple Images
                        if (data.getClipData() != null) {
                            int count = data.getClipData().getItemCount();
                            for (int i = 0; i < count; i++) {
                                if (selectedImageUris.size() >= 5) break;
                                Uri imageUri = data.getClipData().getItemAt(i).getUri();
                                if (!selectedImageUris.contains(imageUri)) {
                                    selectedImageUris.add(imageUri);
                                    newImages.add(imageUri);
                                }
                            }
                        } 
                        // Check for Single Image
                        else if (data.getData() != null) {
                            Uri imageUri = data.getData();
                            if (selectedImageUris.size() < 5 && !selectedImageUris.contains(imageUri)) {
                                selectedImageUris.add(imageUri);
                                newImages.add(imageUri);
                            }
                        }
                        imageAdapter.notifyDataSetChanged();
                        
                        // Analyze new images
                        analyzeImages(newImages);
                    }
                }
        );

        imagePickerCard.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
            imagePickerLauncher.launch(Intent.createChooser(intent, "Select up to 5 Pictures"));
        });
    }

    private void analyzeImages(List<Uri> images) {
        if (images.isEmpty()) return;
        Toast.makeText(this, "AI Analyzing images...", Toast.LENGTH_SHORT).show();

        for (Uri uri : images) {
            try {
                // Convert Uri to Bitmap
                android.graphics.Bitmap bitmap = android.provider.MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                imageAnalysisService.analyzeImage(bitmap, new com.apna.pgapp.services.ImageAnalysisService.AnalysisCallback() {
                    @Override
                    public void onSuccess(com.apna.pgapp.models.ImageAnalysisResult result) {
                        runOnUiThread(() -> {
                            if (result.getDetectedAmenities().contains("Bedroom")) {
                                // Simple heuristic: if we detect a bedroom, maybe increment count? 
                                // For now just log or toast
                            }
                            // Auto-check features if detected (high confidence)
                            if (result.getDetectedAmenities().contains("AC") || result.getDetectedAmenities().contains("Air Conditioner")) {
                                checkAC.setChecked(true);
                            }
                            if (result.getDetectedAmenities().contains("TV") || result.getDetectedAmenities().contains("Television")) {
                                // Add checkTV logic if chip existed
                            }
                        });
                    }

                    @Override
                    public void onError(String error) {
                        // Ignore errors silently for UI smoothness
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private void fetchLocation() {
        if (androidx.core.app.ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }

        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null).addOnSuccessListener(location -> {
            if (location != null) {
                try {
                    Geocoder geocoder = new Geocoder(this, Locale.getDefault());
                    List<Address> addresses = geocoder.getFromLocation(location.getLatitude(), location.getLongitude(), 1);
                    if (addresses != null && !addresses.isEmpty()) {
                        Address address = addresses.get(0);
                        String feature = address.getFeatureName();
                        String subLocality = address.getSubLocality();
                        String locality = address.getLocality();
                        
                        String fullAddress = (feature != null ? feature + ", " : "") + 
                                            (subLocality != null ? subLocality + ", " : "") + 
                                            (locality != null ? locality : "");
                        
                        locationInput.setText(fullAddress);
                        Toast.makeText(this, "Location detected!", Toast.LENGTH_SHORT).show();
                    }
                } catch (Exception e) {
                    Toast.makeText(this, "Failed to get address: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Location not found. Enable GPS!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateUIForEdit() {
        titleInput.setText(roomToEdit.getTitle());
        descriptionInput.setText(roomToEdit.getDescription());
        locationInput.setText(roomToEdit.getAddress()); // Match locationInput
        priceInput.setText(String.valueOf(roomToEdit.getPricePerMonth()));
        bedsInput.setText(String.valueOf(roomToEdit.getBedroomCount()));
        
        if (roomToEdit.getFeatures() != null) {
            checkWifi.setChecked(roomToEdit.getFeatures().contains("WiFi"));
            checkAC.setChecked(roomToEdit.getFeatures().contains("AC"));
            checkMeals.setChecked(roomToEdit.getFeatures().contains("Meals"));
        }

        if (roomToEdit.getImages() != null && !roomToEdit.getImages().isEmpty()) {
            existingImages = roomToEdit.getImages();
            for (String imgPath : existingImages) {
                selectedImageUris.add(Uri.parse(imgPath));
            }
            imageAdapter.notifyDataSetChanged();
        }

        btnSaveRoom.setText("Update Listing");
        setTitle("Edit Room");
    }

    private void addRoom() {
        String title = titleInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();
        String location = locationInput.getText().toString().trim();
        String priceStr = priceInput.getText().toString().trim();
        String bedsStr = bedsInput.getText().toString().trim();

        if (!isEditing && selectedImageUris.isEmpty()) {
            Toast.makeText(this, "Please select at least one image!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (title.isEmpty() || description.isEmpty() || location.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields!", Toast.LENGTH_SHORT).show();
            return;
        }

        int price = 0;
        try {
            price = Integer.parseInt(priceStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price!", Toast.LENGTH_SHORT).show();
            return;
        }

        int bedrooms = 1;
        try {
            bedrooms = Integer.parseInt(bedsStr.replaceAll("\\D+", ""));
        } catch (Exception ignored) {
        }

        List<String> features = new ArrayList<>();
        if (checkWifi.isChecked()) features.add("WiFi");
        if (checkAC.isChecked()) features.add("AC");
        if (checkMeals.isChecked()) features.add("Meals");

        // 🤖 Fraud Detection Check
        Room checkRoom = new Room();
        checkRoom.setTitle(title);
        checkRoom.setDescription(description);
        checkRoom.setPricePerMonth(price);
        checkRoom.setCity(location); // Approx
        checkRoom.setImages(new ArrayList<>()); // Placeholders
        for (Uri uri : selectedImageUris) checkRoom.getImages().add(uri.toString());
        
        com.apna.pgapp.models.FraudAnalysisResult fraudResult = fraudDetectionSystem.analyzePropertyQuick(checkRoom); // Owner data fetched inside if needed, passing null for now or fetch upstream
        
        final String fTitle = title;
        final String fDescription = description;
        final String fLocation = location;
        final int fPrice = price;
        final int fBedrooms = bedrooms;
        final List<String> fFeatures = features;

        if (fraudResult.getScore() > 70) { // High Risk
             new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("⚠️ Listing Flagged")
                .setMessage("Your listing has been flagged for potential issues:\n" + String.join("\n", fraudResult.getWarnings()))
                .setPositiveButton("Edit", null)
                .setNegativeButton("Submit Anyway", (dialog, which) -> proceedSaveRoom(fTitle, fDescription, fLocation, fPrice, fBedrooms, fFeatures))
                .show();
             return;
        }

        proceedSaveRoom(title, description, location, price, bedrooms, features);
    }

    private void proceedSaveRoom(String title, String description, String location, int price, int bedrooms, List<String> features) {
        btnSaveRoom.setEnabled(false);
        btnSaveRoom.setText(isEditing ? "Updating..." : "Publishing...");

        final int finalPrice = price;
        final int finalBedrooms = bedrooms;

        // Reverting to Local Image Saving as requested
        new Thread(() -> {
            try {
                List<String> images = new ArrayList<>();

                if (!selectedImageUris.isEmpty()) {
                    for (Uri uri : selectedImageUris) {
                        if (uri.toString().startsWith("http") || uri.toString().startsWith("/")) {
                            // Already a URL or absolute path (existing image)
                            images.add(uri.toString());
                            continue;
                        }

                        // Save new image locally
                        String fileName = "room_" + System.currentTimeMillis() + "_" + images.size() + ".jpg";
                        java.io.File outputDir = getExternalFilesDir("RoomImages");
                        if (!outputDir.exists()) outputDir.mkdirs();
                        java.io.File outputFile = new java.io.File(outputDir, fileName);

                        java.io.InputStream inputStream = getContentResolver().openInputStream(uri);
                        java.io.FileOutputStream outputStream = new java.io.FileOutputStream(outputFile);
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = inputStream.read(buffer)) != -1) {
                            outputStream.write(buffer, 0, bytesRead);
                        }
                        inputStream.close();
                        outputStream.close();
                        images.add(outputFile.getAbsolutePath());
                    }
                }

                runOnUiThread(() -> {
                    saveRoomToFirestore(title, description, location, finalPrice, finalBedrooms, features, images);
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    btnSaveRoom.setEnabled(true);
                    btnSaveRoom.setText(isEditing ? "Update Listing" : "Publish Listing");
                    Toast.makeText(this, "Failed to save locally: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void saveRoomToFirestore(String title, String description, String location, int price, int bedrooms, List<String> features, List<String> images) {
        String ownerId = FirebaseHelper.getCurrentUserId();
        String roomId = isEditing ? roomToEdit.getRoomId() : 
                       FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS).document().getId();

        FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS).document(ownerId)
                .get()
                .addOnSuccessListener(userDoc -> {
                    Room room = isEditing ? roomToEdit : new Room();
                    room.setRoomId(roomId);
                    room.setOwnerId(ownerId);
                    room.setOwnerName(userDoc.getString("name"));
                    room.setOwnerPhone(userDoc.getString("phone"));
                    room.setTitle(title);
                    room.setDescription(description);
                    room.setAddress(location);
                    room.setPricePerMonth(price);
                    room.setFeatures(features);
                    room.setImages(images);
                    room.setAvailabilityStatus(Constants.AVAILABLE); // Ensure visible
                    room.setBedroomCount(bedrooms);
                    room.setUpdatedAt(System.currentTimeMillis());
                    if (!isEditing) room.setCreatedAt(System.currentTimeMillis());

                    FirebaseHelper.getDb().collection(Constants.COLLECTION_ROOMS)
                            .document(roomId)
                            .set(room)
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(this, isEditing ? "Room updated!" : "Room added!", Toast.LENGTH_SHORT).show();
                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnSaveRoom.setEnabled(true);
                                btnSaveRoom.setText(isEditing ? "Update Listing" : "Publish Listing");
                                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            });
                })
                .addOnFailureListener(e -> {
                     btnSaveRoom.setEnabled(true);
                     Toast.makeText(this, "Failed to fetch user info: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
