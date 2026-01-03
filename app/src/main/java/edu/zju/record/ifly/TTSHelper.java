package edu.zju.record.ifly;

import android.content.Context;
import android.media.AudioManager;
import android.util.Log;

import com.iflytek.aikit.core.AiHandle;
import com.iflytek.aikit.core.AiHelper;
import com.iflytek.aikit.core.AiListener;
import com.iflytek.aikit.core.AiRequest;
import com.iflytek.aikit.core.AiResponse;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import edu.zju.record.App;
import edu.zju.record.ifly.media.PcmAudioPlayer;

public class TTSHelper implements AiListener {
    private final String TAG = getClass().getSimpleName();
    private String engineId;
    private PcmAudioPlayer.PcmPlayerListener pcmPlayerCallback;
    private PcmAudioPlayer audioPlayer;
    //    private File pcmFile;
    private String lastText;

    public TTSHelper(String engineId, PcmAudioPlayer.PcmPlayerListener pcmPlayerCallback) {
        this.engineId = engineId;
        this.pcmPlayerCallback = pcmPlayerCallback;
        audioPlayer = new PcmAudioPlayer(App.CONTEXT);
        //创建合成的PCM文件
//        pcmFile = createNewFile();
        //能力回调
        AiHelper.getInst().registerListener(engineId, this);
    }

    public void setPcmPlayerCallback(PcmAudioPlayer.PcmPlayerListener callback) {
        this.pcmPlayerCallback = callback;
    }


    private Map<String, Object> ttsParamsMap = new HashMap<>();

    //会话对象
    private AiHandle aiHandle = null;

    private AtomicInteger totalPercent = new AtomicInteger(100);


    private byte[] cacheArray = null;
    private byte[] lockArray = new byte[0];

//    private File createNewFile() {
//        File file = new File(App.CONTEXT.getExternalCacheDir(), "ttsAudio.pcm");
//        if (file.exists()) {
//            file.delete();
//        }
//        return file;
//    }

    /**
     * 获取合成PCM数据缓存
     */
    private byte[] getCacheArray() {
        synchronized (lockArray) {
            return cacheArray;
        }
    }

    /**
     * 设置合成PCM数据缓存
     */
    private void setCacheArray(byte[] cacheArray) {
        synchronized (lockArray) {
            this.cacheArray = cacheArray;
        }
    }

    /**
     * 设置发音人
     */
    public void setVCN(String vcn) {
        Log.i(TAG, "设置发音人==>" + vcn);
        ttsParamsMap.put("vcn", vcn);
        if (engineId == AbilityConstant.TTS_ID) {
            return;

        }
        switch (vcn) {
            case "xiaoyan":
            case "xiaofeng": {
                ttsParamsMap.put("language", 1);
                break;
            }
            case "catherine": {
                ttsParamsMap.put("language", 2);
            }
        }
    }

    /**
     * 设置发音人语速
     */
    public void setSpeed(int speed) {
        Log.i(TAG, "设置发音人语速==>" + speed);
        ttsParamsMap.put("speed", speed);
    }

    /**
     * 设置发音人音调
     */
    public void setPitch(int pitch) {
        Log.i(TAG, "设置发音人音调==>" + pitch);
        ttsParamsMap.put("pitch", pitch);
    }

    /**
     * 设置发音人音量
     */
    public void setVolume(int volume) {
        Log.i(TAG, "设置发音人音量==>" + volume);
        if (volume < 40) {
            volume = 40;
        }
        ttsParamsMap.put("volume", volume);
    }

    public void setCurVolume() {
        try {
            AudioManager audioManager = (AudioManager) App.CONTEXT.getSystemService(Context.AUDIO_SERVICE);
            int cur = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int volume = (int) (cur * 100f / max);
            if (volume < 50) {
                volume = 50;
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (int) (50 * max / 100f), 0);
            }
            setVolume(volume);
        } catch (Exception e) {
            setVolume(50);
        }
    }

    /**
     * 开始合成并播放语音
     */
    public void startSpeaking(String text) {
        lastText = text;
        setCurVolume();
        {
            final int ret = AiHelper.getInst().engineInit(engineId);
            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
                Log.w(TAG, "open ivw error code ===> " + ret);
//                HandlerUtil.post(new Runnable() {
//                    @Override
//                    public void run() {
//                        callBack.onAbilityError(ret, new Throwable("TTS引擎初始化失败"));
//                    }
//                });
                return;
            }
        }
        setCacheArray(null);
        totalPercent.set(text.length());
        if (aiHandle != null) {
            AiHelper.getInst().end(aiHandle);
        }
        AiRequest.Builder paramBuilder = AiRequest.builder().param("rdn", 0)
                .param("reg", 0)
                .param("textEncoding", "UTF-8");  //可选参数，文本编码格式，默认为65001，UTF8格式
        for (String key : ttsParamsMap.keySet()) {
            if (ttsParamsMap.get(key) instanceof Integer) {
                paramBuilder.param(key, Integer.parseInt(ttsParamsMap.get(key).toString()));
            } else {
                paramBuilder.param(key, ttsParamsMap.get(key).toString());
            }
        }
        //启动会话
        aiHandle = AiHelper.getInst().start(engineId, paramBuilder.build(), null);
        if (aiHandle != null && aiHandle.getCode() != AbilityConstant.ABILITY_SUCCESS_CODE) {
            Log.w(TAG, "启动会话失败");
//            callBack.onAbilityError(aiHandle.getCode(), new Throwable("启动会话失败"));
            return;
        }
        // 构建写入数据
        AiRequest.Builder dataBuilder = AiRequest.builder();
        dataBuilder.text("text", text);
        // 写入数据
        int ret = AiHelper.getInst().write(dataBuilder.build(), aiHandle);
        if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
            Log.w(TAG, "合成写入数据失败");
//            callBack.onAbilityError(ret, new Throwable("合成写入数据失败"));
            return;
        }
        Log.w(TAG, "合成写入成功");
    }

    /**
     * 能力输出回调
     *
     * @param handleID     会话ID
     * @param usrContext   用户自定义标识
     * @param responseData List<AiResponse> 是 能力执行结果
     */
    @Override
    public void onResult(int handleID, List<AiResponse> responseData, Object usrContext) {
        List<AiResponse> list = responseData;
        if (list == null) {
            list = new ArrayList<>();
        }
        if (list.isEmpty()) return;
        for (AiResponse aiResponse : list) {
            byte[] bytes = aiResponse.getValue();
            if (bytes == null) {
                continue;
            }
//            savePcm(pcmFile, bytes)
            if (cacheArray == null) {
                cacheArray = bytes;
            } else {
                byte[] resBytes = new byte[cacheArray.length + bytes.length];
                System.arraycopy(cacheArray, 0, resBytes, 0, cacheArray.length);
                System.arraycopy(bytes, 0, resBytes, cacheArray.length, bytes.length);
                cacheArray = resBytes;
//            audioPlayer.writeMemFile(bytes)
            }
        }
    }

//    private boolean savePcm(File file, byte[] data) {
//        if (file == null || data == null) {
//            return false;
//        }
//        try {
//            if (!file.exists()) {
//                file.createNewFile();
//            }
//            BufferedSink sink = Okio.buffer(Okio.appendingSink(file));
//            sink.write(data);
//            sink.flush();
//            sink.close();
//        } catch (IOException e) {
//            e.printStackTrace();
//            return false;
//        }
//        return true;
//    }

    /**
     * 能力输出回调
     *
     * @param handleID   会话ID
     * @param event      0=未知;1=开始;2=结束;3=超时;4=进度
     * @param usrContext Object 用户自定义标识
     * @param eventData  List<AiResponse>  事件消息数据
     */
    @Override
    public void onEvent(int handleID, int event, List<AiResponse> eventData, Object usrContext) {
        switch (event) {
//            case AiEvent.EVENT_START.ordinal(): {
            case 1: {
                //引擎计算开始
//                HandlerUtil.post(new Runnable() {
//                    @Override
//                    public void run() {
//                        callBack.onAbilityBegin();
//                    }
//                });
                audioPlayer.prepareAudio(new Runnable() {
                    @Override
                    public void run() {
                        Log.i(TAG, "开始播放");
                    }
                });
            }
            break;

//            case AiEvent.EVENT_PROGRESS.getValue(): {
            case 4: {
                //引擎计算中
            }
            break;
//            case AiEvent.EVENT_END.getValue(): {
            case 2: {
                //引擎计算结束
//                HandlerUtil.post(new Runnable() {
//                    @Override
//                    public void run() {
//                        callBack.onAbilityEnd();
//                    }
//                });
                if (getCacheArray() != null) {
                    audioPlayer.writeMemFile(getCacheArray());
                }
                audioPlayer.play(totalPercent.get(), pcmPlayerCallback);
            }
            break;

//            case AiEvent.EVENT_TIMEOUT.getValue(): {
            case 3: {
//                HandlerUtil.post(new Runnable() {
//                    @Override
//                    public void run() {
//                        //引擎超时
//                        callBack.onAbilityError(
//                                AbilityConstant.ABILITY_CUSTOM_UNKNOWN_CODE,
//                                new Throwable("引擎超时")
//                        );
//                    }
//                });
                startSpeaking(lastText);
            }
            break;
        }
    }

    public void pause() {
        audioPlayer.pause();
    }

    public void resume() {
        audioPlayer.resume();
    }

    public void stop() {
        if (aiHandle != null) {
            AiHelper.getInst().end(aiHandle);
        }
//        aiHandle = null;
//        pcmFile = createNewFile();
        audioPlayer.stop();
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
//        callBack.onAbilityError(err, new Throwable(msg != null ? msg : "能力输出失败"));
    }


    /**
     * 所有能力在退出的时候需要手动去释放会话
     * AiHelper.getInst().end(aiHandle)
     */
    public void destroy() {
        stop();
        audioPlayer.release();
    }
}
