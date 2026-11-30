package com.example.splitease.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitease.R;
import com.example.splitease.adapters.MemberCheckboxAdapter;
import com.example.splitease.models.Expense;
import com.example.splitease.models.Group;
import com.example.splitease.models.User;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddExpenseActivity extends AppCompatActivity {

    private Group group;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private Toolbar toolbar;
    private TextInputEditText etExpenseTitle, etExpenseAmount;
    private Spinner spinnerCategory, spinnerPaidBy;
    private RadioGroup rgSplitType;
    private RadioButton rbEqual, rbExact;
    private TextView tvSplitHeader;
    private CheckBox cbSelectAll;
    private RecyclerView rvSplitMembers;
    private MaterialButton btnSaveExpense;
    private ProgressBar progressBar;

    private MemberCheckboxAdapter memberAdapter;
    private final List<MemberCheckboxAdapter.MemberItem> memberList = new ArrayList<>();
    private final List<String> spinnerNames = new ArrayList<>();
    private final List<String> categories = Arrays.asList("Food", "Travel", "Stay", "Entertainment", "Shopping", "Other");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        group = (Group) getIntent().getSerializableExtra("group");
        if (group == null) {
            Toast.makeText(this, "Group details missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupRecyclerView();
        loadGroupMembers();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        etExpenseTitle = findViewById(R.id.etExpenseTitle);
        etExpenseAmount = findViewById(R.id.etExpenseAmount);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerPaidBy = findViewById(R.id.spinnerPaidBy);
        rgSplitType = findViewById(R.id.rgSplitType);
        rbEqual = findViewById(R.id.rbEqual);
        rbExact = findViewById(R.id.rbExact);
        tvSplitHeader = findViewById(R.id.tvSplitHeader);
        cbSelectAll = findViewById(R.id.cbSelectAll);
        rvSplitMembers = findViewById(R.id.rvSplitMembers);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);
        progressBar = findViewById(R.id.progressBar);

        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(catAdapter);

        rgSplitType.setOnCheckedChangeListener((group1, checkedId) -> {
            boolean isExact = checkedId == R.id.rbExact;
            memberAdapter.setExactMode(isExact);
            cbSelectAll.setVisibility(isExact ? View.GONE : View.VISIBLE);
            tvSplitHeader.setText(isExact ? "Enter exact amount for each member:" : "Split equally between:");
        });

        cbSelectAll.setOnCheckedChangeListener((buttonView, isChecked) -> {
            memberAdapter.selectAll(isChecked);
        });

        btnSaveExpense.setOnClickListener(v -> saveExpense());
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        rvSplitMembers.setLayoutManager(new LinearLayoutManager(this));
        memberAdapter = new MemberCheckboxAdapter();
        rvSplitMembers.setAdapter(memberAdapter);
    }

    private String formatNameFromEmail(String email) {
        if (email == null) return "Member";
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String name = email.substring(0, atIndex);
            return name.substring(0, 1).toUpperCase() + name.substring(1);
        }
        return email;
    }

    private void loadGroupMembers() {
        setLoading(true);

        if (group.getMembers() == null || group.getMembers().isEmpty()) {
            setLoading(false);
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        List<String> members = group.getMembers();
        List<com.google.android.gms.tasks.Task<DocumentSnapshot>> tasks = new ArrayList<>();
        List<String> uidsToQuery = new ArrayList<>();

        for (String uid : members) {
            if (!uid.startsWith("email:")) {
                tasks.add(db.collection("users").document(uid).get());
                uidsToQuery.add(uid);
            }
        }

        Tasks.whenAllComplete(tasks).addOnCompleteListener(task -> {
            setLoading(false);
            memberList.clear();
            spinnerNames.clear();

            int currentPayerIndex = 0;

            for (int i = 0; i < members.size(); i++) {
                String uid = members.get(i);
                String name;

                if (uid.startsWith("email:")) {
                    name = formatNameFromEmail(uid.substring(6));
                } else if (currentUser != null && uid.equals(currentUser.getUid())) {
                    name = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "You";
                    currentPayerIndex = i;
                } else {
                    name = "Member " + (i + 1);
                    int queryIndex = uidsToQuery.indexOf(uid);
                    if (queryIndex >= 0 && queryIndex < tasks.size()) {
                        com.google.android.gms.tasks.Task<DocumentSnapshot> t = tasks.get(queryIndex);
                        if (t.isSuccessful() && t.getResult() != null && t.getResult().exists()) {
                            User u = t.getResult().toObject(User.class);
                            if (u != null && u.getName() != null) {
                                name = u.getName();
                            }
                        }
                    }
                }

                memberList.add(new MemberCheckboxAdapter.MemberItem(uid, name));
                spinnerNames.add(name);
            }

            ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                    AddExpenseActivity.this,
                    android.R.layout.simple_spinner_dropdown_item,
                    spinnerNames
            );
            spinnerPaidBy.setAdapter(spinnerAdapter);
            if (currentPayerIndex < spinnerNames.size()) {
                spinnerPaidBy.setSelection(currentPayerIndex);
            }

            memberAdapter.setMembers(memberList);
        });
    }

    private void saveExpense() {
        String title = etExpenseTitle.getText() != null ? etExpenseTitle.getText().toString().trim() : "";
        String amountStr = etExpenseAmount.getText() != null ? etExpenseAmount.getText().toString().trim() : "";

        if (TextUtils.isEmpty(title)) {
            etExpenseTitle.setError("Enter expense title");
            etExpenseTitle.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(amountStr)) {
            etExpenseAmount.setError("Enter amount");
            etExpenseAmount.requestFocus();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            etExpenseAmount.setError("Enter a valid positive amount");
            etExpenseAmount.requestFocus();
            return;
        }

        List<String> selectedUids = memberAdapter.getSelectedUids();
        if (selectedUids.isEmpty()) {
            Toast.makeText(this, "Please select at least one person to split with", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean isExact = rbExact.isChecked();
        Map<String, Double> exactSplits = new HashMap<>();

        if (isExact) {
            exactSplits = memberAdapter.getExactAmounts();
            double sumExact = 0.0;
            for (Double d : exactSplits.values()) {
                sumExact += d;
            }
            if (Math.abs(sumExact - amount) > 0.01) {
                Toast.makeText(this, String.format("Exact amounts sum (₹%.2f) must equal total amount (₹%.2f)", sumExact, amount), Toast.LENGTH_LONG).show();
                return;
            }
        }

        int payerPos = spinnerPaidBy.getSelectedItemPosition();
        if (payerPos < 0 || payerPos >= memberList.size()) {
            Toast.makeText(this, "Select who paid", Toast.LENGTH_SHORT).show();
            return;
        }

        String paidByUid = memberList.get(payerPos).uid;
        String paidByName = memberList.get(payerPos).name;
        String category = spinnerCategory.getSelectedItem() != null ? spinnerCategory.getSelectedItem().toString() : "Food";
        String splitType = isExact ? "EXACT" : "EQUAL";

        setLoading(true);

        DocumentReference docRef = db.collection("groups").document(group.getGroupId())
                .collection("expenses").document();

        Expense expense = new Expense(
                docRef.getId(),
                title,
                amount,
                paidByUid,
                paidByName,
                selectedUids,
                category,
                splitType,
                exactSplits
        );

        docRef.set(expense)
                .addOnSuccessListener(aVoid -> {
                    setLoading(false);
                    Toast.makeText(AddExpenseActivity.this, "Expense added successfully!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(AddExpenseActivity.this, "Failed to save expense: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void setLoading(boolean isLoading) {
        progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        btnSaveExpense.setEnabled(!isLoading);
        etExpenseTitle.setEnabled(!isLoading);
        etExpenseAmount.setEnabled(!isLoading);
        spinnerCategory.setEnabled(!isLoading);
        spinnerPaidBy.setEnabled(!isLoading);
    }
}
