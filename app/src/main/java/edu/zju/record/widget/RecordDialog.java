package edu.zju.record.widget;

import android.app.Activity;
import android.text.TextUtils;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.TextView;

import edu.zju.record.R;
import edu.zju.record.listener.DialogClickListener;

public class RecordDialog extends BaseDialog {
    private DialogClickListener clickListener;

    public RecordDialog(Activity activity, DialogClickListener dialogClickListener, String word) {
        super(activity);
        this.clickListener = dialogClickListener;
        initView(word);
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_record;
    }

    void initView(String word) {
        View llStop = findViewById(R.id.ll_stop);
        if (clickListener != null) {
            llStop.setOnClickListener(e -> clickListener.onClickBtn(1));
        }
        TextView tvWord = findViewById(R.id.tv_word);
        if (!TextUtils.isEmpty(word)) {
            tvWord.setText(word);
        }
    }

}
