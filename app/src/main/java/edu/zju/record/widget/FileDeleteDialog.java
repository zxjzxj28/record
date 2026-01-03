package edu.zju.record.widget;

import android.app.Activity;
import android.widget.TextView;

import edu.zju.record.R;
import edu.zju.record.listener.DialogClickListener;

public class FileDeleteDialog extends BaseDialog {
    private DialogClickListener clickListener;

    public FileDeleteDialog(Activity activity, DialogClickListener dialogClickListener) {
        super(activity);
        this.clickListener = dialogClickListener;
        initView();
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_file_delete;
    }

    void initView() {
        TextView tvCancel = findViewById(R.id.tv_cancel);
        TextView tvSubmit = findViewById(R.id.tv_submit);
        if (clickListener != null) {
            tvCancel.setOnClickListener(e -> clickListener.onClickBtn(0));
            tvSubmit.setOnClickListener(e -> clickListener.onClickBtn(1));
        }
    }

}
