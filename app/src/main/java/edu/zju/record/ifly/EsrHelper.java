package edu.zju.record.ifly;

import android.annotation.SuppressLint;
import android.os.Environment;
import android.util.Log;

import com.iflytek.aikit.core.AiHandle;
import com.iflytek.aikit.core.AiHelper;
import com.iflytek.aikit.core.AiListener;
import com.iflytek.aikit.core.AiRequest;
import com.iflytek.aikit.core.AiResponse;
import com.iflytek.aikit.core.AiStatus;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import edu.zju.record.ifly.media.audio.AudioRecorder;
import edu.zju.record.ifly.media.audio.RecorderCallback;
import edu.zju.record.listener.AbilityCallback;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.HandlerUtil;

public class EsrHelper implements RecorderCallback, AiListener {

    private final String TAG = getClass().getSimpleName();
    private AbilityCallback callBack;
    private AudioRecorder recorder;

    public EsrHelper(AbilityCallback callBack) {
        recorder = AudioRecorder.getInstance();
        recorder.init();
        recorder.setRecorderCallback(EsrHelper.this);
        AiHelper.getInst().registerListener(AbilityConstant.ESR_ID, this);
        this.callBack = callBack;
    }

    private byte[] lockArray = new byte[0];

    //会话对象
    private AiHandle aiHandle = null;

    private AtomicBoolean isInit = new AtomicBoolean(false);


    private boolean initEngine() {
        AiRequest.Builder engineBuilder = AiRequest.builder();
        //解码类型 fsa:命令词, wfst:wfst解码, wfst_fsa:混合解 是 码
        engineBuilder.param("decNetType", "fsa");
        //fsa惩罚分数 最小值:0, 最大值:10
        engineBuilder.param("punishCoefficient", 0.0);
        //选择加载wfst资源 0中文，1英文
        engineBuilder.param("wfst_addType", 0);
        //初始化引擎
        int ret = AiHelper.getInst().engineInit(AbilityConstant.ESR_ID, engineBuilder.build());
        Log.e(TAG, "引擎初始化结果：" + ret);
        if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    callBack.onAbilityError(ret, new Throwable("引擎初始化结果 ===> " + ret));
                }
            });
            return false;
        }
        return true;
    }

    /**
     * 切换资源的时候需要做引擎的逆初始化操作
     */
    public void changeEngineResource() {
        isInit.set(false);
        unloadResource();
        engineUnInit();
    }


    /**
     * 逆初始化
     */
    public void engineUnInit() {
        //这里考虑到语种切换，所以每次初始化时候 ，先逆初始化引擎id
        AiHelper.getInst().engineUnInit(AbilityConstant.ESR_ID);
    }

    /**
     * esr资源存放目录
     */
    private String workDir() {
        return FileUtil.getWorkDirPath() + "/esr";
    }

    /**
     * 开始命令词识别
     */
    @SuppressLint("MissingPermission")
    public void startAudioRecord() {
        if (initParams()) {
            return;
        }
        recorder.setRecorderCallback(EsrHelper.this);
        recorder.setStatus(1);
        recorder.startRecording();
//        callBack.onAbilityBegin();
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                callBack.onAbilityBegin();
            }
        });
    }

    private boolean initParams() {
        initEngine();
        if (!isInit.get() || aiHandle == null) {

            isInit.set(true);
            //在不切换语种的情况下，如何需要重新设置命令词，需要卸载之前的命令词，再去加载新的命令词
            unloadResource();
        }
        AiRequest.Builder customBuilder = AiRequest.builder();
        //设置FSA语法资源
        String fsaDir = workDir() + "/cn_fsa";
        //语法资源可以设置多个，通过index来区别
        for (int i = 0; i < EsrTestData.EsrFsaEnum.values().length; i++) {
            EsrTestData.EsrFsaEnum esrFsaEnum = EsrTestData.EsrFsaEnum.values()[i];
            customBuilder.customText(
                    "FSA",
                    fsaDir + "/" + esrFsaEnum.path,
                    i
            );
        }

        final int ret = AiHelper.getInst().loadData(AbilityConstant.ESR_ID, customBuilder.build());
        if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
            Log.e(TAG, "open esr error code ===> $ret");
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    callBack.onAbilityError(ret, new Throwable("open esr error code"));
                }
            });
            return true;
        }

        //指定加载设置的FSA语法文件，这里array中的index需要在上面设置的FSA语法文件中的index对应上
        //这里暂时只指定加载index == 0 和 index == 1的， index= 2暂时不加载
        final int ret2 = AiHelper.getInst().specifyDataSet(
                AbilityConstant.ESR_ID,
                "FSA",
                new int[]{0}
        );
        if (ret2 != AbilityConstant.ABILITY_SUCCESS_CODE) {
            Log.e(TAG, "open esr specifyDataSet error code ===> " + ret2);
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    callBack.onAbilityError(ret2, new Throwable("open esr specifyDataSet error"));
                }
            });
            return true;
        }
        AiRequest.Builder paramBuilder = AiRequest.builder();
//        paramBuilder.param("languageType", 0);//0:中文, 1:英文
//        paramBuilder.param("vadEndGap", 70); //子句分割时间间隔，中文建议60，英文建议75
//        paramBuilder.param("vadOn", true);
//        paramBuilder.param("beamThreshold", 20); //解码控制beam的阈值，中文建议20，英文建议25
//        paramBuilder.param("hisGramThreshold", 3000); //解码Gram阈值，建议值3000
//        paramBuilder.param("vadLinkOn", false);
//        paramBuilder.param("vadSpeechEnd", 80);
//        paramBuilder.param("vadResponsetime", 1000);//1000
//        paramBuilder.param("postprocOn", false);//后处理开关
        paramBuilder.param("languageType", 0);//0:中文, 1:英文
        paramBuilder.param("vadEndGap", 60); //子句分割时间间隔，中文建议60，英文建议75
        paramBuilder.param("vadOn", true);
        paramBuilder.param("beamThreshold", 20); //解码控制beam的阈值，中文建议20，英文建议25
        paramBuilder.param("hisGramThreshold", 3000); //解码Gram阈值，建议值3000
        paramBuilder.param("vadLinkOn", false);
        paramBuilder.param("vadSpeechEnd", 80);
        paramBuilder.param("vadResponsetime", 1000);
        paramBuilder.param("postprocOn", false);//后处理开关
        aiHandle = AiHelper.getInst().start(AbilityConstant.ESR_ID, paramBuilder.build(), null);
        if (aiHandle != null && aiHandle.getCode() != AbilityConstant.ABILITY_SUCCESS_CODE) {
            final int ret3 = aiHandle.getCode();
            Log.e(TAG, "open esr start error code ===> " + ret3);
            HandlerUtil.post(new Runnable() {
                @Override
                public void run() {
                    callBack.onAbilityError(ret3, new Throwable("open esr start error"));
                }
            });
            return true;
        }
        return false;
    }


    /**
     * 切换资源(比如发音人等等的情况下)需要卸载之前加载的资源
     */
    private void unloadResource() {
        for (int i = 0; i < EsrTestData.EsrFsaEnum.values().length; i++) {
            AiHelper.getInst().unLoadData(AbilityConstant.ESR_ID, "FSA", i);
        }
    }


    /**
     * 停止命令词识别
     */
    public void stopAudioRecord() {
        if (recorder != null && recorder.getStatus() == 1) {
            recorder.stopRecording();
        }
        if (aiHandle != null) {
            endAiHandle();
        }
        IvwUtil.getInstance().startIvw();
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
                    callBack.onAbilityEnd();
                } else {
                    callBack.onAbilityError(ret, new Throwable("aiHandle end error"));
                }
            }
        });
        aiHandle = null;
    }

    /**
     * 写入音频数据
     *
     * @param status 送入的数据的状态，告诉引擎送入的首帧数据、中间数据、还是尾帧
     */
    private void writeData(byte[] audio, AiStatus status) {
        if (aiHandle == null) {
            return;
        }
        synchronized (lockArray) {
            AiRequest.Builder dataBuilder = AiRequest.builder();
            dataBuilder.status(status);
            dataBuilder.audio("audio", audio);
            int ret = AiHelper.getInst().write(dataBuilder.build(), aiHandle);
            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                //写入失败，暂停录音
                if (aiHandle != null) {
                    endAiHandle();
                }
                Log.e(TAG, "writeData is error => " + ret);
            } else {
                ret = AiHelper.getInst().read(AbilityConstant.ESR_ID, aiHandle);
                if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                    Log.e(TAG, "read error code => " + ret);
                    if (aiHandle != null) {
                        endAiHandle();
                    }
                }
            }
        }
    }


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
            Log.e(TAG, "ESR onRecordProgress===>" + sampleSize + "=" + volume);
        }
        AiStatus status = AiStatus.BEGIN;
        writeData(data, status);
    }

    @Override
    public void onStopRecord(File output) {
        if (output != null) {
            Log.e(TAG, "onStopRecord===>" + output.getAbsolutePath());
            IvwUtil.getInstance().startIvw();
        }
    }

    @Override
    public void onResult(int i, List<AiResponse> list, Object o) {
        List<AiResponse> esrData = list;
        if (esrData == null) {
            return;
        }
        if (esrData.isEmpty()) {
            return;
        }
        Log.e(
                TAG,
                "onResult:handleID:" + i + " : " + list.size() + " usrContext: " + o
        );
        for (AiResponse item : esrData) {
            final String tempKey = item.getKey();
            try {
                final String tempValue = new String(item.getValue(), "GBK");
                Log.e("========", "待识别命令词:" + tempValue + " ========" + tempKey);
                if (tempKey.contains("plain")) {
                    HandlerUtil.post(new Runnable() {
                        @Override
                        public void run() {
                            callBack.onAbilityResult(tempValue);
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

    @Override
    public void onEvent(int i, int i1, List<AiResponse> list, Object o) {

    }

    @Override
    public void onError(int i, int i1, String s, Object o) {
        String tips = "onError==>,ERROR::" + s + ",err code:" + i1;
        HandlerUtil.post(new Runnable() {
            @Override
            public void run() {
                callBack.onAbilityError(i1, new Throwable(tips));
            }
        });
        Log.e(TAG, tips);
    }


    /**
     * 先结束会话 AiHelper.getInst().end(aiHandle)
     * 再去卸载资源  AiHelper.getInst().unLoadData(xxx)
     * 最后再去 逆初始化引擎 AiHelper.getInst().engineUnInit(AbilityConstant.ESR_ID)
     */
    public void destroy() {
        if (recorder != null) {
            recorder.stopRecording();
        }
        if (aiHandle != null) {
            endAiHandle();
        }
        unloadResource();
        engineUnInit();
    }
}
