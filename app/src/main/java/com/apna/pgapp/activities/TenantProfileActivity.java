package com.apna.pgapp.activities;

import android.os.Bundle;
import com.apna.pgapp.R;
import com.apna.pgapp.models.MenuItem;
import java.util.ArrayList;
import java.util.List;

public class TenantProfileActivity extends BaseProfileActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tvUserName.setText("Tenant User");
    }

    @Override
    protected void setupMenu() {
        List<MenuItem> items = new ArrayList<>();
        items.add(new MenuItem(R.drawable.ic_person, "Personal Information", PersonalInfoActivity.class));
        items.add(new MenuItem(R.drawable.ic_payment, "Payments & Transactions", PaymentHistoryActivity.class));
        items.add(new MenuItem(R.drawable.ic_lock, "Login & Security", SecurityActivity.class));
        items.add(new MenuItem(R.drawable.ic_bookings, "Bookings & History", com.apna.pgapp.activities.tenant.BookingsActivity.class));
        items.add(new MenuItem(R.drawable.ic_info, "Help and Support", SupportActivity.class));
        items.add(new MenuItem(R.drawable.ic_info, "About This App", AboutActivity.class));
        
        setMenuItems(items);
    }
}
