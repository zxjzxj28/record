package edu.zju.record.ifly;

import android.annotation.SuppressLint;
import android.util.Log;

import com.iflytek.aikit.core.AiHandle;
import com.iflytek.aikit.core.AiHelper;
import com.iflytek.aikit.core.AiListener;
import com.iflytek.aikit.core.AiRequest;
import com.iflytek.aikit.core.AiResponse;
import com.iflytek.aikit.core.AiStatus;
import com.iflytek.aikit.core.LogLvl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.List;

import edu.zju.record.listener.AbilityCallback;
import edu.zju.record.ifly.media.audio.AudioRecorder;
import edu.zju.record.ifly.media.audio.RecorderCallback;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.HandlerUtil;

public class IvwHelper implements RecorderCallback, AiListener {

    private final String TAG = getClass().getSimpleName();
    private AbilityCallback callback;
    private AudioRecorder recorder;
    private byte[] lockArray = new byte[0];
    private boolean hadStarted;
    private boolean hadInit;

    //会话对象
    private AiHandle aiHandle = null;

    public IvwHelper(AbilityCallback callback) {
        AiHelper.getInst().registerListener(AbilityConstant.IVW_ID, this);
        this.callback = callback;
        recorder = AudioRecorder.getInstance();
        recorder.init();
        recorder.setRecorderCallback(IvwHelper.this);
    }

    public boolean hadStarted() {
        return hadStarted;
    }

    /**
     * 开始命令词识别
     */
    @SuppressLint("MissingPermission")
    public void startAudioRecord(String keyword, int keywordSize, int nCmThreshold) {
        if (initParams(keyword, keywordSize, nCmThreshold)) {
            return;
        }
        hadStarted = true;
        recorder.setRecorderCallback(IvwHelper.this);
        recorder.setStatus(0);
        recorder.startRecording();
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                callback.onAbilityBegin();
            }
        });
    }

    /**
     * @param keywordPath  唤醒词
     * @param nCmThreshold 门限值, 最小长度:0, 最大长度:3000
     * @param keywordSize  唤醒词个数
     */
    private boolean initParams(String keywordPath, int keywordSize, int nCmThreshold) {
        {
            final int ret = AiHelper.getInst().engineInit(AbilityConstant.IVW_ID);
            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                Log.e(TAG, "open ivw error code ===> " + ret);
                HandlerUtil.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAbilityError(ret, new Throwable("引擎初始化失败"));
                    }
                });
                return true;
            }
        }
        AiRequest.Builder customBuilder = AiRequest.builder();
        //资源可以设置多个，通过index来区别
        customBuilder.customText("key_word", keywordPath, 0);
        {
            final int ret = AiHelper.getInst().loadData(AbilityConstant.IVW_ID, customBuilder.build());
            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                Log.e(TAG, "open ivw error code ===> " + ret);
                HandlerUtil.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAbilityError(ret, new Throwable("open ivw error code" + ret));
                    }
                });
                return true;
            }
        }

        //指定加载设置的唤醒词，这里array中的index需要在上面设置的FSA语法文件中的index对应上
        //这里暂时只指定加载index == 0 的
        {
            final int ret = AiHelper.getInst().specifyDataSet(AbilityConstant.IVW_ID, "key_word", new int[]{0});
            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                Log.e(TAG, "open ivw specifyDataSet error code ===> " + ret);
                HandlerUtil.post(new Runnable() {
                    @Override
                    public void run() {
                        callback.onAbilityError(ret, new Throwable("open ivw specifyDataSet error"));
                    }
                });
                return true;
            }
        }
        //门限值就是唤醒得分  如果你设置了这个门限值是1000  那么你唤醒得分如果超过这个1000的话  是不会被唤醒的
        //0 1:100  => 0 为第一个唤醒词文件 1 为第二个唤醒词  100 为门限值， 多个唤醒词情况下用 | 分割，如'0 0:100|0 1:200'
        //demo这里就一个唤醒词文件，所以第一个参数为0
        //demo这里为了方便测试，所以唤醒词的门限值为一致的，可以根据业务需要设置不同的门限值
        StringBuilder nCmThresholdBuilder = new StringBuilder();
        for (int i = 0; i < keywordSize; i++) {
            nCmThresholdBuilder.append("0 " + i + ":" + 0 + "|");
        }
        AiRequest.Builder builder = AiRequest.builder();
        builder.param("wdec_param_nCmThreshold", nCmThresholdBuilder.toString()); //门限值	, 最小长度:0, 最大长度:1024
        builder.param("gramLoad", true);
        AiRequest params = builder.build();
        aiHandle = AiHelper.getInst().start(AbilityConstant.IVW_ID, params, null);

//        AiHelper.getInst().setLogInfo(LogLvl.INFO, 1, FileUtil.getDirPath() + "IvwLog");

        if (aiHandle != null && aiHandle.getCode() != AbilityConstant.ABILITY_SUCCESS_CODE) {
            final int ret = aiHandle.getCode();
            Log.e(TAG, "open ivw start error code ===> " + ret);
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    callback.onAbilityError(ret, new Throwable("open ivw start error"));
                }
            });
            return true;
        }
        return false;
    }


    /**
     * 停止命令词识别
     */
    public void stopAudioRecord() {
        Log.e(TAG, "ivw stopAudioRecord ==============");
        if (recorder != null && recorder.getStatus() == 0) {
            recorder.stopRecording();
        }
        if (aiHandle != null) {
            endAiHandle();
        }
    }

    /**
     * 手动结束会话
     */
    private void endAiHandle() {
        final int ret = AiHelper.getInst().end(aiHandle);
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                if (ret == AbilityConstant.ABILITY_SUCCESS_CODE) {
                    callback.onAbilityEnd();
                } else {
                    callback.onAbilityError(ret, new Throwable("aiHandle end error"));
                }
            }
        });
        aiHandle = null;
        hadStarted = false;
    }

    /**
     * 写入音频数据
     */
    private void writeData(byte[] audio) {
        if (aiHandle == null) {
            return;
        }
        synchronized (lockArray) {
            AiRequest.Builder dataBuilder = AiRequest.builder();
            dataBuilder.audio("wav", audio);
            int ret = AiHelper.getInst().write(dataBuilder.build(), aiHandle);
            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                //写入失败，暂停录音
                if (aiHandle != null) {
                    endAiHandle();
                }
                Log.e(TAG, "writeData is error => " + ret);
            } else {
                ret = AiHelper.getInst().read(AbilityConstant.IVW_ID, aiHandle);
                if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                    Log.e(TAG, "read error code => " + ret);
                    if (aiHandle != null) {
                        endAiHandle();
                    }
                }
            }
        }
    }

    /**
     * audioRecorder 回调
     */

    @SuppressLint("MissingPermission")
    @Override
    public void onStartRecord() {
        Log.e(TAG, "onStartRecord===>");
    }

    @Override
    public void onPauseRecord() {
        Log.e(TAG, "onPauseRecord===>");
    }

    @Override
    public void onResumeRecord() {
        Log.e(TAG, "onResumeRecord===>");
    }

    @Override
    public void onRecordProgress(byte[] data, int sampleSize, int volume) {
        if (volume > 0) {
            Log.e(TAG, "ivw onRecordProgress===>" + sampleSize + "=" + volume);
        }
        writeData(data);
    }

    @Override
    public void onStopRecord(File output) {
        if (output != null) {
            Log.e(TAG, "onStopRecord===>" + output.getAbsolutePath());
        }
    }

    /**
     * 能力输出回调结果
     *
     * @param handleID     会话ID
     * @param usrContext   用户自定义标识
     * @param responseData List<AiResponse> 是 能力执行结果
     */
    @Override
    public void onResult(int handleID, List<AiResponse> responseData, Object usrContext) {
        List<AiResponse> esrData = responseData;
        if (esrData == null) {
            return;
        }
        if (esrData.isEmpty()) {
            return;
        }
        Log.e(
                TAG,
                "onResult:handleID:" + handleID + " : " + esrData.size() + " usrContext: " + usrContext
        );
        for (AiResponse item : esrData) {
            final String tempKey = item.getKey();
            try {
                final String tempValue = new String(item.getValue(), "utf-8");
                if (tempKey.contains("func_wake_up") || tempKey.contains("func_pre_wakeup")) {
                    HandlerUtil.post(new Runnable() {
                        @Override
                        public void run() {
                            callback.onAbilityResult(tempKey + ": \n" + tempValue);
                        }
                    });
                }
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }

        }
        if (esrData.get(0).getStatus() == AiStatus.END.getValue()) {
            //停止recorder播放
            stopAudioRecord();
        }
    }

    /**
     * 能力输出事件回调
     *
     * @param handleID   会话ID
     * @param event      0=未知;1=开始;2=结束;3=超时;4=进度
     * @param usrContext Object 用户自定义标识
     * @param eventData  List<AiResponse>  事件消息数据
     *                   <p>
     *                   >>>> 注意啦：这里语音识别、ivw唤醒不会执行该事件回调 <<<<
     */
    @Override
    public void onEvent(int handleID, int event, List<AiResponse> eventData, Object usrContext) {
    }

    /**
     * 能力输出失败回调
     *
     * @param handleID   会话ID
     * @param err        错误码
     * @param usrContext Object 用户自定义标识
     * @param msg        错误描述
     */
    @Override
    public void onError(int handleID, int err, String msg, Object usrContext) {
        final String tips = "onError==>,ERROR::" + msg + ",err code:" + err;
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                callback.onAbilityError(err, new Throwable(tips));
            }
        });
        Log.e(TAG, tips);
    }


    /**
     * 所有能力在退出的时候需要手动去释放会话
     * AiHelper.getInst().end(aiHandle)
     */
    public void destroy() {
        if (recorder != null) {
            recorder.stopRecording();
        }
        if (aiHandle != null) {
            endAiHandle();
        }
    }
}
