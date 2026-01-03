package edu.zju.record;

import android.app.Application;
import android.content.Context;

import androidx.multidex.MultiDex;

import edu.zju.record.activity.HomeActivity;
import edu.zju.record.ifly.IFlytekAbilityManager;
import edu.zju.record.util.ActivityManagerUtil;
import edu.zju.record.util.CrashHelper;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.MediaPlayerUtil;
import edu.zju.record.util.SoundPoolUtils;

public class App extends Application {

    public static Context CONTEXT;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        MultiDex.install(this);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        CONTEXT = getApplicationContext();
        registerActivityLifecycleCallbacks(ActivityManagerUtil.getInstance());
        CrashHelper.getInstance().init(this.getApplicationContext());
        MediaPlayerUtil.getInstance();
        SoundPoolUtils.getInstance();

        try {
            FileUtil.deleteFile(getExternalCacheDir().getAbsoluteFile());
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        if (!IFlytekAbilityManager.getInstance().hadInit) {
            IFlytekAbilityManager.getInstance().initIfy(this);
        }

    }
}
