package com.example.splitease.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitease.R;
import com.example.splitease.models.Expense;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ExpenseViewHolder> {

    public interface OnExpenseActionListener {
        void onDeleteExpense(Expense expense);
    }

    private List<Expense> expenseList = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
    private final OnExpenseActionListener listener;

    public ExpenseAdapter(OnExpenseActionListener listener) {
        this.listener = listener;
    }

    public void setExpenses(List<Expense> expenses) {
        this.expenseList = expenses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ExpenseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ExpenseViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExpenseViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.bind(expense, dateFormat, listener);
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    static class ExpenseViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvExpenseTitle;
        private final TextView tvCategoryBadge;
        private final ImageView ivCategoryIcon;
        private final TextView tvExpensePaidBy;
        private final TextView tvExpenseSplitInfo;
        private final TextView tvExpenseAmount;
        private final ImageButton btnDeleteExpense;

        public ExpenseViewHolder(@NonNull View itemView) {
            super(itemView);
            tvExpenseTitle = itemView.findViewById(R.id.tvExpenseTitle);
            tvCategoryBadge = itemView.findViewById(R.id.tvCategoryBadge);
            ivCategoryIcon = itemView.findViewById(R.id.ivCategoryIcon);
            tvExpensePaidBy = itemView.findViewById(R.id.tvExpensePaidBy);
            tvExpenseSplitInfo = itemView.findViewById(R.id.tvExpenseSplitInfo);
            tvExpenseAmount = itemView.findViewById(R.id.tvExpenseAmount);
            btnDeleteExpense = itemView.findViewById(R.id.btnDeleteExpense);
        }

        public void bind(Expense expense, SimpleDateFormat dateFormat, OnExpenseActionListener listener) {
            tvExpenseTitle.setText(expense.getTitle());
            String payer = expense.getPaidByName() != null ? expense.getPaidByName() : "Someone";
            tvExpensePaidBy.setText("Paid by " + payer);

            // Category badge & icon
            String cat = expense.getCategory() != null ? expense.getCategory() : "Food";
            tvCategoryBadge.setText(cat);

            switch (cat) {
                case "Travel":
                    ivCategoryIcon.setImageResource(R.drawable.ic_travel);
                    break;
                case "Stay":
                    ivCategoryIcon.setImageResource(R.drawable.ic_hotel);
                    break;
                case "Entertainment":
                    ivCategoryIcon.setImageResource(R.drawable.ic_entertainment);
                    break;
                case "Shopping":
                    ivCategoryIcon.setImageResource(R.drawable.ic_shopping);
                    break;
                default:
                    ivCategoryIcon.setImageResource(R.drawable.ic_food);
                    break;
            }

            int splitCount = expense.getSplitMembers() != null ? expense.getSplitMembers().size() : 0;
            String splitTypeStr = "EXACT".equalsIgnoreCase(expense.getSplitType()) ? " • Exact" : " • Equal";
            String dateStr = expense.getTimestamp() != null ? " • " + dateFormat.format(expense.getTimestamp()) : "";
            tvExpenseSplitInfo.setText(splitCount + " members" + splitTypeStr + dateStr);

            tvExpenseAmount.setText(String.format(Locale.getDefault(), "₹%.2f", expense.getAmount()));

            btnDeleteExpense.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteExpense(expense);
                }
            });
        }
    }
}
