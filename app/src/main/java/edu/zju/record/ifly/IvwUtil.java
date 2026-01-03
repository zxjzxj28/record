package edu.zju.record.ifly;

import android.app.Activity;
import android.text.TextUtils;
import android.util.Log;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.util.concurrent.atomic.AtomicBoolean;

import edu.zju.record.activity.BaseActivity;
import edu.zju.record.ifly.media.PcmAudioPlayer;
import edu.zju.record.listener.AbilityCallback;
import edu.zju.record.util.ActivityManagerUtil;
import edu.zju.record.util.HandlerUtil;

public class IvwUtil {
    private static volatile IvwUtil util;
    private IvwHelper ivwHelper = null;

    private String keyword = "晓曦晓曦";
    private String filePath;

    public final AtomicBoolean isWorking = new AtomicBoolean(false);

    public static IvwUtil getInstance() {
        if (util == null) {
            synchronized (IvwUtil.class) {
                if (util == null) {
                    util = new IvwUtil();
                }
            }
        }
        return util;
    }

    private void initIvw() {
        if (ivwHelper != null) {
            return;
        }
        if (TextUtils.isEmpty(filePath)) {
            filePath = createKeywordFile();
        }
        ivwHelper = new IvwHelper(new AbilityCallback() {
            @Override
            public void onAbilityBegin() {
                Log.e("ivw===>", "语音唤醒开始---.");
            }

            @Override
            public void onAbilityResult(String result) {
                stopIvw();
                final Activity activity = ActivityManagerUtil.getInstance().getTopActivity();
                if (activity instanceof BaseActivity) {
                    TtsUtil.getInstance().speak(activity, "我在", new PcmAudioPlayer.PcmPlayerListener() {
                        boolean hadStart = false;

                        @Override
                        public void onError(Throwable error) {
                        }

                        @Override
                        public void onPaused() {
                        }

                        @Override
                        public void onResume() {
                        }

                        @Override
                        public void onPercent(int percent) {
                            if (!hadStart) {
                                hadStart = true;
                                ((BaseActivity) activity).startEsr();
                            }
                        }

                        @Override
                        public void onStoped() {
//                            ((BaseActivity) activity).startEsr();
                        }
                    });
//                    HandlerUtil.postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//
//                        }
//                    }, 500);
                }
                Log.e("ivw===>", "语音唤醒识别结果---.");
            }

            @Override
            public void onAbilityError(int code, Throwable error) {
                Log.e("ivw===>", "语音唤醒error---." + code + " error:" + error);
                //语音唤醒error---
                if (code == 60014) {
                    HandlerUtil.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (ivwHelper != null) {
                                ivwHelper.destroy();
                            }
                            startIvw();
                        }
                    }, 100);
                }
            }

            @Override
            public void onAbilityEnd() {
                Log.e("ivw===>", "语音唤醒结束---.");
                //语音唤醒结束---
            }
        });
    }

    private final Runnable ivwStartRunnable = new Runnable() {
        @Override
        public void run() {
            ivwHelper.startAudioRecord(filePath, keyword.split(";").length, 500);
            if (!hadStarted() && ivwTimes < 10) {
                ivwTimes++;
                HandlerUtil.postDelayed(ivwStartRunnable, 1000);
            }
        }
    };

    private int ivwTimes = 0;

    public void startIvw() {
        try {
            if (!isWorking.get()) {
                if (ivwHelper == null) {
                    initIvw();
                }
                isWorking.set(true);
                ivwTimes = 0;
                HandlerUtil.postDelayed(ivwStartRunnable, 100);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean hadStarted() {
        if (ivwHelper != null) {
            return ivwHelper.hadStarted();
        }
        return false;
    }

    public void stopIvw() {
        if (ivwHelper != null) {
            isWorking.set(false);
            ivwHelper.stopAudioRecord();
        }
    }

    public void destroyIvw() {
        if (ivwHelper != null) {
            isWorking.set(false);
            ivwHelper.destroy();
        }
    }


    private String createKeywordFile() {
        Activity activity = ActivityManagerUtil.getInstance().getTopActivity();
        if (activity instanceof BaseActivity) {
            File file = new File(activity.getExternalCacheDir(), "keyword.txt");
            if (file.exists()) {
                file.delete();
            }
            File binFile = new File(activity.getExternalCacheDir() + "/process", "key_word.bin");
            if (binFile.exists()) {
                binFile.delete();
            }

            try {
                BufferedWriter bufferedWriter = null;
                bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), "GBK"));
                bufferedWriter.write(keyword);
                bufferedWriter.close();
            } catch (Exception e) {
                e.printStackTrace();
                Log.w("ivw===>", "唤醒词写入失败");
            }
            return file.getAbsolutePath();
        }
        return null;
    }
}
