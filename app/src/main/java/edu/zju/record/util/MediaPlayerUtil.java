package edu.zju.record.util;

import android.app.Activity;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.media.SoundPool;

import androidx.annotation.IntDef;
import androidx.annotation.IntRange;
import androidx.annotation.IntegerRes;

import java.io.IOException;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import edu.zju.record.App;
import edu.zju.record.R;
import edu.zju.record.activity.BaseActivity;

public class MediaPlayerUtil {
    private MediaPlayer mediaPlayer;
    private static MediaPlayerUtil util;
    private String lastPath;
    private MediaPlayer.OnCompletionListener listener;

    public final int STATUS_PLAY = 0;
    public final int STATUS_PAUSE = 1;
    public final int STATUS_STOP = 2;
    private int status;

    public static MediaPlayerUtil getInstance() {
        if (util == null) {
            synchronized (MediaPlayerUtil.class) {
                if (util == null) {
                    util = new MediaPlayerUtil();
                }
            }
        }
        return util;
    }

    private void init() {
        mediaPlayer = new MediaPlayer();
    }

    public void play(String path) {
        play(path, null);
    }

    public void play(String path, MediaPlayer.OnCompletionListener completionListener) {
        lastPath = path;
        listener = completionListener;
        status = STATUS_PLAY;
        if (mediaPlayer == null) {
            init();
        }
        try {
            Activity activity = ActivityManagerUtil.getInstance().getTopActivity();
            if (activity instanceof BaseActivity) {
                if (!((BaseActivity) activity).pageIsActive) {
                    return;
                }
            }
            mediaPlayer.reset();
            mediaPlayer.setDataSource(path);
            mediaPlayer.prepare();
            if (completionListener != null) {
                mediaPlayer.setOnCompletionListener(completionListener);
            }
            mediaPlayer.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void resume() {
        if (mediaPlayer != null) {
            if (status == STATUS_STOP) {
                try {
                    mediaPlayer.reset();
                    mediaPlayer.setDataSource(lastPath);
                    mediaPlayer.prepare();
                    if (listener != null) {
                        mediaPlayer.setOnCompletionListener(listener);
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            mediaPlayer.start();
            status = STATUS_PLAY;
        }
    }

    public void pause() {
        if (mediaPlayer != null) {
            status = STATUS_PAUSE;
            mediaPlayer.pause();
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            status = STATUS_STOP;
            mediaPlayer.setOnCompletionListener(null);
            mediaPlayer.stop();
        }
    }

    public int getStatus() {
        return status;
    }

    public void setSeekTo(int position) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(position);
        }
    }

    public void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
