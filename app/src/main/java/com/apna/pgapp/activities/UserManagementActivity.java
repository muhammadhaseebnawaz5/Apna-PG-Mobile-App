package com.apna.pgapp.activities;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.apna.pgapp.R;
import com.apna.pgapp.fragments.UserListFragment;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class UserManagementActivity extends AppCompatActivity {
    
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);
        
        initViews();
        setupViewPager();
    }
    
    private void initViews() {
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("User Management");
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }
    
    private void setupViewPager() {
        UserPagerAdapter pagerAdapter = new UserPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
        
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("All Users"); break;
                case 1: tab.setText("Tenants"); break;
                case 2: tab.setText("Owners"); break;
            }
        }).attach();
    }
    
    private static class UserPagerAdapter extends FragmentStateAdapter {
        public UserPagerAdapter(FragmentActivity fa) { super(fa); }
        
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0: return UserListFragment.newInstance("all");
                case 1: return UserListFragment.newInstance("tenant");
                case 2: return UserListFragment.newInstance("owner");
                default: return UserListFragment.newInstance("all");
            }
        }
        
        @Override
        public int getItemCount() { return 3; }
    }
}
