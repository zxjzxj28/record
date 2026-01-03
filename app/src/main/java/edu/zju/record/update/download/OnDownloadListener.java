package edu.zju.record.update.download;

public interface OnDownloadListener {
    void onException();

    void onProgress(int progress);

    void onSuccess();

    void onFailed();

    void onPaused();

    void onCanceled();

}
