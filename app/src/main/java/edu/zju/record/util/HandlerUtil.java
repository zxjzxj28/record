package edu.zju.record.util;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

public class HandlerUtil {
    private static Handler sHandler;

    static {
        init();
    }

    private static void init() {
        if (sHandler == null) {
            synchronized (HandlerUtil.class) {
                if (sHandler == null) {
                    sHandler = new Handler(Looper.getMainLooper());
                }
            }
        }
    }

    public static Handler noCheckGet() {
        return sHandler;
    }

    public static boolean post(Runnable r) {
        if (sHandler != null) {
            if (Looper.myLooper() == sHandler.getLooper()) {
                r.run();
            } else {
                sHandler.post(r);
            }
            return true;
        } else {
            return false;
        }
    }

    public static void postDelayed(Runnable r, long delayMillis) {
        if (sHandler != null) {
            sHandler.postAtTime(r, SystemClock.uptimeMillis() + delayMillis);
        }
    }

}
