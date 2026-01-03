package edu.zju.record.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.WordBean;
import edu.zju.record.holder.FileHolder;
import edu.zju.record.listener.ItemClickListener;
import edu.zju.record.util.StringUtil;

public class WordAdapter extends RecyclerView.Adapter<FileHolder> {
    private List<WordBean> list;
    private Context context;
    private ItemClickListener clickListener;
    private int status = 0;

    public WordAdapter(Context context, List<WordBean> list, ItemClickListener clickListener) {
        this.context = context;
        this.list = list;
        this.clickListener = clickListener;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    @Override
    public FileHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View root = LayoutInflater.from(context).inflate(R.layout.item_file, parent, false);
        return new FileHolder(root);
    }

    @Override
    public void onBindViewHolder(final FileHolder holder, int position) {
        WordBean bean = list.get(position);
        holder.tvOrder.setText((position + 1) + "");
        holder.tvTitle.setText(StringUtil.getShowWordTxt(bean.content));
        if (status == 3) {
            holder.tvOrder.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            holder.tvProgress.setVisibility(View.GONE);
            holder.itemView.setOnClickListener(null);
        } else {
            holder.tvOrder.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);
            holder.tvProgress.setVisibility(View.VISIBLE);
            holder.tvProgress.setText(StringUtil.getProgressString(context, bean.status));
            if (clickListener != null) {
                holder.itemView.setOnClickListener(v -> {
                    int index = holder.getAdapterPosition();
                    clickListener.onClick(index);
                });
            }
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
