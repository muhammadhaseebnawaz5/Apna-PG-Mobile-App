package com.apna.pgapp.activities.owner;

import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.apna.pgapp.R;
import com.apna.pgapp.fragments.owner.OwnerBookingsFragment;
import com.apna.pgapp.fragments.owner.OwnerRoomsFragment;
import com.apna.pgapp.fragments.ProfileFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class OwnerDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private android.widget.TextView ownerWelcomeText;
    private com.google.android.material.floatingactionbutton.FloatingActionButton fabAddRoom;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_owner_dashboard);

        bottomNav = findViewById(R.id.bottom_navigation);
        ownerWelcomeText = findViewById(R.id.ownerWelcomeText);
        fabAddRoom = findViewById(R.id.fabAddRoom);

        fetchOwnerName();

        if (savedInstanceState == null) {
            loadFragment(new OwnerRoomsFragment());
        }

        fabAddRoom.setOnClickListener(v -> {
            startActivity(new android.content.Intent(OwnerDashboardActivity.this, AddRoomActivity.class));
        });

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.navigation_home) {
                fragment = new OwnerRoomsFragment();
            } else if (id == R.id.navigation_inbox) {
                startActivity(new android.content.Intent(OwnerDashboardActivity.this, com.apna.pgapp.activities.tenant.ChatListActivity.class));
                return false;
            } else if (id == R.id.navigation_requests) {
                startActivity(new android.content.Intent(OwnerDashboardActivity.this, BookingRequestsActivity.class));
                return false;
            } else if (id == R.id.navigation_profile) {
                fragment = new ProfileFragment();
            }

            return fragment != null && loadFragment(fragment);
        });
    }

    private void fetchOwnerName() {
        String currentUserId = com.apna.pgapp.utils.FirebaseHelper.getCurrentUserId();
        com.apna.pgapp.utils.FirebaseHelper.getDb().collection("Users").document(currentUserId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        if (name != null) {
                            ownerWelcomeText.setText("Welcome, " + name);
                        }
                    }
                });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment) // Updated ID
                    .commit();
            return true;
        }
        return false;
    }
}
