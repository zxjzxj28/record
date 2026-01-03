package edu.zju.record.holder;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import edu.zju.record.R;

public class FileHolder extends RecyclerView.ViewHolder {
    public TextView tvOrder;
    public TextView tvTitle;
    public TextView tvProgress;

    public FileHolder(View itemView) {
        super(itemView);
        tvOrder = itemView.findViewById(R.id.tv_order);
        tvTitle = itemView.findViewById(R.id.tv_title);
        tvProgress = itemView.findViewById(R.id.tv_progress);
    }
}
