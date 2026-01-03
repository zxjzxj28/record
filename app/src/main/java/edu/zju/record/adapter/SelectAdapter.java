package edu.zju.record.adapter;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.holder.SelectHolder;
import edu.zju.record.listener.ItemClickListener;

public class SelectAdapter extends RecyclerView.Adapter<SelectHolder> {
    private List<RecordBean> list;
    private Context context;
    private ItemClickListener clickListener;
    private int checkedItem = 0;
    private Drawable drawableChecked;
    private Drawable drawableUnChecked;

    @SuppressLint("UseCompatLoadingForDrawables")
    public SelectAdapter(Context context, List<RecordBean> list, ItemClickListener clickListener) {
        this.context = context;
        this.list = list;
        this.clickListener = clickListener;
        drawableChecked = context.getDrawable(R.mipmap.radio_on);
        drawableChecked.setBounds(0, 0, drawableChecked.getIntrinsicWidth(), drawableChecked.getIntrinsicHeight());
        drawableUnChecked = context.getDrawable(R.mipmap.radio_off);
        drawableUnChecked.setBounds(0, 0, drawableUnChecked.getIntrinsicWidth(), drawableUnChecked.getIntrinsicHeight());
    }

    @Override
    public SelectHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View root = LayoutInflater.from(context).inflate(R.layout.item_select, parent, false);
        return new SelectHolder(root);
    }

    public void setCheckedItem(int index) {
        if (checkedItem != index && list != null && checkedItem < list.size()) {
            checkedItem = index;
            notifyDataSetChanged();
        }
    }

    @Override
    public void onBindViewHolder(final SelectHolder holder, int position) {
        RecordBean bean = list.get(position);
        holder.tvOrder.setText((position + 1) + "");
        holder.rbBtn.setText("候选" + (position + 1));
//        holder.rbBtn.setText(bean.name);
        holder.rbBtn.setCompoundDrawables(null, null, checkedItem == position ? drawableChecked : drawableUnChecked, null);
        if (clickListener != null) {
            holder.itemView.setOnClickListener(v -> {
                int index = holder.getAdapterPosition();
                clickListener.onClick(index);
            });
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
