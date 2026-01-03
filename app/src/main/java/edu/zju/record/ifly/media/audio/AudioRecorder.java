package edu.zju.record.ifly.media.audio;

import android.Manifest;
import android.annotation.SuppressLint;
import android.media.AudioFormat;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.util.Log;

import androidx.annotation.RequiresPermission;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import edu.zju.record.App;
import edu.zju.record.ifly.IvwUtil;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.HandlerUtil;

public class AudioRecorder implements Recorder {

    private final String TAG = "AudioRecorder";

    private AudioRecord audioRecord = null;

    private File recordFile = null;
    private Thread recordingThread = null;
    private int bufferSize = 0;
    private RecorderCallback recordCallback = null;

    private AtomicBoolean isRecording = new AtomicBoolean(false);
    private AtomicBoolean isPaused = new AtomicBoolean(false);

    private final int SAMPLE_RATE_IN_HZ = 16000;
    private final int AUDIO_SOURCE = MediaRecorder.AudioSource.MIC;
    private final int CHANNEL_CONFIGURATION = AudioFormat.CHANNEL_IN_MONO;
    private final int AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT;
    private final AtomicInteger statusValue = new AtomicInteger(0);

    private static AudioRecorder instance;

    public static AudioRecorder getInstance() {
        if (instance == null) {
            synchronized (AudioRecorder.class) {
                if (instance == null) {
                    instance = new AudioRecorder();
                }
            }
        }
        return instance;
    }

    public void setStatus(int status) {
        statusValue.set(status);
    }

    public int getStatus() {
        return statusValue.get();
    }

    @SuppressLint("MissingPermission")
    public void init() {
        if (null != audioRecord) {
            audioRecord.release();
        }
        try {
            bufferSize = AudioRecord.getMinBufferSize(
                    SAMPLE_RATE_IN_HZ, CHANNEL_CONFIGURATION, AUDIO_FORMAT
            );
            audioRecord = new AudioRecord(
                    AUDIO_SOURCE, SAMPLE_RATE_IN_HZ,
                    CHANNEL_CONFIGURATION, AUDIO_FORMAT, bufferSize
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
//        if (audioRecord != null && audioRecord.getState() != AudioRecord.STATE_INITIALIZED) {
//            throw new AudioRecordException("初始化录音失败");
//        }
    }

    @Override
    public void setRecorderCallback(RecorderCallback callback) {
        recordCallback = callback;
    }

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    @Override
    public void startRecording() {
        switch (audioRecord.getState()) {
            case AudioRecord.STATE_INITIALIZED: {
                try {
                    audioRecord.startRecording();
                } catch (Exception e) {
                    throw new AudioRecordException("录音失败");
                }
            }
            break;
            case AudioRecord.STATE_UNINITIALIZED: {
                init();
                try {
                    audioRecord.startRecording();
                } catch (IllegalStateException e) {
                    e.printStackTrace();
                }
            }
            break;
            default: {
                throw new AudioRecordException("录音失败");
            }
        }
        isRecording.set(true);
        isPaused.set(false);
        int status = statusValue.get();
        if (status == 0) {
            recordFile = new File(
                    App.CONTEXT.getExternalCacheDir().getAbsolutePath(),
                    "audioIvw.pcm"
            );
        } else if (status == 1) {
            recordFile = new File(
                    App.CONTEXT.getExternalCacheDir().getAbsolutePath(),
                    "audioEsr.pcm"
            );
        } else {
            recordFile = new File(
                    App.CONTEXT.getExternalCacheDir().getAbsolutePath(),
                    "audio.pcm"
            );
        }

        if (recordFile.exists()) {
            FileUtil.deleteFile(recordFile);
            try {
                recordFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        recordingThread = new Thread(new RecordThread(), "RecordThread");
        try {
            recordingThread.start();
            HandlerUtil.post(new Runnable() {
                                 @Override
                                 public void run() {
                                     if (recordCallback != null) {
                                         recordCallback.onStartRecord();
                                     }
                                 }
                             }

            );
        } catch (Exception e) {
            throw new AudioRecordException();
        }
    }


    @Override
    public void resumeRecording() {
        if (audioRecord != null && audioRecord.getState() == AudioRecord.STATE_INITIALIZED) {
            if (isPaused.get()) {
                audioRecord.startRecording();
                HandlerUtil.post(new Runnable() {
                    @Override
                    public void run() {
                        if (recordCallback != null) {
                            recordCallback.onResumeRecord();
                        }
                    }
                });
                isPaused.set(false);
            }
        }
    }

    @Override
    public void pauseRecording() {
        if (audioRecord != null && isRecording.get()) {
            audioRecord.stop();
            isPaused.set(true);
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    if (recordCallback != null) {
                        recordCallback.onPauseRecord();
                    }
                }
            });
        }
    }

    @Override
    public void stopRecording() {
        if (audioRecord != null) {
            isRecording.set(false);
            isPaused.set(false);
            if (audioRecord.getState() == AudioRecord.STATE_INITIALIZED) {
                try {
                    audioRecord.stop();
                } catch (IllegalStateException e) {
                    Log.e(TAG, "stopRecording() problems", e);
                }
            }
            audioRecord.release();
            if (recordingThread != null) {
                recordingThread.interrupt();
            }
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    if (recordCallback != null) {
                        recordCallback.onStopRecord(recordFile);
                    }
                }
            });
        }
    }

    @Override
    public boolean isRecording() {
        return isRecording.get();
    }

    @Override
    public boolean isPaused() {
        return isPaused.get();
    }

    public class RecordThread implements Runnable {

        @Override
        public void run() {
            FileOutputStream fos = null;
            try {
                fos = new FileOutputStream(recordFile);
            } catch (FileNotFoundException e) {
                Log.e(TAG, "", e);
            }
            int scoringBufferMaxSize = bufferSize;
            byte[] audioData = new byte[scoringBufferMaxSize];
            while (isRecording()) {
                boolean localPaused = isPaused();
                if (localPaused) {
                    continue;
                }
                int audioSampleSize = getAudioRecordBuffer(scoringBufferMaxSize, audioData);
                if (audioSampleSize > 0) {
                    float x =
                            (float) Math.abs((int) audioData[0]) / Short.MAX_VALUE;
                    int recordVolume = (int) ((2 * x - x * x) * 9);
                    if (audioSampleSize == scoringBufferMaxSize) {
                        HandlerUtil.post(new Runnable() {
                            @Override
                            public void run() {
                                if (recordCallback != null) {
                                    recordCallback.onRecordProgress(audioData, audioSampleSize, recordVolume);
                                }
                            }
                        });
                        writeToFile(fos, audioData);
                    } else {
                        byte[] copy = new byte[audioSampleSize];
                        System.arraycopy(audioData, 0, copy, 0, audioSampleSize);
                        HandlerUtil.post(new Runnable() {
                            @Override
                            public void run() {
                                if (recordCallback != null) {
                                    recordCallback.onRecordProgress(copy, audioSampleSize, recordVolume);
                                }
                            }
                        });
                        writeToFile(fos, copy);
                    }
                }
            }
            try {
                fos.flush();
                fos.close();
            } catch (IOException e) {
                Log.e(TAG, "", e);
            }
        }
    }

    private void writeToFile(FileOutputStream fos, byte[] data) {
        if (fos == null) return;
        try {
            fos.write(data);
        } catch (IOException e) {
            Log.e(TAG, "", e);
        }
    }

    private int getAudioRecordBuffer(int scoringBufferMaxSize, byte[] audioSamples) {
        try {
            return audioRecord.read(
                    audioSamples,
                    0,
                    scoringBufferMaxSize
            );
        } catch (Exception e) {
            return 0;
        }
    }
}
