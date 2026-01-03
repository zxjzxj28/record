package edu.zju.record.util;

import android.content.Context;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import edu.zju.record.R;

public class ToastUtil {

    public static void showToast(Context context, String message) {
        if (TextUtils.isEmpty(message)) {
            return;
        }
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                Toast toast = new Toast(context);
                View view = LayoutInflater.from(context).inflate(R.layout.view_toast, null);
                TextView tvMessage = view.findViewById(R.id.tv_msg);
                tvMessage.setEllipsize(TextUtils.TruncateAt.END);
                tvMessage.setMaxEms(15);
                tvMessage.setText(message);
                try {
                    toast.setGravity(Gravity.CENTER, 0, 0);
                } catch (Exception ignore) {
                }
                toast.setDuration(Toast.LENGTH_SHORT);
                toast.setView(view);
                toast.show();
            }
        });
    }

    public static void showToastLong(Context context, String message) {
        if (TextUtils.isEmpty(message)) {
            return;
        }
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                Toast toast = new Toast(context);
                View view = LayoutInflater.from(context).inflate(R.layout.view_toast, null);
                TextView tvMessage = view.findViewById(R.id.tv_msg);
                tvMessage.setEllipsize(TextUtils.TruncateAt.END);
                tvMessage.setMaxEms(15);
                tvMessage.setText(message);
                try {
                    toast.setGravity(Gravity.CENTER, 0, 0);
                } catch (Exception ignore) {
                }
                toast.setDuration(Toast.LENGTH_LONG);
                toast.setView(view);
                toast.show();
            }
        });
    }
}
