package edu.zju.record.update.net;

public interface HttpCallback {

    void onFinish(String response);

    void onError(Exception e);

}