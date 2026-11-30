package com.example.splitease.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.splitease.R;
import com.example.splitease.models.Group;

import java.util.ArrayList;
import java.util.List;

public class GroupAdapter extends RecyclerView.Adapter<GroupAdapter.GroupViewHolder> {

    public interface OnGroupClickListener {
        void onGroupClick(Group group);
    }

    private List<Group> groupList = new ArrayList<>();
    private final OnGroupClickListener listener;

    public GroupAdapter(OnGroupClickListener listener) {
        this.listener = listener;
    }

    public void setGroups(List<Group> groups) {
        this.groupList = groups;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_group, parent, false);
        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        Group group = groupList.get(position);
        holder.bind(group, listener);
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    static class GroupViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvGroupInitial;
        private final TextView tvGroupName;
        private final TextView tvMemberCount;

        public GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGroupInitial = itemView.findViewById(R.id.tvGroupInitial);
            tvGroupName = itemView.findViewById(R.id.tvGroupName);
            tvMemberCount = itemView.findViewById(R.id.tvMemberCount);
        }

        public void bind(Group group, OnGroupClickListener listener) {
            tvGroupName.setText(group.getName());
            if (group.getName() != null && !group.getName().isEmpty()) {
                tvGroupInitial.setText(group.getName().substring(0, 1).toUpperCase());
            } else {
                tvGroupInitial.setText("G");
            }

            int count = group.getMembers() != null ? group.getMembers().size() : 0;
            tvMemberCount.setText(count + (count == 1 ? " member" : " members"));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onGroupClick(group);
                }
            });
        }
    }
}
