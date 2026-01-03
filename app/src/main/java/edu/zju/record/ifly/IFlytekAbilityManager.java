package edu.zju.record.ifly;

import android.content.Context;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;

import com.iflytek.aikit.core.AiHelper;
import com.iflytek.aikit.core.AuthListener;
import com.iflytek.aikit.core.BaseLibrary;
import com.iflytek.aikit.core.ErrType;

import java.io.File;
import java.util.concurrent.atomic.AtomicInteger;

import edu.zju.record.App;
import edu.zju.record.BuildConfig;
import edu.zju.record.R;
import edu.zju.record.activity.HomeActivity;
import edu.zju.record.util.Common;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.HandlerUtil;
import edu.zju.record.util.SharedPreferencesUtil;

public class IFlytekAbilityManager {

    private static volatile IFlytekAbilityManager instance;
    private final int AUTH_INTERVAL = 333;

    private volatile AtomicInteger times = new AtomicInteger(0);

    public boolean hadInit = false;

    public static IFlytekAbilityManager getInstance() {
        if (instance == null) {
            synchronized (IFlytekAbilityManager.class) {
                if (instance == null) {
                    instance = new IFlytekAbilityManager();
                }
            }
        }
        return instance;
    }

    /**
     * 初始化sdk
     * 只需要初始化一次
     */
    public void initializeSdk(final Context context, final Runnable callBack, final Runnable errorBack) {
        BaseLibrary.Params params = BaseLibrary.Params.builder()
                .appId(context.getResources().getString(R.string.appId))
                .apiKey(context.getResources().getString(R.string.apiKey))
                .apiSecret(context.getResources().getString(R.string.apiSecret))
                .workDir(FileUtil.getWorkDirPath())
                .iLogMaxCount(1)
                .authInterval(AUTH_INTERVAL)
                .ability(engineIds())
                .build();
        //鉴权
        AiHelper.getInst().registerListener(new AuthListener() {
            @Override
            public void onAuthStateChange(ErrType errType, int i) {
                Log.d(
                        "IFlytekAbilityManager",
                        "引擎初始化状态 " + errType + " == ErrType.AUTH && " + i + " == 0}"
                );
                if (errType == ErrType.AUTH && i == 0) {
                    callBack.run();
                    times.set(0);
                    hadInit = true;
                } else if (times.intValue() < 5) {
                    times.addAndGet(1);
                    if (errorBack != null) {
                        errorBack.run();
                    }
                } else if (context != null) {
                    times.set(0);
                    SharedPreferencesUtil.put(context, Common.KEY_VERSION, "0.0");
                    TtsUtil.getInstance().speak(context, "语音功能引擎初始化失败，错误码为" + i);
                }
            }
        });
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    AiHelper.getInst().init(context, params);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    /**
     * 添加所需的能力引擎id,多个能力用;隔开，如"xxx;xxx"，
     * 必填字段：
     * xtts--语音合成能力
     * ivw--语音唤醒能力
     * esr--命令词识别能力
     * tts--轻量级语音合成能力
     * ed_encn--中英语音听写能力
     */
    private String engineIds() {
        return String.format("%s;%s;%s", AbilityConstant.IVW_ID, AbilityConstant.ESR_ID, AbilityConstant.XTTS_ID);
//        return String.format("%s", AbilityConstant.XTTS_ID);
//        return String.format("%s;%s;%s;%s;%s", AbilityConstant.XTTS_ID,
//                AbilityConstant.IVW_ID,
//                AbilityConstant.ESR_ID,
//                AbilityConstant.TTS_ID,
//                AbilityConstant.ED_ENCN_ID);
    }

    public void initIfy(Context context) {
        try {
            File file = new File(FileUtil.getWorkDirPath());
            boolean needDel = false;
            if (file.exists()) {
                if (!TextUtils.equals((String) SharedPreferencesUtil.get(context, Common.KEY_VERSION, "0.0"), BuildConfig.VERSION_NAME)
                        || (int) SharedPreferencesUtil.get(context, Common.KEY_VERSION_CODE, 0) != BuildConfig.VERSION_CODE) {
                    SharedPreferencesUtil.put(context, Common.KEY_VERSION_CODE, BuildConfig.VERSION_CODE);
                    SharedPreferencesUtil.put(context, Common.KEY_VERSION, BuildConfig.VERSION_NAME);
                    needDel = true;
                }
            }
            File file1 = new File(FileUtil.getWorkDirPath() + "/esr");
            File file2 = new File(FileUtil.getWorkDirPath() + "/ivw");
            File file3 = new File(FileUtil.getWorkDirPath() + "/xtts");
            if (needDel || !file1.exists() || !file2.exists() || !file3.exists()) {
                FileUtil.deleteFile(file1);
                FileUtil.deleteFile(file2);
                FileUtil.deleteFile(file3);
                FileUtil.copyAssetsToSD(context, FileUtil.WORK_DIR_NAME, FileUtil.WORK_DIR_NAME);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        HandlerUtil.postDelayed(new Runnable() {
            @Override
            public void run() {
                IFlytekAbilityManager.getInstance().initializeSdk(context, new Runnable() {
                    @Override
                    public void run() {
                        IvwUtil.getInstance().startIvw();
                        TtsUtil.getInstance().initSpeech(App.CONTEXT);
                    }
                }, new Runnable() {
                    @Override
                    public void run() {
                        IFlytekAbilityManager.getInstance().initializeSdk(context, new Runnable() {
                            @Override
                            public void run() {
                                IvwUtil.getInstance().startIvw();
                                TtsUtil.getInstance().initSpeech(App.CONTEXT);
                            }
                        }, null);
                    }
                });
            }
        }, 1000);
    }
}
