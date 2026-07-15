package com.apna.pgapp.activities;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.MenuAdapter;
import com.apna.pgapp.models.MenuItem;
import java.util.ArrayList;
import java.util.List;
import de.hdodenhof.circleimageview.CircleImageView;

public abstract class BaseProfileActivity extends AppCompatActivity {

    protected RecyclerView rvMenu;
    protected CircleImageView ivProfile;
    protected TextView tvUserName, tvViewProfile;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base_profile);

        initCommonViews();
        setupMenu();
    }

    private void initCommonViews() {
        rvMenu = findViewById(R.id.rvMenu);
        ivProfile = findViewById(R.id.profile_image);
        tvUserName = findViewById(R.id.tvUserName);
        tvViewProfile = findViewById(R.id.tvViewProfile);

        rvMenu.setLayoutManager(new LinearLayoutManager(this));
        
        findViewById(R.id.headerProfile).setOnClickListener(v -> {
            // Navigate to EditProfileActivity
        });
    }

    protected abstract void setupMenu();

    protected void setMenuItems(List<MenuItem> items) {
        MenuAdapter adapter = new MenuAdapter(this, items);
        rvMenu.setAdapter(adapter);
    }
}
