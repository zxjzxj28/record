package edu.zju.record.update.update;

public interface OnCheckUpdateListener {
    void onFindNewVersion(String versionName, String title, String content, String url);

    void onNewest();
}
