package edu.zju.record.ifly.media.audio;

public interface Recorder {
    void setRecorderCallback(RecorderCallback callback);

    void startRecording();

    void resumeRecording();

    void pauseRecording();

    void stopRecording();

    boolean isRecording();

    boolean isPaused();
}
