package edu.zju.record.ifly;

import android.content.Context;
import android.media.AudioManager;

import edu.zju.record.ifly.media.PcmAudioPlayer;
import edu.zju.record.listener.AbilityCallback;
import edu.zju.record.util.Common;
import edu.zju.record.util.SharedPreferencesUtil;

public class TtsUtil {

    private TTSHelper aiSoundHelper;
    private static TtsUtil util;
    private PcmAudioPlayer.PcmPlayerListener pcmPlayerCallback;
    private Runnable initCallBack;

    public static TtsUtil getInstance() {
        if (util == null) {
            synchronized (TtsUtil.class) {
                if (util == null) {
                    util = new TtsUtil();
                }
            }
        }
        return util;
    }

    public void initSpeech(final Context context) {
        initSpeech(context, null);
    }

    public void initSpeech(final Context context, final Runnable callback) {
        aiSoundHelper = new TTSHelper(AbilityConstant.XTTS_ID, pcmPlayerCallback);
        String sex = (String) SharedPreferencesUtil.get(context, Common.KEY_SEX, Common.VALUE_SEX_DEFAULT);
        aiSoundHelper.setVCN(sex);
        try {
            aiSoundHelper.setSpeed(Integer.parseInt(getSpeed(context)));
        } catch (Exception e) {
            aiSoundHelper.setSpeed(50);
        }
        aiSoundHelper.setPitch(50);
        aiSoundHelper.setCurVolume();
        this.initCallBack = callback;
    }

    public String getSpeed(Context context) {
        if (aiSoundHelper == null) {
            initSpeech(context);
        }
        return (String) SharedPreferencesUtil.get(context, Common.KEY_SPEED, Common.VALUE_SPEED_DEFAULT);
    }

    public void setSpeed(Context context, String value) {
        SharedPreferencesUtil.put(context, Common.KEY_SPEED, value);
        if (aiSoundHelper == null) {
            initSpeech(context, new Runnable() {
                @Override
                public void run() {
                    if (aiSoundHelper != null) {
                        try {
                            aiSoundHelper.setSpeed(Integer.parseInt(getSpeed(context)));
                        } catch (NumberFormatException e) {
                            e.printStackTrace();
                        }
                    }
                }
            });
        } else {
            try {
                aiSoundHelper.setSpeed(Integer.parseInt(getSpeed(context)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void speak(Context context, final String str) {
        if (aiSoundHelper == null) {
            initSpeech(context, new Runnable() {
                @Override
                public void run() {
                    if (aiSoundHelper != null) {
                        aiSoundHelper.setPcmPlayerCallback(null);
                        aiSoundHelper.startSpeaking(str);
                    }
                }
            });
        } else {
            aiSoundHelper.startSpeaking(str);
            aiSoundHelper.setPcmPlayerCallback(null);
        }
    }

    public void speak(Context context, final String str, final PcmAudioPlayer.PcmPlayerListener listener) {
        this.pcmPlayerCallback = listener;
        if (aiSoundHelper == null) {
            initSpeech(context, new Runnable() {
                @Override
                public void run() {
                    if (aiSoundHelper != null) {
                        aiSoundHelper.setPcmPlayerCallback(listener);
                        aiSoundHelper.startSpeaking(str);
                    }
                }
            });
        } else {
            aiSoundHelper.setPcmPlayerCallback(listener);
            aiSoundHelper.startSpeaking(str);
        }
    }

    public void setVcn(String vcn) {
        if (aiSoundHelper != null) {
            aiSoundHelper.setVCN(vcn);
        }
    }

    public void stop() {
        if (aiSoundHelper != null) {
            aiSoundHelper.stop();
        }
    }

    public void release() {
        if (aiSoundHelper != null) {
            aiSoundHelper.stop();
            aiSoundHelper.destroy();
            aiSoundHelper = null;
        }
    }
}
