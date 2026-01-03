package edu.zju.record.util;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;

import java.util.List;
import java.util.Stack;

import edu.zju.record.activity.BaseActivity;
import edu.zju.record.ifly.IvwUtil;

public class ActivityManagerUtil implements Application.ActivityLifecycleCallbacks {
    private static ActivityManagerUtil mActivityManager;
    private Stack<Activity> activityStack = new Stack<Activity>();
    private boolean isActive = false;

    private ActivityManagerUtil() {
    }

    public static ActivityManagerUtil getInstance() {
        if (mActivityManager == null) {
            synchronized (ActivityManagerUtil.class) {
                if (mActivityManager == null) {
                    mActivityManager = new ActivityManagerUtil();
                }
            }
        }
        return mActivityManager;
    }

    @Override
    public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
        try {
            if (!activityStack.contains(activity)) {
                activityStack.push(activity);
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onActivityStarted(Activity activity) {
    }

    @Override
    public void onActivityResumed(Activity activity) {
        if (!isActive) {
            //app 从后台唤醒，进入前台
            isActive = true;
            IvwUtil.getInstance().startIvw();
        }
        if (!IvwUtil.getInstance().isWorking.get()) {
            IvwUtil.getInstance().startIvw();
        }
    }

    @Override
    public void onActivityPaused(Activity activity) {

    }

    @Override
    public void onActivityStopped(final Activity activity) {
        if (activity.isFinishing()) {
            return;
        }
        if (!isAppOnForeground(activity)) {
            //app 进入后台
            isActive = false;
            IvwUtil.getInstance().stopIvw();
        }
    }

    @Override
    public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
    }

    @Override
    public void onActivityDestroyed(Activity activity) {
        try {
            activityStack.remove(activity);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    /**
     * @return
     * @brief APP是否处于前台唤醒状态
     */
    public boolean isAppOnForeground(Context context) {
        android.app.ActivityManager activityManager = (android.app.ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        if (activityManager == null) {
            return false;
        }
        String packageName = context.getPackageName();
        List<ActivityManager.RunningAppProcessInfo> appProcesses = activityManager.getRunningAppProcesses();
        if (appProcesses == null) {
            return false;
        }
        for (android.app.ActivityManager.RunningAppProcessInfo appProcess : appProcesses) {
            if (appProcess.processName.equals(packageName)
                    && appProcess.importance == android.app.ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND) {
                return true;
            }
        }
        return false;
    }

    public Activity getTopActivity() {
        if (activityStack != null && !activityStack.empty()) {
            return activityStack.peek();
        }
        return null;
    }

    public int getActivitySize() {
        if (activityStack != null && !activityStack.empty()) {
            return activityStack.size();
        }
        return 0;
    }

}
