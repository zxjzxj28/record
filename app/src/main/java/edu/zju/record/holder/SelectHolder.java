package edu.zju.record.holder;

import android.view.View;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import edu.zju.record.R;

public class SelectHolder extends RecyclerView.ViewHolder {
    public TextView tvOrder;
    public TextView rbBtn;

    public SelectHolder(View itemView) {
        super(itemView);
        tvOrder = itemView.findViewById(R.id.tv_order);
        rbBtn = itemView.findViewById(R.id.rb_btn);
    }
}
