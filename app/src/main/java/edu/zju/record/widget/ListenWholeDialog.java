package edu.zju.record.widget;

import android.app.Activity;
import android.view.View;

import edu.zju.record.R;
import edu.zju.record.listener.DialogClickListener;

public class ListenWholeDialog extends BaseDialog {
    private DialogClickListener clickListener;

    public ListenWholeDialog(Activity activity, DialogClickListener dialogClickListener) {
        super(activity);
        this.clickListener = dialogClickListener;
        initView();
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_listen_whole;
    }

    void initView() {
        View llPause = findViewById(R.id.ll_pause);
        View llStop = findViewById(R.id.ll_stop);
        View llSave = findViewById(R.id.ll_save);
        View llShare = findViewById(R.id.ll_share);
        if (clickListener != null) {
            llPause.setOnClickListener(e -> clickListener.onClickBtn(0));
            llStop.setOnClickListener(e -> clickListener.onClickBtn(1));
            llSave.setOnClickListener(e -> clickListener.onClickBtn(2));
            llShare.setOnClickListener(e -> clickListener.onClickBtn(3));
        }
    }

}
