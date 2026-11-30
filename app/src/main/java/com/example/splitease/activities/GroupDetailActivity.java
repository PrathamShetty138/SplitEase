package com.example.splitease.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitease.R;
import com.example.splitease.adapters.DebtAdapter;
import com.example.splitease.adapters.ExpenseAdapter;
import com.example.splitease.models.Expense;
import com.example.splitease.models.Group;
import com.example.splitease.models.Settlement;
import com.example.splitease.models.User;
import com.example.splitease.utils.DebtSimplifier;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class GroupDetailActivity extends AppCompatActivity {

    private Group group;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    private Toolbar toolbar;
    private TextView tvTotalGroupSpend, tvUserNetBalance, tvTopSpender;
    private TabLayout tabLayout;
    private FrameLayout containerExpenses, containerBalances;
    private RecyclerView rvExpenses, rvDebts;
    private LinearLayout layoutNoExpenses, layoutSettled;
    private ProgressBar progressBar;
    private FloatingActionButton fabAddExpense;

    private ExpenseAdapter expenseAdapter;
    private DebtAdapter debtAdapter;

    private final List<Expense> expenseList = new ArrayList<>();
    private final List<Settlement> settlementList = new ArrayList<>();
    private final Map<String, String> memberNameMap = new HashMap<>();
    private List<DebtSimplifier.Transaction> currentSimplifiedDebts = new ArrayList<>();

    private ListenerRegistration expensesListener;
    private ListenerRegistration settlementsListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_detail);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        group = (Group) getIntent().getSerializableExtra("group");
        if (group == null) {
            Toast.makeText(this, "Group not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupToolbar();
        setupTabs();
        setupRecyclerViews();

        loadMemberNames();
        listenToExpenses();
        listenToSettlements();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        tvTotalGroupSpend = findViewById(R.id.tvTotalGroupSpend);
        tvUserNetBalance = findViewById(R.id.tvUserNetBalance);
        tvTopSpender = findViewById(R.id.tvTopSpender);

        tabLayout = findViewById(R.id.tabLayout);
        containerExpenses = findViewById(R.id.containerExpenses);
        containerBalances = findViewById(R.id.containerBalances);
        rvExpenses = findViewById(R.id.rvExpenses);
        rvDebts = findViewById(R.id.rvDebts);
        layoutNoExpenses = findViewById(R.id.layoutNoExpenses);
        layoutSettled = findViewById(R.id.layoutSettled);
        progressBar = findViewById(R.id.progressBar);
        fabAddExpense = findViewById(R.id.fabAddExpense);

        fabAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(GroupDetailActivity.this, AddExpenseActivity.class);
            intent.putExtra("group", group);
            startActivity(intent);
        });
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(group.getName());
            int count = group.getMembers() != null ? group.getMembers().size() : 0;
            getSupportActionBar().setSubtitle(count + (count == 1 ? " member" : " members"));
        }
        toolbar.setNavigationOnClickListener(v -> finish());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_group_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_share) {
            shareGroupSummary();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void setupTabs() {
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_expenses));
        tabLayout.addTab(tabLayout.newTab().setText(R.string.tab_balances));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    containerExpenses.setVisibility(View.VISIBLE);
                    containerBalances.setVisibility(View.GONE);
                    fabAddExpense.show();
                } else {
                    containerExpenses.setVisibility(View.GONE);
                    containerBalances.setVisibility(View.VISIBLE);
                    fabAddExpense.hide();
                }
            }

            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupRecyclerViews() {
        rvExpenses.setLayoutManager(new LinearLayoutManager(this));
        expenseAdapter = new ExpenseAdapter(this::confirmDeleteExpense);
        rvExpenses.setAdapter(expenseAdapter);

        rvDebts.setLayoutManager(new LinearLayoutManager(this));
        debtAdapter = new DebtAdapter(this::showSettleDialog);
        rvDebts.setAdapter(debtAdapter);
    }

    private void confirmDeleteExpense(Expense expense) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete \"" + expense.getTitle() + "\" (₹" + expense.getAmount() + ")?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.collection("groups").document(group.getGroupId())
                            .collection("expenses").document(expense.getExpenseId())
                            .delete()
                            .addOnSuccessListener(aVoid -> Toast.makeText(GroupDetailActivity.this, "Expense deleted", Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e -> Toast.makeText(GroupDetailActivity.this, "Error deleting: " + e.getMessage(), Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadMemberNames() {
        if (group.getMembers() == null) return;

        FirebaseUser currentUser = mAuth.getCurrentUser();
        for (String uid : group.getMembers()) {
            if (uid.startsWith("email:")) {
                String email = uid.substring(6);
                int atIdx = email.indexOf('@');
                String name = atIdx > 0 ? email.substring(0, atIdx) : email;
                name = name.substring(0, 1).toUpperCase() + name.substring(1);
                memberNameMap.put(uid, name);
                recalculateBalances();
            } else if (currentUser != null && uid.equals(currentUser.getUid())) {
                String name = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "You";
                memberNameMap.put(uid, name);
                recalculateBalances();
            } else {
                db.collection("users").document(uid).get()
                        .addOnSuccessListener(documentSnapshot -> {
                            if (documentSnapshot.exists()) {
                                User user = documentSnapshot.toObject(User.class);
                                if (user != null && user.getName() != null) {
                                    memberNameMap.put(uid, user.getName());
                                    recalculateBalances();
                                }
                            }
                        });
            }
        }
    }

    private void listenToExpenses() {
        expensesListener = db.collection("groups").document(group.getGroupId())
                .collection("expenses")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    progressBar.setVisibility(View.GONE);
                    if (error != null) {
                        return;
                    }

                    expenseList.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Expense expense = doc.toObject(Expense.class);
                            if (expense != null) {
                                expense.setExpenseId(doc.getId());
                                expenseList.add(expense);
                            }
                        }
                    }

                    expenseAdapter.setExpenses(expenseList);
                    layoutNoExpenses.setVisibility(expenseList.isEmpty() ? View.VISIBLE : View.GONE);

                    recalculateBalances();
                });
    }

    private void listenToSettlements() {
        settlementsListener = db.collection("groups").document(group.getGroupId())
                .collection("settlements")
                .orderBy("timestamp", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        return;
                    }

                    settlementList.clear();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Settlement settlement = doc.toObject(Settlement.class);
                            if (settlement != null) {
                                settlement.setSettlementId(doc.getId());
                                settlementList.add(settlement);
                            }
                        }
                    }

                    recalculateBalances();
                });
    }

    private void recalculateBalances() {
        Map<String, Double> balances = new HashMap<>();
        Map<String, Double> totalPaidByPerson = new HashMap<>();
        double totalGroupSpent = 0.0;

        if (group.getMembers() != null) {
            for (String uid : group.getMembers()) {
                balances.put(uid, 0.0);
                totalPaidByPerson.put(uid, 0.0);
            }
        }

        // 1. Process Expenses
        for (Expense expense : expenseList) {
            String payer = expense.getPaidBy();
            double totalAmount = expense.getAmount();
            totalGroupSpent += totalAmount;
            totalPaidByPerson.put(payer, totalPaidByPerson.getOrDefault(payer, 0.0) + totalAmount);

            List<String> splits = expense.getSplitMembers();
            if (splits == null || splits.isEmpty()) continue;

            balances.put(payer, balances.getOrDefault(payer, 0.0) + totalAmount);

            if ("EXACT".equalsIgnoreCase(expense.getSplitType()) && expense.getExactSplits() != null && !expense.getExactSplits().isEmpty()) {
                for (Map.Entry<String, Double> entry : expense.getExactSplits().entrySet()) {
                    String uid = entry.getKey();
                    double share = entry.getValue() != null ? entry.getValue() : 0.0;
                    balances.put(uid, balances.getOrDefault(uid, 0.0) - share);
                }
            } else {
                double perPersonShare = totalAmount / splits.size();
                for (String splitUid : splits) {
                    balances.put(splitUid, balances.getOrDefault(splitUid, 0.0) - perPersonShare);
                }
            }
        }

        // 2. Process Settlements
        for (Settlement settlement : settlementList) {
            String payer = settlement.getFromUser();
            String receiver = settlement.getToUser();
            double amount = settlement.getAmount();

            balances.put(payer, balances.getOrDefault(payer, 0.0) + amount);
            balances.put(receiver, balances.getOrDefault(receiver, 0.0) - amount);
        }

        // 3. Update Summary Header Card
        tvTotalGroupSpend.setText(String.format(Locale.getDefault(), "₹%.2f", totalGroupSpent));

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            double myBalance = balances.getOrDefault(currentUser.getUid(), 0.0);
            myBalance = Math.round(myBalance * 100.0) / 100.0;
            if (myBalance > 0.01) {
                tvUserNetBalance.setText(String.format(Locale.getDefault(), "+₹%.2f", myBalance));
                tvUserNetBalance.setTextColor(ContextCompat.getColor(this, R.color.credit_green));
            } else if (myBalance < -0.01) {
                tvUserNetBalance.setText(String.format(Locale.getDefault(), "-₹%.2f", Math.abs(myBalance)));
                tvUserNetBalance.setTextColor(ContextCompat.getColor(this, R.color.debt_red));
            } else {
                tvUserNetBalance.setText("Settled Up");
                tvUserNetBalance.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            }
        }

        // Top Spender calculation
        String topSpenderUid = null;
        double maxPaid = 0.0;
        for (Map.Entry<String, Double> entry : totalPaidByPerson.entrySet()) {
            if (entry.getValue() > maxPaid) {
                maxPaid = entry.getValue();
                topSpenderUid = entry.getKey();
            }
        }

        if (topSpenderUid != null && maxPaid > 0) {
            String topName = memberNameMap.getOrDefault(topSpenderUid, "Someone");
            tvTopSpender.setText(String.format(Locale.getDefault(), "👑 Top Spender: %s (₹%.2f)", topName, maxPaid));
        } else {
            tvTopSpender.setText("👑 Top Spender: -");
        }

        // 4. Simplify Debts
        currentSimplifiedDebts = DebtSimplifier.simplifyDebts(balances, memberNameMap);
        debtAdapter.setDebts(currentSimplifiedDebts);
        layoutSettled.setVisibility(currentSimplifiedDebts.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showSettleDialog(DebtSimplifier.Transaction tx) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_settle_up, null);
        TextView tvDetails = dialogView.findViewById(R.id.tvDialogDetails);
        TextInputEditText etUpiId = dialogView.findViewById(R.id.etUpiId);
        MaterialButton btnPayViaUpi = dialogView.findViewById(R.id.btnPayViaUpi);

        tvDetails.setText(String.format(Locale.getDefault(), "%s pays %s ₹%.2f", tx.fromUserName, tx.toUserName, tx.amount));

        // Direct UPI payment intent launcher
        btnPayViaUpi.setOnClickListener(v -> {
            String upiId = etUpiId.getText() != null ? etUpiId.getText().toString().trim() : "";
            if (upiId.isEmpty()) {
                upiId = tx.toUserName.replaceAll("\\s+", "").toLowerCase() + "@upi";
            }

            Uri uri = new Uri.Builder()
                    .scheme("upi")
                    .authority("pay")
                    .appendQueryParameter("pa", upiId)
                    .appendQueryParameter("pn", tx.toUserName)
                    .appendQueryParameter("am", String.format(Locale.US, "%.2f", tx.amount))
                    .appendQueryParameter("cu", "INR")
                    .appendQueryParameter("tn", "Settlement for " + group.getName())
                    .build();

            Intent upiIntent = new Intent(Intent.ACTION_VIEW, uri);
            try {
                startActivity(Intent.createChooser(upiIntent, "Pay with UPI"));
            } catch (Exception e) {
                Toast.makeText(GroupDetailActivity.this, "No UPI app found on this device", Toast.LENGTH_SHORT).show();
            }
        });

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.confirm_settlement)
                .setView(dialogView)
                .setPositiveButton(R.string.record_payment, (dialog, which) -> recordSettlementInFirestore(tx))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void recordSettlementInFirestore(DebtSimplifier.Transaction tx) {
        DocumentReference docRef = db.collection("groups").document(group.getGroupId())
                .collection("settlements").document();

        Settlement settlement = new Settlement(
                docRef.getId(),
                tx.fromUser,
                tx.fromUserName,
                tx.toUser,
                tx.toUserName,
                tx.amount
        );

        docRef.set(settlement)
                .addOnSuccessListener(aVoid -> Toast.makeText(GroupDetailActivity.this, "Settlement recorded!", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(GroupDetailActivity.this, "Failed to record settlement: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void shareGroupSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("🏖️ ").append(group.getName()).append(" Expense Summary\n");
        sb.append("💰 Total Group Spend: ").append(tvTotalGroupSpend.getText()).append("\n\n");

        sb.append("📋 Expenses:\n");
        if (expenseList.isEmpty()) {
            sb.append("• No expenses yet.\n");
        } else {
            for (Expense exp : expenseList) {
                sb.append(String.format(Locale.getDefault(), "• %s: ₹%.2f (Paid by %s)\n", exp.getTitle(), exp.getAmount(), exp.getPaidByName()));
            }
        }

        sb.append("\n⚖️ Settlements:\n");
        if (currentSimplifiedDebts.isEmpty()) {
            sb.append("• All settled up! Nobody owes anything.\n");
        } else {
            for (DebtSimplifier.Transaction tx : currentSimplifiedDebts) {
                sb.append(String.format(Locale.getDefault(), "• %s: ₹%.2f\n", tx.getDisplayText(), tx.amount));
            }
        }

        sb.append("\n✨ Tracked effortlessly with SplitEase! 💸");

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, group.getName() + " Expense Report");
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        startActivity(Intent.createChooser(shareIntent, "Share Summary via"));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (expensesListener != null) expensesListener.remove();
        if (settlementsListener != null) settlementsListener.remove();
    }
}
