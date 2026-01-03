package edu.zju.record.ifly.media;

import android.app.Activity;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import android.os.Build;
import android.os.MemoryFile;
import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.HandlerUtil;

public class PcmAudioPlayer {

    private final String TAG = "PcmAudioPlayer";

    /**
     * 采样率
     * 采样率为44100，目前为常用的采样率，官方文档表示这个值可以兼容所有的设置
     */
    private final int AudioPlayerSampleRate = 16000;

    /**
     * 编码格式
     * 通常我们选择[AudioFormat.ENCODING_PCM_16BIT]和[AudioFormat.ENCODING_PCM_8BIT]
     * PCM代表的是脉冲编码调制，它实际上是原始音频样本。
     * 因此可以设置每个样本的分辨率为16位或者8位，16位将占用更多的空间和处理能力,表示的音频也更加接近真实。
     */
    private final int AudioPlayerFormat = AudioFormat.ENCODING_PCM_16BIT;

    /**
     * 指定捕获音频的声道数目
     * 使用单声道
     */
    private final int AudioPlayerChannelConfig = AudioFormat.CHANNEL_OUT_MONO;

    /**
     * 音频流类型
     * STREAM是由用户通过write方式把数据一次一次写到 [AudioTrack]中
     * 例如通过编解码得到PCM数据，然后write到 [AudioTrack]。
     */
    private final int AudioPlayerMode = AudioTrack.MODE_STREAM;

    private final int BUFFER_CAPITAL = 10;

    private final int INIT = 0x100;
    private final int BUFFING = 0x101;
    private final int PLAYING = 0x102;
    private final int PAUSED = 0x103;
    private final int STOP = 0x104;

    private final long MIN_SLEEP = 5L;

    /**
     * audioTrack状态
     */
    private int playState = INIT;

    /**
     * 指定缓冲区大小
     * 具体通过[AudioTrack.getMinBufferSize]获得
     */
    private int minBufferSize = 0;

    private Long bufferCount = 0L;

    private AudioTrack audioTrack = null;

    private MemoryFile memFile = null;

    private ReentrantLock mEndLock = new ReentrantLock();
    private Condition mEndCondition = mEndLock.newCondition();

    private AtomicBoolean isExit = new AtomicBoolean(true);

    private Integer previousAudioMode = null;

    private AudioManager audioManager;

    private Context context;

    public PcmAudioPlayer(Context context) {
        this.context = context;
        audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        initAudioTrack();
    }

    /**
     * 是否会话过程中暂停后台音乐播放
     */
    private boolean requestFocus = true;

    private boolean previousMicrophoneMute = false;

    private AudioFocusRequest audioFocusRequest = null;

    private int previousVolumeControlStream = 0;

    /**
     * 用来区分音频焦点是被抢占还是手动
     */
    private boolean changeListenerFlag = false;

    /**
     * 音频播放回调
     */
    private PcmPlayerListener pcmAudioPlayerListener = null;

    private volatile int readOffset = 0;

    private volatile long palyPercent = 0L;

    private volatile long totalSize = 0L;
    private int bufOffset = 0;
    private int bufLength = 0;

    private PcmThread pcmThread = null;

    /**
     * 初始化AudioTrack
     */
    private void initAudioTrack() {
        //根据采样率，采样精度，单双声道来得到frame的大小
        minBufferSize = AudioTrack.getMinBufferSize(
                AudioPlayerSampleRate,
                AudioPlayerChannelConfig,
                AudioPlayerFormat
        );
        Log.i(TAG, "minBufferSize===> " + (minBufferSize * BUFFER_CAPITAL));
        // 初始化AudioTrack播放器
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            audioTrack = new AudioTrack.Builder()
                    .setAudioAttributes(
                            new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                    .setLegacyStreamType(AudioManager.STREAM_MUSIC)
                                    .build()
                    )
                    .setAudioFormat(
                            new AudioFormat.Builder()
                                    .setSampleRate(AudioPlayerSampleRate)
                                    .setChannelMask(AudioPlayerChannelConfig)
                                    .setEncoding(AudioPlayerFormat)
                                    .build()
                    )
                    .setTransferMode(AudioPlayerMode)
                    .setBufferSizeInBytes(minBufferSize * BUFFER_CAPITAL)
                    .build();
        } else {
            audioTrack = new AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    AudioPlayerSampleRate,
                    AudioPlayerChannelConfig,
                    AudioPlayerFormat,
                    minBufferSize * BUFFER_CAPITAL, //计算最小缓冲区 *10
                    AudioPlayerMode
            );
        }
    }

    /**
     * 预加载 [AudioTrack]
     */
    public void prepareAudio(Runnable start) {
        bufferCount = 0L;
        Log.i(TAG, "prepareAudio: ========>  ");
        if (audioTrack == null) return;
        if (audioTrack.getState() == AudioTrack.STATE_UNINITIALIZED) {
            initAudioTrack();
        }
        audioTrack.play();
        Log.i(TAG, "========start playing audio========");
        start.run();
    }

    public boolean resume() {
        Log.w(TAG, "player resume..");
        boolean ret = setState(PAUSED, PLAYING);

        try {
            if (ret) {
                Log.i(TAG, "resume start fade in");
                //TODO 再次播放回调
            }
            audioTrack.play();
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
        return ret;
    }

    public boolean pause() {
        Log.w(TAG, "player pause...");
        if (playState == STOP || playState == PAUSED) {
            return false;
        }
        playState = PAUSED;
        return true;
    }

    public void stop() {
        Log.w(TAG, "player stop...");
        try {
            synchronized (this) {
                playState = STOP;
                resetAudio();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void release() {
        Log.w(TAG, "player release...");
        stop();
        if (audioTrack != null && audioTrack.getState() == AudioTrack.STATE_INITIALIZED) {
            audioTrack.release();
            audioTrack = null;
        }
    }


    private boolean setState(int srcState, int dstState) {
        boolean ret = false;
        synchronized (this) {
            if (srcState == playState) {
                playState = dstState;
                ret = true;
            }
        }
        return ret;
    }


    public class PcmThread extends Thread {

        private byte[] mAudioBuf = null;

        private void readAudio(int minSize) throws IOException {
            if (null == this.mAudioBuf) {
                this.mAudioBuf = new byte[10 * minSize];
            }
            int dataSize = this.mAudioBuf.length;
            int bufLen = (int) (totalSize - readOffset);
            int readLen = dataSize;
            if (bufLen < dataSize) {
                dataSize = bufLen;
                readLen = bufLen;
            }
            memFile.readBytes(mAudioBuf, readOffset, 0, readLen);
            readOffset += readLen;
            bufOffset = 0;
            PcmAudioPlayer.this.bufLength = dataSize;
            Log.i(TAG, "readAudio leave, dataSize=" + dataSize + ", bufLen=" + bufLen);
        }

        @Override
        public void run() {

            try {
                Log.i(TAG, "start player");
                readOffset = 0;
                synchronized (this) {
                    if (playState != STOP && playState != PAUSED) {
                        playState = PLAYING;
                    }
                }
                while (!isExit.get()) {
                    switch (playState) {
                        case PLAYING:
                        case BUFFING: {
                            if (playAble()) {
                                if (setState(BUFFING, PLAYING)) {
                                    HandlerUtil.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (pcmAudioPlayerListener != null) {
                                                pcmAudioPlayerListener.onResume();
                                            }
                                        }
                                    });
                                    Log.i(TAG, "BUFFERING to PLAYING  fading ");
                                }
                                HandlerUtil.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (pcmAudioPlayerListener != null) {
                                            pcmAudioPlayerListener.onPercent(getPlayPercent());
                                        }
                                    }
                                });
                                if (audioTrack != null && audioTrack.getPlayState() != AudioTrack.PLAYSTATE_PLAYING) {
                                    audioTrack.play();
                                }
//                                val blockSize = 16000
                                int blockSize = minBufferSize;
                                if (bufOffset >= bufLength) {
                                    readAudio(blockSize);
                                }
                                int size = blockSize;
                                if (2 * blockSize > bufLength - bufOffset) {
                                    size = bufLength - bufOffset;
                                }
                                if (mAudioBuf != null) {
//                                    audioTrack?.let { initAudioTrack() }
                                    audioTrack.write(mAudioBuf, bufOffset, size);
                                    bufOffset += size;
                                }

                            } else if (isOver()) {
                                int pos = audioTrack.getPlaybackHeadPosition();
                                int total = (int) (totalSize / 2);
                                if (total > pos) {
                                    if (mEndLock.tryLock()) {
                                        audioTrack.setNotificationMarkerPosition(total);
                                        audioTrack.setPlaybackPositionUpdateListener(new AudioTrack.OnPlaybackPositionUpdateListener() {
                                            @Override
                                            public void onMarkerReached(AudioTrack track) {
                                                mEndLock.lock();
                                                try {
                                                    mEndCondition.signalAll();
                                                } catch (Exception e) {
                                                    e.printStackTrace();
                                                } finally {
                                                    mEndLock.unlock();
                                                }
                                            }

                                            @Override
                                            public void onPeriodicNotification(AudioTrack track) {

                                            }
                                        });
                                        try {
                                            mEndCondition.await(1000, TimeUnit.MILLISECONDS);
                                        } catch (InterruptedException ie) {
                                            Log.i(TAG, "pcmplayer interrupted");
                                            ie.printStackTrace();
                                        } finally {
                                            mEndLock.unlock();
                                        }
                                    }
                                }
                                synchronized (this) {
                                    Log.i(TAG, "play isover stop:$playState");
                                    if (playState != STOP) {
                                        PcmAudioPlayer.this.stop();
                                        audioTrack.stop();
                                        HandlerUtil.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                if (pcmAudioPlayerListener != null) {
                                                    pcmAudioPlayerListener.onStoped();
                                                }

                                                TtsUtil.getInstance().stop();
                                            }
                                        });
                                    }
                                }
                            } else {
                                if (setState(PLAYING, BUFFING)) {
                                    Log.i(TAG, "play onpaused!");
                                    HandlerUtil.post(new Runnable() {
                                        @Override
                                        public void run() {
                                            if (pcmAudioPlayerListener != null) {
                                                pcmAudioPlayerListener.onPaused();
                                            }
                                        }
                                    });
                                }
                                sleep(MIN_SLEEP);
                            }
                        }
                        break;
                        case PAUSED: {
                            if (AudioTrack.PLAYSTATE_PAUSED != audioTrack.getPlayState()) {
                                audioTrack.pause();
                                Log.i(TAG, "pause done");
                                HandlerUtil.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (pcmAudioPlayerListener != null) {
                                            pcmAudioPlayerListener.onPaused();
                                        }
                                    }
                                });
                            }
                            sleep(MIN_SLEEP);
                        }
                        break;
                    }
                }
                if (null != audioTrack && audioTrack.getState() != AudioTrack.PLAYSTATE_STOPPED) {
                    audioTrack.stop();
                }
            } catch (Exception e) {
                Log.e(TAG, "PcmThread error", e);
                e.printStackTrace();
            }
            synchronized (this) {
                playState = STOP;
            }
            if (audioTrack != null) {
                audioTrack.release();
                audioTrack = null;
            }
            setAudioFocus(false);
            pcmThread = null;
            Log.i(TAG, "player stopped");
        }
    }

    public void play(int textLength, PcmPlayerListener listener) {
        Log.i(TAG, "play playState= $playState");
        synchronized (this) {
            palyPercent = (long) textLength;
            if (playState != STOP && playState != INIT && playState != PAUSED && null != pcmThread) {
                return;
            }
            if (pcmThread == null) {
                pcmThread = new PcmThread();
            }
            if (audioTrack == null) {
                initAudioTrack();
            }
            playState = INIT;
            pcmAudioPlayerListener = listener;
            isExit.set(false);
            pcmThread.start();
        }
    }


    /**
     * 播放器抢占、获取监听。
     */
    private AudioManager.OnAudioFocusChangeListener focusChangeListener =
            new AudioManager.OnAudioFocusChangeListener() {

                @Override
                public void onAudioFocusChange(int focusChange) {
                    if (focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT ||
                            focusChange == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK ||
                            focusChange == AudioManager.AUDIOFOCUS_LOSS
                    ) {
                        Log.i(TAG, "pause start");
                        // 播放器被抢占，暂停时回调出去
                        if (pause()) {
                            Log.i(TAG, "pause success");
                            // 是被抢占
                            changeListenerFlag = true;
                            HandlerUtil.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (pcmAudioPlayerListener != null) {
                                        pcmAudioPlayerListener.onPaused();
                                    }
                                }
                            });
                        }
                    } else if (focusChange == AudioManager.AUDIOFOCUS_GAIN) {
                        Log.i(TAG, "resume start");
                        // 被抢占后重新获得播放器，继续播放回调出去
                        if (changeListenerFlag) {
                            changeListenerFlag = false;
                            if (resume()) {
                                Log.i(TAG, "resume success");
                                HandlerUtil.post(new Runnable() {
                                    @Override
                                    public void run() {
                                        if (pcmAudioPlayerListener != null) {
                                            pcmAudioPlayerListener.onResume();
                                        }
                                    }
                                });
                            }
                        }
                    }
                }
            };


    public boolean isOver() {
        return readOffset >= totalSize && bufOffset >= bufLength;
    }

    public boolean playAble() {
        return (readOffset < totalSize
                || bufOffset < bufLength);
    }

    public int getPlayPercent() {
        return totalSize <= 0 ? 0 : (int) ((readOffset - (bufLength - bufOffset)) * palyPercent / totalSize);
    }

    public void writeMemFile(byte[] data) {
        if (data == null || data.length == 0) {
            return;
        }
        try {
            if (memFile == null) {
                String filePath = createNewFile().getAbsolutePath();
                memFile = new MemoryFile(filePath, data.length);
                memFile.allowPurging(false);
            }
            memFile.writeBytes(data, 0, (int) totalSize, data.length);
            totalSize += data.length;
            Log.i(TAG, "mTotalSize : " + totalSize);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void deleteMemFile() {
        Log.i(TAG, "MemFile deleteFile");
        try {
            if (memFile != null) {
                memFile.close();
                memFile = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private File createNewFile() {
        File file = new File(context.getExternalCacheDir(), "pcmAudio.pcm");
        if (file.exists()) {
            file.delete();
            try {
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return file;
    }


    private void resetAudio() {
        isExit.set(true);
        palyPercent = 0;
        totalSize = 0;
        readOffset = 0;
        bufOffset = 0;
        bufLength = 0;
        deleteMemFile();
    }

    /**
     * 音频焦点处理
     *
     * @see <a href="https://developer.android.com/guide/topics/media-apps/audio-focus?hl=zh-cn#kotlin">audioFocusRequest</a>
     */
    public boolean setAudioFocus(boolean focus) {
        if (focus) {
            if (previousAudioMode == null) {
                previousAudioMode = audioManager.getMode();
            }
            if (context instanceof Activity) {
                previousVolumeControlStream = ((Activity) context).getVolumeControlStream();
            }
            previousMicrophoneMute = audioManager.isMicrophoneMute();
            int requestResult;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                AudioAttributes playbackAttributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                audioFocusRequest = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                        .setAudioAttributes(playbackAttributes)
                        .setAcceptsDelayedFocusGain(false)
                        .setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() {
                            @Override
                            public void onAudioFocusChange(int focusChange) {
                                Log.i(TAG, "onAudioFocusChange => focusChange: " + focusChange);
                            }
                        }).build();
                Log.i(TAG, "setAudioFocus =>\n\tfocus: " + focus + ",\n\taudioFocusRequest: " + audioFocusRequest
                        + "\n\tpreviousAudioMode: " + previousAudioMode);
                requestResult = audioManager.requestAudioFocus(audioFocusRequest);
            } else {
                requestResult = audioManager.requestAudioFocus(
                        null, AudioManager.STREAM_VOICE_CALL,
                        AudioManager.AUDIOFOCUS_GAIN_TRANSIENT
                );
            }

            audioManager.setMode(AudioManager.MODE_IN_COMMUNICATION);
            audioManager.setMicrophoneMute(false);
            if (context instanceof Activity) {
                ((Activity) context).setVolumeControlStream(AudioManager.STREAM_VOICE_CALL);
            }
            boolean requestGranted = requestResult == AudioManager.AUDIOFOCUS_REQUEST_GRANTED;
            Log.i(TAG, "requestAudioFocus => requestGranted: " + requestGranted);
            return requestGranted;
        } else {
            Log.i(TAG, "setAudioFocus =>\tfocus: " + focus + ",\taudioFocusRequest: " + audioFocusRequest + "\tpreviousAudioMode: " + previousAudioMode);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                audioManager.abandonAudioFocus(null);
            } else if (audioFocusRequest != null) {
                audioManager.abandonAudioFocusRequest(audioFocusRequest);
            }
            audioManager.setSpeakerphoneOn(false);
            if (previousAudioMode != null) {
                audioManager.setMode(previousAudioMode);
                previousAudioMode = null;
            }
            audioManager.setMicrophoneMute(previousMicrophoneMute);
            if (context instanceof Activity) {
                ((Activity) context).setVolumeControlStream(previousVolumeControlStream);
            }
            return true;
        }
    }

    public interface PcmPlayerListener {

        void onError(Throwable error);

        void onPaused();

        void onResume();

        void onPercent(int percent);

        void onStoped();
    }
}
