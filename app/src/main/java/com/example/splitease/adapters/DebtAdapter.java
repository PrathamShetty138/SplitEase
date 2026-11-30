package com.example.splitease.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitease.R;
import com.example.splitease.utils.DebtSimplifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DebtAdapter extends RecyclerView.Adapter<DebtAdapter.DebtViewHolder> {

    public interface OnSettleClickListener {
        void onSettleClick(DebtSimplifier.Transaction transaction);
    }

    private List<DebtSimplifier.Transaction> debtList = new ArrayList<>();
    private final OnSettleClickListener listener;

    public DebtAdapter(OnSettleClickListener listener) {
        this.listener = listener;
    }

    public void setDebts(List<DebtSimplifier.Transaction> debts) {
        this.debtList = debts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DebtViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_debt, parent, false);
        return new DebtViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DebtViewHolder holder, int position) {
        DebtSimplifier.Transaction transaction = debtList.get(position);
        holder.bind(transaction, listener);
    }

    @Override
    public int getItemCount() {
        return debtList.size();
    }

    static class DebtViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvDebtDescription;
        private final TextView tvDebtAmount;
        private final Button btnSettleUp;

        public DebtViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDebtDescription = itemView.findViewById(R.id.tvDebtDescription);
            tvDebtAmount = itemView.findViewById(R.id.tvDebtAmount);
            btnSettleUp = itemView.findViewById(R.id.btnSettleUp);
        }

        public void bind(DebtSimplifier.Transaction tx, OnSettleClickListener listener) {
            tvDebtDescription.setText(tx.getDisplayText());
            tvDebtAmount.setText(String.format(Locale.getDefault(), "₹%.2f", tx.amount));

            btnSettleUp.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onSettleClick(tx);
                }
            });
        }
    }
}
