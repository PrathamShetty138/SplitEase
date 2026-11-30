package com.example.splitease.adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitease.R;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class MemberCheckboxAdapter extends RecyclerView.Adapter<MemberCheckboxAdapter.MemberViewHolder> {

    public static class MemberItem {
        public String uid;
        public String name;

        public MemberItem(String uid, String name) {
            this.uid = uid;
            this.name = name;
        }
    }

    private List<MemberItem> members = new ArrayList<>();
    private final Set<String> selectedUids = new HashSet<>();
    private final Map<String, Double> exactAmounts = new HashMap<>();
    private boolean isExactMode = false;

    public void setMembers(List<MemberItem> members) {
        this.members = members;
        selectedUids.clear();
        exactAmounts.clear();
        for (MemberItem m : members) {
            selectedUids.add(m.uid);
            exactAmounts.put(m.uid, 0.0);
        }
        notifyDataSetChanged();
    }

    public void setExactMode(boolean exact) {
        this.isExactMode = exact;
        notifyDataSetChanged();
    }

    public boolean isExactMode() {
        return isExactMode;
    }

    public void selectAll(boolean select) {
        selectedUids.clear();
        if (select) {
            for (MemberItem m : members) {
                selectedUids.add(m.uid);
            }
        }
        notifyDataSetChanged();
    }

    public List<String> getSelectedUids() {
        return new ArrayList<>(selectedUids);
    }

    public Map<String, Double> getExactAmounts() {
        Map<String, Double> result = new HashMap<>();
        for (String uid : selectedUids) {
            result.put(uid, exactAmounts.getOrDefault(uid, 0.0));
        }
        return result;
    }

    public double getTotalExactAmount() {
        double sum = 0.0;
        for (String uid : selectedUids) {
            sum += exactAmounts.getOrDefault(uid, 0.0);
        }
        return sum;
    }

    @NonNull
    @Override
    public MemberViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_member_checkbox, parent, false);
        return new MemberViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MemberViewHolder holder, int position) {
        MemberItem item = members.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return members.size();
    }

    class MemberViewHolder extends RecyclerView.ViewHolder {
        private final CheckBox cbMember;
        private final TextView tvMemberName;
        private final EditText etExactAmount;

        public MemberViewHolder(@NonNull View itemView) {
            super(itemView);
            cbMember = itemView.findViewById(R.id.cbMember);
            tvMemberName = itemView.findViewById(R.id.tvMemberName);
            etExactAmount = itemView.findViewById(R.id.etExactAmount);
        }

        public void bind(MemberItem item) {
            tvMemberName.setText(item.name);
            cbMember.setOnCheckedChangeListener(null);
            cbMember.setChecked(selectedUids.contains(item.uid));

            etExactAmount.setVisibility(isExactMode ? View.VISIBLE : View.GONE);
            if (isExactMode) {
                Double amt = exactAmounts.get(item.uid);
                etExactAmount.setText(amt != null && amt > 0 ? String.valueOf(amt) : "");
            }

            cbMember.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    selectedUids.add(item.uid);
                } else {
                    selectedUids.remove(item.uid);
                }
            });

            etExactAmount.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    String val = s.toString().trim();
                    try {
                        double amt = val.isEmpty() ? 0.0 : Double.parseDouble(val);
                        exactAmounts.put(item.uid, amt);
                    } catch (NumberFormatException ignored) {}
                }
            });

            itemView.setOnClickListener(v -> cbMember.toggle());
        }
    }
}
