package com.apna.pgapp.activities.tenant;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.apna.pgapp.R;
import com.apna.pgapp.activities.BotChatActivity;
import com.apna.pgapp.fragments.ProfileFragment;
import com.apna.pgapp.fragments.tenant.TenantBookingsFragment;
import com.apna.pgapp.fragments.tenant.TenantHomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class TenantDashboardActivity extends AppCompatActivity {

    private BottomNavigationView bottomNav;
    private FrameLayout fragmentContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tenant_dashboard);

        bottomNav = findViewById(R.id.bottom_navigation); // Updated ID
        fragmentContainer = findViewById(R.id.fragment_container); // Updated ID

        findViewById(R.id.fab_bot).setOnClickListener(v -> {
            startActivity(new Intent(this, BotChatActivity.class));
        });

        if (savedInstanceState == null) {
            loadFragment(new TenantHomeFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                fragment = new TenantHomeFragment();
            } else if (id == R.id.nav_bookings) {
                fragment = new TenantBookingsFragment();
            } else if (id == R.id.nav_profile) {
                fragment = new ProfileFragment();
            }

            return fragment != null && loadFragment(fragment);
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
