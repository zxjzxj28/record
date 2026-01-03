package edu.zju.record.widget;

import android.content.Context;
import android.text.TextUtils;
import android.widget.TextView;

import edu.zju.record.R;
import edu.zju.record.ifly.TtsUtil;

public class LoadingDialog extends BaseDialog {

    public LoadingDialog(Context context, String str) {
        super(context);
        if (!TextUtils.isEmpty(str)) {
            TextView tvLoad = findViewById(R.id.tv_loading);
            tvLoad.setText(str);

        }
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_loading;
    }

}
