package edu.zju.record.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.zju.record.R;
import edu.zju.record.holder.CommandHolder;

public class CommandAdapter extends RecyclerView.Adapter<CommandHolder> {
    private List<String> list;
    private List<String> infoList;
    private Context context;
    private View.OnClickListener mClick;

    public CommandAdapter(Context context, List<String> list, List<String> infoList) {
        this.context = context;
        this.list = list;
        this.infoList = infoList;
        mClick = new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        };
    }

    @Override
    public CommandHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View root = LayoutInflater.from(context).inflate(R.layout.item_command, parent, false);
        return new CommandHolder(root);
    }

    @Override
    public void onBindViewHolder(final CommandHolder holder, int position) {
        holder.tvOrder.setText((position + 1) + "");
        holder.tvTitle.setText(list.get(position));
        holder.tvInfo.setText(infoList.get(position));
        holder.itemView.setOnClickListener(mClick);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
