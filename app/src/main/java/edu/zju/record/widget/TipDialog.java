package edu.zju.record.widget;

import android.app.Activity;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

import androidx.core.view.ViewCompat;

import edu.zju.record.R;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.SharedPreferencesUtil;

public class TipDialog extends BaseDialog {


    public TipDialog(Activity activity, String key, String str) {
        super(activity);
        TextView tvTip = findViewById(R.id.tv_tip);
        tvTip.setText(str);
        findViewById(R.id.ll_root).setOnClickListener(e -> dismiss());
        if (!TextUtils.isEmpty(key)) {
            setOnDismissListener(dialogInterface -> SharedPreferencesUtil.put(activity, key, false));
        }
        TtsUtil.getInstance().speak(activity, str);
    }


    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        //控制talkback不播报appName
        return super.dispatchPopulateAccessibilityEvent(event);
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_tip;
    }

    @Override
    public void dismiss() {
        super.dismiss();
        TtsUtil.getInstance().stop();
    }
}
