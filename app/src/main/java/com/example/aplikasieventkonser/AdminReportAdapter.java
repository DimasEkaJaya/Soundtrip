package com.example.aplikasieventkonser;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminReportAdapter extends RecyclerView.Adapter<AdminReportAdapter.ViewHolder> {

    private final Context context;
    private final List<AdminReportModel> dataList;

    public AdminReportAdapter(Context context) {
        this.context  = context;
        this.dataList = new ArrayList<>();
    }

    public void setData(List<AdminReportModel> newData) {
        dataList.clear();
        if (newData != null) {
            dataList.addAll(newData);
        }
        notifyDataSetChanged();
    }

    public List<AdminReportModel> getData() {
        return new ArrayList<>(dataList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_admin_report, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdminReportModel item = dataList.get(position);

        holder.tvNumber.setText(String.valueOf(position + 1));
        holder.tvInvoice.setText(item.getInvoiceNumber());
        holder.tvFullname.setText(item.getFullname());
        holder.tvEmail.setText(item.getEmail());
        holder.tvEventTitle.setText(item.getEventTitle());
        holder.tvCreatedAt.setText(item.getCreatedAt());
        holder.tvQuantity.setText(String.valueOf(item.getQuantity()));
        
        String status = item.getStatus().toUpperCase(Locale.ROOT);
        boolean isCancelled = status.contains("CANCEL") || status.contains("BATAL") || status.equals("INACTIVE") || status.equals("0");

        if (isCancelled) {
            holder.tvStatus.setText("DIBATALKAN");
            holder.tvStatus.setTextColor(Color.parseColor("#E74C3C"));
            // Memberikan efek coret pada harga jika dibatalkan
            holder.tvTotalPrice.setText(formatRupiah(item.getTotalPrice()));
            holder.tvTotalPrice.setPaintFlags(holder.tvTotalPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTotalPrice.setTextColor(Color.GRAY);
        } else {
            holder.tvStatus.setText(item.getStatus());
            holder.tvTotalPrice.setPaintFlags(holder.tvTotalPrice.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.tvTotalPrice.setTextColor(Color.parseColor("#2C3E50"));
            
            if (status.equals("ACTIVE") || status.equals("SUCCESS") || status.equals("PAID")) {
                holder.tvStatus.setTextColor(Color.parseColor("#27AE60"));
            } else if (status.equals("PENDING")) {
                holder.tvStatus.setTextColor(Color.parseColor("#F39C12"));
            } else {
                holder.tvStatus.setTextColor(Color.parseColor("#7F8C8D"));
            }
        }

        if (position % 2 == 0) {
            holder.itemView.setBackgroundColor(Color.parseColor("#FFFFFF"));
        } else {
            holder.itemView.setBackgroundColor(Color.parseColor("#F8F9FA"));
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, AdminReportDetailActivity.class);
            intent.putExtra("INVOICE", item.getInvoiceNumber());
            intent.putExtra("STATUS", item.getStatus());
            intent.putExtra("CUSTOMER", item.getFullname());
            intent.putExtra("EMAIL", item.getEmail());
            intent.putExtra("USER_ID", item.getUserId());
            intent.putExtra("EVENT", item.getEventTitle());
            intent.putExtra("TICKET_CODE", item.getTicketCode());
            intent.putExtra("DATE", item.getCreatedAt());
            intent.putExtra("QTY", item.getQuantity());
            intent.putExtra("TOTAL", (long) item.getTotalPrice());
            intent.putExtra("REFUND", (long) item.getRefundAmount());
            intent.putExtra("CANCEL_DATE", item.getCancelledAt());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvInvoice, tvFullname, tvEmail, tvEventTitle, tvCreatedAt, tvQuantity, tvTotalPrice, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber     = itemView.findViewById(R.id.tv_number);
            tvInvoice    = itemView.findViewById(R.id.tv_invoice);
            tvFullname   = itemView.findViewById(R.id.tv_fullname);
            tvEmail      = itemView.findViewById(R.id.tv_email);
            tvEventTitle = itemView.findViewById(R.id.tv_event_title);
            tvCreatedAt  = itemView.findViewById(R.id.tv_created_at);
            tvQuantity   = itemView.findViewById(R.id.tv_quantity);
            tvTotalPrice = itemView.findViewById(R.id.tv_total_price);
            tvStatus     = itemView.findViewById(R.id.tv_status);
        }
    }

    private String formatRupiah(double amount) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("id", "ID"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat formatter = new DecimalFormat("Rp #,###", symbols);
        return formatter.format(amount);
    }
}
