package edu.zju.record.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.holder.FileHolder;
import edu.zju.record.holder.FooterHolder;
import edu.zju.record.listener.ItemClickListener;
import edu.zju.record.util.StringUtil;

public class FileAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<FileViewBean> list;
    private Context context;
    private ItemClickListener clickListener;
    private static final int VIEW_TYPE_NORMAL = 0;
    private static final int VIEW_TYPE_FOOTER = -1;

    public static final int STATE_HIDE = 1;
    public static final int STATE_LOADING = 2;

    private int mState;

    public FileAdapter(Context context, List<FileViewBean> list, ItemClickListener clickListener) {
        this.context = context;
        this.list = list;
        this.clickListener = clickListener;
        mState = STATE_HIDE;
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_FOOTER) {
            View root = LayoutInflater.from(context).inflate(R.layout.item_footer, parent, false);
            return new FooterHolder(root);
        } else {
            View root = LayoutInflater.from(context).inflate(R.layout.item_file, parent, false);
            return new FileHolder(root);
        }
    }

    @Override
    public void onBindViewHolder(final RecyclerView.ViewHolder holder, int position) {
        if (holder.getItemViewType() == VIEW_TYPE_FOOTER) {
            FooterHolder fvh = (FooterHolder) holder;
            fvh.itemView.setVisibility(View.VISIBLE);
            switch (mState) {
                case STATE_LOADING:
                    fvh.tvFooter.setText(context.getResources().getString(R.string.state_loading));
                    fvh.pbFooter.setVisibility(View.VISIBLE);
                    break;
                case STATE_HIDE:
                    fvh.itemView.setVisibility(View.GONE);
                    break;
            }
        } else {
            FileHolder fvh = (FileHolder) holder;
            FileViewBean bean = list.get(position);
            fvh.tvOrder.setText((position + 1) + "");
            fvh.tvTitle.setText(bean.title);
            fvh.tvProgress.setText(StringUtil.getProgressString(context, bean.num, bean.total));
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
        return list.size() + 1;
    }

    @Override
    public int getItemViewType(int position) {
        if (position + 1 == getItemCount()) {
            return VIEW_TYPE_FOOTER;
        } else {
            return VIEW_TYPE_NORMAL;
        }
    }

    public void setState(int state) {
        if (this.mState != state) {
            this.mState = state;
            updateItem(getItemCount() - 1);
        }
    }

    public void updateItem(int position) {
        if (getItemCount() > position) {
            notifyItemChanged(position);
        }
    }
}
