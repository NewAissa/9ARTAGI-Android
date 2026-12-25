package com.ftf.artagi.view;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ftf.artagi.R;
import com.ftf.artagi.model.User;

import java.util.ArrayList;
import java.util.List;

public class SupporterAdapter
        extends RecyclerView.Adapter<SupporterAdapter.SupporterViewHolder> {

    public interface OnSupporterClickListener {
        void onSupporterClick(User supporter);
    }

    private final List<User> supporters = new ArrayList<>();
    private final OnSupporterClickListener listener;

    public SupporterAdapter(List<User> supporters,
                            OnSupporterClickListener listener) {
        this.listener = listener;
        if (supporters != null) {
            this.supporters.addAll(supporters);
        }
    }

    @NonNull
    @Override
    public SupporterViewHolder onCreateViewHolder(@NonNull ViewGroup parent,
                                                  int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_supporter, parent, false);
        return new SupporterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SupporterViewHolder holder,
                                 int position) {
        User supporter = supporters.get(position);

        String name = supporter.getFullName() == null
                ? "Unknown supporter"
                : supporter.getFullName();

        holder.tvName.setText(name);
        holder.tvEmail.setText(supporter.getEmail());

        String phone = supporter.getPhone();
        holder.tvPhone.setText(phone == null || phone.trim().isEmpty()
                ? "No phone number"
                : phone);

        holder.tvInitials.setText(getInitials(name));

        boolean active = supporter.isActive();

        holder.tvStatus.setText(active ? "ACTIVE" : "INACTIVE");
        holder.tvStatus.setTextColor(active
                ? ContextCompat.getColor(holder.itemView.getContext(), R.color.white)
                : 0x99171311);

        GradientDrawable statusBackground = new GradientDrawable();
        statusBackground.setCornerRadius(30f);
        statusBackground.setColor(active
                ? ContextCompat.getColor(holder.itemView.getContext(), R.color.red)
                : 0x1F171311);
        holder.tvStatus.setBackground(statusBackground);

        holder.itemView.setOnClickListener(v -> openProfile(supporter));
        holder.btnView.setOnClickListener(v -> openProfile(supporter));
    }

    private void openProfile(User supporter) {
        if (listener != null) {
            listener.onSupporterClick(supporter);
        }
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "?";
        }

        String[] parts = name.trim().split("\\s+");

        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }

        return (parts[0].substring(0, 1)
                + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    public void setSupporters(List<User> newSupporters) {
        supporters.clear();
        if (newSupporters != null) {
            supporters.addAll(newSupporters);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return supporters.size();
    }

    static class SupporterViewHolder extends RecyclerView.ViewHolder {

        final TextView tvInitials;
        final TextView tvName;
        final TextView tvEmail;
        final TextView tvPhone;
        final TextView tvStatus;
        final ImageView btnView;

        SupporterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvInitials = itemView.findViewById(R.id.tvSupporterInitials);
            tvName = itemView.findViewById(R.id.tvSupporterName);
            tvEmail = itemView.findViewById(R.id.tvSupporterEmail);
            tvPhone = itemView.findViewById(R.id.tvSupporterPhone);
            tvStatus = itemView.findViewById(R.id.tvSupporterStatus);
            btnView = itemView.findViewById(R.id.btnViewSupporter);
        }
    }
}