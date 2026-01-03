package edu.zju.record.service;

import android.annotation.SuppressLint;
import android.app.Service;
import android.content.Intent;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.media.SoundPool;
import android.os.IBinder;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.database.AppDatabase;
import edu.zju.record.util.Common;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.HandlerUtil;
import edu.zju.record.util.SharedPreferencesUtil;
import edu.zju.record.util.SoundPoolUtils;
import edu.zju.record.util.ThreadUtil;

public class RecordingService extends Service {
    private String mFileName;
    private String mFilePath;

    private MediaRecorder mRecorder;
    private long startTime;
    private FileViewBean fileViewBean;
    private WordBean wordBean;

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getSerializableExtra(Common.INTENT_KEY_FILE);
            wordBean = (WordBean) intent.getSerializableExtra(Common.INTENT_KEY_WORD);
        }
        long time;
        try {
            String tim = (String) SharedPreferencesUtil.get(this, Common.KEY_TIME, Common.VALUE_TIME_DEFAULT);
            time = Math.round(Float.parseFloat(tim) * 1000);
        } catch (Exception e) {
            time = 1000;
        }
        HandlerUtil.postDelayed(new Runnable() {
            @Override
            public void run() {
                SoundPoolUtils.getInstance().playStart(() -> startRecording());
            }
        }, time);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        if (mRecorder != null) {
            stopRecording();
        }
        super.onDestroy();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    // 开始录音
    public void startRecording() {
        startTime = System.currentTimeMillis();
        setFileNameAndPath();
        System.out.println("startrecord");
        mRecorder = new MediaRecorder();
        mRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        mRecorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4); //录音文件保存的格式，这里保存为 mp4
        mRecorder.setOutputFile(mFilePath); // 设置录音文件的保存路径
        mRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC);
        mRecorder.setAudioChannels(1);
        // 设置录音文件的清晰度
        mRecorder.setAudioSamplingRate(44100);
        mRecorder.setAudioEncodingBitRate(192000);

        try {
            mRecorder.prepare();
            mRecorder.start();
            startTime = System.currentTimeMillis();
        } catch (IOException e) {

        }
    }

    // 设置录音文件的名字和保存路径
    public void setFileNameAndPath() {
        @SuppressLint("SimpleDateFormat")
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        mFileName = simpleDateFormat.format(new Date(startTime)) + Common.VALUE_RECORD_TYPE;
        mFilePath = FileUtil.getRecordPath(this) + wordBean.wordId + File.separator + mFileName;
        System.out.println("文件路径：" + mFilePath);
        try {
            File file = new File(FileUtil.getRecordPath(this) + wordBean.wordId);
            if (!file.exists()) {
                file.mkdirs();
            }
            File outFile = new File(mFilePath);
            if (!outFile.exists()) {
                outFile.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // 停止录音
    public void stopRecording() {
        long length = System.currentTimeMillis() - startTime;
        try {
            mRecorder.stop();
        } catch (IllegalStateException e) {
            // TODO 如果当前java状态和jni里面的状态不一致，
            //e.printStackTrace();
            mRecorder = null;
            mRecorder = new MediaRecorder();
        }
        mRecorder.release();
        final RecordBean bean = new RecordBean();
        bean.recordId = "record" + startTime;
        bean.wordId = wordBean.wordId;
        bean.length = length;
        bean.path = mFilePath;
        bean.addTime = startTime;
        bean.name = mFileName;
        bean.status = Common.STATUS_COMPLETE;
        ThreadUtil.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    List<RecordBean> recordBeanList = AppDatabase.getInstance(RecordingService.this).recordDao().getAll(bean.wordId);
                    for (RecordBean bean : recordBeanList) {
                        bean.status = Common.STATUS_DEFAULT;
                    }
                    AppDatabase.getInstance(RecordingService.this).recordDao().updateBean(recordBeanList);
                    AppDatabase.getInstance(RecordingService.this).recordDao().insertBean(bean);
                    wordBean.status = Common.STATUS_COMPLETE;
                    AppDatabase.getInstance(RecordingService.this).wordDao().updateBean(wordBean);

                    List<WordBean> wordBeanList = AppDatabase.getInstance(RecordingService.this).wordDao().getAll(fileViewBean.fileId);
                    boolean isAll = true;
                    for (WordBean bean1 : wordBeanList) {
                        if (bean1.status != Common.STATUS_COMPLETE) {
                            isAll = false;
                            break;
                        }
                    }
                    if (isAll) {
                        FileBean fileBean = AppDatabase.getInstance(RecordingService.this).fileDao().getBean(fileViewBean.fileId);
                        fileBean.status = Common.STATUS_COMPLETE;
                        AppDatabase.getInstance(RecordingService.this).fileDao().updateBean(fileBean);
                    }

                    Intent intent = new Intent(Common.ACTION_RECORD_FINISH);
                    intent.putExtra(Common.INTENT_KEY_PATH, mFilePath);
                    sendBroadcast(intent);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        mRecorder = null;
    }
}