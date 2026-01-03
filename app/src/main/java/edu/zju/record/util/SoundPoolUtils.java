package edu.zju.record.util;

import android.content.Context;
import android.media.AudioManager;
import android.media.SoundPool;

import edu.zju.record.App;
import edu.zju.record.R;

public class SoundPoolUtils {

    private static final int DEFAULT_PRIORITY = 1;
    private static final int LEFT_VOLUME = 1;
    private static final int RIGHT_VOLUME = 1;
    private static final int LOOP = 0;
    private static final float RATE = 1.0f;

    private int curVolume;
    private int maxVolume;

    private static SoundPoolUtils sSoundPoolUtils;
    private int startLoad;
    private int endLoad;

    private SoundPool mSoundPool;

    private final static int streamType = AudioManager.STREAM_ALARM;
//    private final static int streamType = AudioManager.STREAM_RING;

    private SoundPoolUtils() {
        intSoundPool();
    }

    private void intSoundPool() {
        mSoundPool = new SoundPool(1, streamType, 0);
        startLoad = mSoundPool.load(App.CONTEXT, R.raw.start, DEFAULT_PRIORITY);
        endLoad = mSoundPool.load(App.CONTEXT, R.raw.end, DEFAULT_PRIORITY);
        setVolume();
    }

    private void setVolume() {
        final AudioManager audioManager = (AudioManager) App.CONTEXT.getSystemService(Context.AUDIO_SERVICE);
        try {
            curVolume = audioManager.getStreamVolume(streamType);
            maxVolume = audioManager.getStreamMaxVolume(streamType);
            if (maxVolume > 0) {
                audioManager.setStreamVolume(streamType, maxVolume, 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static SoundPoolUtils getInstance() {
        if (sSoundPoolUtils == null) {
            synchronized (SoundPoolUtils.class) {
                if (sSoundPoolUtils == null) {
                    sSoundPoolUtils = new SoundPoolUtils();
                }
            }
        }
        return sSoundPoolUtils;
    }

    public void playStart(Runnable callback) {
        playVideo(startLoad, callback);
    }

    public void playEnd() {
        playVideo(endLoad, null);
    }


    public void playVideo(final int load, Runnable callback) {
        if (mSoundPool == null) {
            intSoundPool();
        } else {
            setVolume();
        }

        mSoundPool.play(load, LEFT_VOLUME, RIGHT_VOLUME, DEFAULT_PRIORITY, LOOP, RATE);
        HandlerUtil.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (callback != null) {
                    callback.run();
                }
//                audioManager.setStreamVolume(streamType, curVolume, 0);
            }
        }, 500);
    }

    public void release() {
        //释放所有的资源
        if (mSoundPool != null) {
            mSoundPool.release();
            mSoundPool = null;
        }
    }
}
