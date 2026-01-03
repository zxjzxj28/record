package edu.zju.record.widget;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.util.Log;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

import androidx.annotation.LayoutRes;
import androidx.core.view.ViewCompat;

import edu.zju.record.R;
import edu.zju.record.util.HandlerUtil;

public abstract class BaseDialog extends Dialog {

    public BaseDialog(Context context) {
        super(context, R.style.dialog_style);
        init();

        //控制talkback不播报appName
        ViewCompat.setAccessibilityPaneTitle(getWindow().getDecorView(), " ");
    }

    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        //控制talkback不播报appName
        ViewCompat.setAccessibilityPaneTitle(getWindow().getDecorView(), " ");
        return super.dispatchPopulateAccessibilityEvent(event);
    }

    @LayoutRes
    abstract int getLayoutRes();

    private void init() {
        setContentView(getLayoutRes());
        Window window = getWindow();

        int sw = Resources.getSystem().getDisplayMetrics().widthPixels;
        int sh = Resources.getSystem().getDisplayMetrics().heightPixels;
        if (window != null) {
            window.getDecorView().setPadding(0, 0, 0, 0);
            window.setGravity(Gravity.CENTER);
            //因为我的dialog背景图片是圆弧型，不设置背景透明的话圆弧处显示黑色
            window.setBackgroundDrawableResource(R.color.dialog_bg);
            window.setLayout(Math.min(sw, sh), Math.max(sw, sh));
            window.setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL, WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
        }
    }

    @Override
    public void show() {
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                BaseDialog.super.show();
            }
        });
    }

    @Override
    public void dismiss() {
        if (!isShowing()) {
            Log.e("BaseDialog", "dismiss=============");
            setOnShowListener(new OnShowListener() {
                @Override
                public void onShow(DialogInterface dialogInterface) {
                    dismiss();
                }
            });
        }
        super.dismiss();
    }
}
