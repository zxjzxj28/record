package edu.zju.record.holder;

import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import edu.zju.record.R;

public class FooterHolder extends RecyclerView.ViewHolder {

    public ProgressBar pbFooter;
    public TextView tvFooter;

    public FooterHolder(View view) {
        super(view);
        pbFooter = view.findViewById(R.id.pb_footer);
        tvFooter = view.findViewById(R.id.tv_footer);
    }

}
