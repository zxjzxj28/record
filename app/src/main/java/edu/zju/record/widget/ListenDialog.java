package edu.zju.record.widget;

import android.app.Activity;
import android.view.View;

import edu.zju.record.R;
import edu.zju.record.listener.DialogClickListener;

public class ListenDialog extends BaseDialog {
    private DialogClickListener clickListener;

    public ListenDialog(Activity activity, DialogClickListener dialogClickListener) {
        super(activity);
        this.clickListener = dialogClickListener;
        initView();
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_listen;
    }

    void initView() {
        View llPause = findViewById(R.id.ll_pause);
        View llStop = findViewById(R.id.ll_stop);
        if (clickListener != null) {
            llPause.setOnClickListener(e -> clickListener.onClickBtn(0));
            llStop.setOnClickListener(e -> clickListener.onClickBtn(1));
        }
    }

}
