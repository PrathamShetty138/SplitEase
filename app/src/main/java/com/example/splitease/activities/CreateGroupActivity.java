package com.example.splitease.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.splitease.R;
import com.example.splitease.models.Group;
import com.example.splitease.models.User;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CreateGroupActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextInputEditText etGroupName, etMemberEmail;
    private MaterialButton btnAddMember, btnSubmitGroup;
    private ChipGroup chipGroupMembers;
    private ProgressBar progressBar;

    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private final Set<String> memberEmails = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_group);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etGroupName = findViewById(R.id.etGroupName);
        etMemberEmail = findViewById(R.id.etMemberEmail);
        btnAddMember = findViewById(R.id.btnAddMember);
        btnSubmitGroup = findViewById(R.id.btnSubmitGroup);
        chipGroupMembers = findViewById(R.id.chipGroupMembers);
        progressBar = findViewById(R.id.progressBar);

        // Add creator's own email by default
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null) {
            addMemberChip(currentUser.getEmail().toLowerCase(), false);
        }

        btnAddMember.setOnClickListener(v -> {
            String email = etMemberEmail.getText() != null ? etMemberEmail.getText().toString().trim().toLowerCase() : "";
            if (TextUtils.isEmpty(email) || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etMemberEmail.setError("Enter a valid email");
                etMemberEmail.requestFocus();
                return;
            }

            if (memberEmails.contains(email)) {
                Toast.makeText(this, "Member already added", Toast.LENGTH_SHORT).show();
                return;
            }

            addMemberChip(email, true);
            etMemberEmail.setText("");
        });

        btnSubmitGroup.setOnClickListener(v -> createGroupInFirestore());
    }

    private void addMemberChip(String email, boolean isRemovable) {
        memberEmails.add(email);
        Chip chip = new Chip(this);
        chip.setText(email);
        chip.setCloseIconVisible(isRemovable);
        if (isRemovable) {
            chip.setOnCloseIconClickListener(v -> {
                memberEmails.remove(email);
                chipGroupMembers.removeView(chip);
            });
        }
        chipGroupMembers.addView(chip);
    }

    private void createGroupInFirestore() {
        String groupName = etGroupName.getText() != null ? etGroupName.getText().toString().trim() : "";
        if (TextUtils.isEmpty(groupName)) {
            etGroupName.setError("Group name is required");
            etGroupName.requestFocus();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) return;

        setLoading(true);

        List<String> emailsList = new ArrayList<>(memberEmails);
        List<String> otherEmails = new ArrayList<>();
        List<String> memberUids = new ArrayList<>();
        memberUids.add(currentUser.getUid());

        for (String email : emailsList) {
            if (!email.equalsIgnoreCase(currentUser.getEmail())) {
                otherEmails.add(email);
            }
        }

        if (otherEmails.isEmpty()) {
            saveGroup(groupName, currentUser.getUid(), memberUids, emailsList);
            return;
        }

        // Query registered users for each email
        List<com.google.android.gms.tasks.Task<QuerySnapshot>> tasks = new ArrayList<>();
        for (String email : otherEmails) {
            tasks.add(db.collection("users").whereEqualTo("email", email).get());
        }

        Tasks.whenAllSuccess(tasks).addOnSuccessListener(results -> {
            for (int i = 0; i < otherEmails.size(); i++) {
                String email = otherEmails.get(i);
                boolean matched = false;
                if (i < results.size()) {
                    QuerySnapshot qs = (QuerySnapshot) results.get(i);
                    if (qs != null && !qs.isEmpty()) {
                        User user = qs.getDocuments().get(0).toObject(User.class);
                        if (user != null && user.getUid() != null) {
                            memberUids.add(user.getUid());
                            matched = true;
                        }
                    }
                }
                // If the friend has not registered an account yet, add an email identifier so they are included!
                if (!matched) {
                    memberUids.add("email:" + email);
                }
            }
            saveGroup(groupName, currentUser.getUid(), memberUids, emailsList);
        }).addOnFailureListener(e -> {
            // Even if query fails, include all members using email identifiers
            for (String email : otherEmails) {
                memberUids.add("email:" + email);
            }
            saveGroup(groupName, currentUser.getUid(), memberUids, emailsList);
        });
    }

    private void saveGroup(String name, String creatorUid, List<String> memberUids, List<String> emails) {
        DocumentReference newDoc = db.collection("groups").document();
        Group group = new Group(newDoc.getId(), name, creatorUid, memberUids, emails);

        newDoc.set(group)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(CreateGroupActivity.this, "Group created with " + memberUids.size() + " members!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(CreateGroupActivity.this, "Failed to create group: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSubmitGroup.setEnabled(!isLoading);
        btnAddMember.setEnabled(!isLoading);
        etGroupName.setEnabled(!isLoading);
        etMemberEmail.setEnabled(!isLoading);
    }
}
