package com.example.sipanela;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private final Context context;
    private final List<NotificationItem> notificationList;

    public NotificationAdapter(Context context, List<NotificationItem> notificationList) {
        this.context = context;
        this.notificationList = notificationList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationItem item = notificationList.get(position);

        holder.tvTicketId.setText(item.getTicketId());
        holder.tvStatusBadge.setText(item.getStatusBadgeText());
        holder.tvStatusBadge.setBackgroundResource(item.getStatusBadgeBgDrawableRes());
        holder.tvStatusBadge.setTextColor(item.getStatusBadgeTextColor());
        holder.tvTimestamp.setText(item.getTimestamp());
        holder.viewUnreadDot.setVisibility(item.isUnread() ? View.VISIBLE : View.GONE);
        holder.tvTitle.setText(item.getTitle());
        holder.tvDescription.setText(item.getDescription());
    }

    @Override
    public int getItemCount() {
        return notificationList != null ? notificationList.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTicketId, tvStatusBadge, tvTimestamp, tvTitle, tvDescription;
        View viewUnreadDot;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTicketId = itemView.findViewById(R.id.tvTicketId);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
            tvTitle = itemView.findViewById(R.id.tvNotificationTitle);
            tvDescription = itemView.findViewById(R.id.tvNotificationDesc);
            viewUnreadDot = itemView.findViewById(R.id.viewUnreadDot);
        }
    }
}
