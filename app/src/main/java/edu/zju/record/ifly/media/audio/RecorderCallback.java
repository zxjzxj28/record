package edu.zju.record.ifly.media.audio;

import java.io.File;

public interface RecorderCallback {
    void onStartRecord();

    void onPauseRecord();

    void onResumeRecord();

    void onRecordProgress(byte[] data, int sampleSize, int volume);

    void onStopRecord(File output);
}
