package com.apna.pgapp.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.apna.pgapp.R;
import com.apna.pgapp.adapters.UsersAdapter;
import com.apna.pgapp.models.User;
import com.apna.pgapp.utils.Constants;
import com.apna.pgapp.utils.FirebaseHelper;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserListFragment extends Fragment {
    
    private static final String ARG_TYPE = "user_type";
    private String userType;
    private RecyclerView usersRecycler;
    private UsersAdapter adapter;
    private List<User> usersList;
    
    public static UserListFragment newInstance(String type) {
        UserListFragment fragment = new UserListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TYPE, type);
        fragment.setArguments(args);
        return fragment;
    }
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            userType = getArguments().getString(ARG_TYPE);
        }
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_user_list, container, false);
        usersRecycler = view.findViewById(R.id.usersRecycler);
        setupRecyclerView();
        loadUsers();
        return view;
    }
    
    private void setupRecyclerView() {
        usersList = new ArrayList<>();
        adapter = new UsersAdapter(getContext(), usersList, new UsersAdapter.OnUserActionListener() {
            @Override
            public void onToggleBlock(User user) {
                toggleBlockUser(user);
            }
            
            @Override
            public void onDelete(User user) {
                deleteUser(user);
            }
        });
        usersRecycler.setLayoutManager(new LinearLayoutManager(getContext()));
        usersRecycler.setAdapter(adapter);
    }
    
    private void loadUsers() {
        Query query = FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS);
        
        if (!"all".equals(userType)) {
            query = query.whereEqualTo("role", userType);
        }
        
        query.addSnapshotListener((querySnapshot, error) -> {
            if (error != null) return;
            usersList.clear();
            if (querySnapshot != null) {
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    User user = doc.toObject(User.class);
                    if (user != null) {
                        user.setUserId(doc.getId());
                        usersList.add(user);
                    }
                }
            }
            adapter.notifyDataSetChanged();
        });
    }
    
    private void toggleBlockUser(User user) {
        boolean newBlockStatus = !user.isBlocked();
        String action = newBlockStatus ? "block" : "unblock";
        
        new AlertDialog.Builder(getContext())
            .setTitle(action.substring(0, 1).toUpperCase() + action.substring(1) + " User")
            .setMessage("Are you sure you want to " + action + " " + user.getName() + "?")
            .setPositiveButton("Yes", (dialog, which) -> {
                Map<String, Object> update = new HashMap<>();
                update.put("isBlocked", newBlockStatus);
                FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
                    .document(user.getUserId())
                    .update(update)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "User " + action + "ed", Toast.LENGTH_SHORT).show();
                    });
            })
            .setNegativeButton("No", null)
            .show();
    }
    
    private void deleteUser(User user) {
        new AlertDialog.Builder(getContext())
            .setTitle("Delete User")
            .setMessage("Are you sure you want to delete " + user.getName() + "? This action cannot be undone.")
            .setPositiveButton("Delete", (dialog, which) -> {
                FirebaseHelper.getDb().collection(Constants.COLLECTION_USERS)
                    .document(user.getUserId())
                    .delete()
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "User deleted", Toast.LENGTH_SHORT).show();
                    });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
