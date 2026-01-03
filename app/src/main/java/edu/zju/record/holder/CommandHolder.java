package edu.zju.record.holder;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import edu.zju.record.R;

public class CommandHolder extends RecyclerView.ViewHolder {
    public TextView tvOrder;
    public TextView tvTitle;
    public TextView tvInfo;

    public CommandHolder(View itemView) {
        super(itemView);
        tvOrder = itemView.findViewById(R.id.tv_order);
        tvTitle = itemView.findViewById(R.id.tv_title);
        tvInfo = itemView.findViewById(R.id.tv_info);
    }
}
