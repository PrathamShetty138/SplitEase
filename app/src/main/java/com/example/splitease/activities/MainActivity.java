package com.example.splitease.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.splitease.R;
import com.example.splitease.adapters.GroupAdapter;
import com.example.splitease.models.Group;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private RecyclerView rvGroups;
    private LinearLayout layoutEmpty;
    private ProgressBar progressBar;
    private SwipeRefreshLayout swipeRefresh;
    private FloatingActionButton fabCreateGroup;

    private GroupAdapter groupAdapter;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private ListenerRegistration groupsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            String name = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : currentUser.getEmail();
            getSupportActionBar().setSubtitle("Hi, " + name);
        }

        rvGroups = findViewById(R.id.rvGroups);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        progressBar = findViewById(R.id.progressBar);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        fabCreateGroup = findViewById(R.id.fabCreateGroup);

        rvGroups.setLayoutManager(new LinearLayoutManager(this));
        groupAdapter = new GroupAdapter(group -> {
            Intent intent = new Intent(MainActivity.this, GroupDetailActivity.class);
            intent.putExtra("group", group);
            startActivity(intent);
        });
        rvGroups.setAdapter(groupAdapter);

        fabCreateGroup.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CreateGroupActivity.class));
        });

        swipeRefresh.setOnRefreshListener(this::loadGroups);

        loadGroups();
    }

    private void loadGroups() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        progressBar.setVisibility(View.VISIBLE);

        if (groupsListener != null) {
            groupsListener.remove();
        }

        // Real-time listener for groups where the current user is a member
        groupsListener = db.collection("groups")
                .whereArrayContains("members", user.getUid())
                .addSnapshotListener((snapshots, error) -> {
                    progressBar.setVisibility(View.GONE);
                    swipeRefresh.setRefreshing(false);

                    if (error != null) {
                        Toast.makeText(MainActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<Group> groups = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Group group = doc.toObject(Group.class);
                            if (group != null) {
                                group.setGroupId(doc.getId());
                                groups.add(group);
                            }
                        }
                    }

                    groupAdapter.setGroups(groups);
                    layoutEmpty.setVisibility(groups.isEmpty() ? View.VISIBLE : View.GONE);
                });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            if (groupsListener != null) {
                groupsListener.remove();
            }
            mAuth.signOut();
            Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (groupsListener != null) {
            groupsListener.remove();
        }
    }
}
