//package edu.zju.record.ifly;
//
//import android.util.Log;
//
//import com.iflytek.aikit.core.AiHelper;
//import com.iflytek.aikit.core.AiRequest;
//import com.iflytek.aikit.core.AiStatus;
//
//import java.io.File;
//import java.util.concurrent.atomic.AtomicBoolean;
//
//import edu.zju.record.ifly.media.audio.RecorderCallback;
//import edu.zju.record.util.HandlerUtil;
//
//public class RecorderCallbackUtil implements RecorderCallback {
//    private final String TAG = "RecorderCallbackUtil";
//    private AtomicBoolean isIvwValue = new AtomicBoolean(true);
//
//    private static RecorderCallbackUtil util = new RecorderCallbackUtil();
//
//    public static RecorderCallbackUtil getInstance() {
//        return util;
//    }
//
//    public void setIsIvw(boolean isIvw) {
//        isIvwValue.set(isIvw);
//    }
//
//    @Override
//    public void onStartRecord() {
//        Log.i(TAG, "onStartRecord===>");
//    }
//
//    @Override
//    public void onPauseRecord() {
//        Log.i(TAG, "onPauseRecord===>");
//    }
//
//    @Override
//    public void onResumeRecord() {
//        Log.i(TAG, "onResumeRecord===>");
//    }
//
//    @Override
//    public void onRecordProgress(byte[] data, int sampleSize, int volume) {
//        if (volume > 0) {
//            Log.i(TAG, "ivw onRecordProgress===>" + sampleSize + "=" + volume);
//        }
//        if (isIvwValue.get()) {
//            writeData(data);
//        } else {
//            AiStatus status = AiStatus.BEGIN;
//            writeData(data, status);
//        }
//    }
//
//    @Override
//    public void onStopRecord(File output) {
//        if (output != null) {
//            Log.i(TAG, "onStopRecord===>" + output.getAbsolutePath());
//        }
//    }
//
//    /**
//     * 写入音频数据
//     *
//     * @param status 送入的数据的状态，告诉引擎送入的首帧数据、中间数据、还是尾帧
//     */
//    private void writeData(byte[] audio, AiStatus status) {
//        if (aiHandle == null) {
//            return;
//        }
//        synchronized (lockArray) {
//            AiRequest.Builder dataBuilder = AiRequest.builder();
//            dataBuilder.status(status);
//            dataBuilder.audio("audio", audio);
//            int ret = AiHelper.getInst().write(dataBuilder.build(), aiHandle);
//            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
//                //写入失败，暂停录音
//                endAiHandle();
//                Log.w(TAG, "writeData is error => " + ret);
//            } else {
//                ret = AiHelper.getInst().read(AbilityConstant.ESR_ID, aiHandle);
//                if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
//                    Log.w(TAG, "read error code => " + ret);
//                    endAiHandle();
//                }
//            }
//        }
//    }
//
//    /**
//     * 写入音频数据
//     */
//    private void writeData(byte[] audio) {
//        if (aiHandle == null) {
//            return;
//        }
//        synchronized (lockArray) {
//            AiRequest.Builder dataBuilder = AiRequest.builder();
//            dataBuilder.audio("wav", audio);
//            int ret = AiHelper.getInst().write(dataBuilder.build(), aiHandle);
//            if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
//                //写入失败，暂停录音
//                endAiHandle();
//                Log.w(TAG, "writeData is error => " + ret);
//            } else {
//                ret = AiHelper.getInst().read(AbilityConstant.IVW_ID, aiHandle);
//                if (ret != AbilityConstant.ABILITY_SUCCESS_CODE) {
//                    Log.w(TAG, "read error code => " + ret);
//                    endAiHandle();
//                }
//            }
//        }
//    }
//
//}
