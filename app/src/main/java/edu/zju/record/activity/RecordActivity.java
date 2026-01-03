package edu.zju.record.activity;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import edu.zju.record.R;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.ifly.media.PcmAudioPlayer;
import edu.zju.record.listener.DialogClickListener;
import edu.zju.record.service.RecordingService;
import edu.zju.record.util.Common;
import edu.zju.record.util.HandlerUtil;
import edu.zju.record.util.MediaPlayerUtil;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.SoundPoolUtils;
import edu.zju.record.util.StringUtil;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.widget.RecordDialog;

public class RecordActivity extends BaseActivity implements View.OnClickListener {
    private TextView tvPlayTts;
    private TextView tvPlayRecord;
    private TextView tvRecord;
    private TextView tvPre;
    private TextView tvNext;

    private WordBean wordBean;
    private FileViewBean fileViewBean;
    private int index;
    private List<RecordBean> recordBeanList = new ArrayList<>();
    private RecordDialog recordDialog;
    private long currentTime;

    private final String COMMAND_PLAY_TTS = "播放原文";
    private final String COMMAND_SELECT_RECORD = "候选音频选择";
    private final String COMMAND_SELECT_RECORD2 = "录音选择";
    private final String COMMAND_START_RECORD = "开始录音";
    private final String COMMAND_START_RECORD2 = "开始录制";
    private final String COMMAND_WORD_PRE = "上一句";
    private final String COMMAND_WORD_NEXT = "下一句";
    private final String COMMAND_COMPOSE = "合成";
    private final String COMMAND_COMPOSE2 = "合成录音";

    private boolean isFirst;
    private boolean isReading;

    @Override
    int getLayoutRes() {
        return R.layout.activity_record;
    }

    @Override
    void initView() {
        tvPlayTts = findViewById(R.id.tv_play_tts);
        tvPlayRecord = findViewById(R.id.tv_play_record);
        tvRecord = findViewById(R.id.tv_record);
        tvPre = findViewById(R.id.tv_word_pre);
        tvNext = findViewById(R.id.tv_word_next);
    }

    @Override
    void initData() {
        tvPlayTts.setOnClickListener(this);
        tvPlayRecord.setOnClickListener(this);
        tvRecord.setOnClickListener(this);
        tvPre.setOnClickListener(this);
        tvNext.setOnClickListener(this);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getSerializableExtra(Common.INTENT_KEY_FILE);
            index = intent.getIntExtra(Common.INTENT_KEY_INDEX, 0);
        }
        tvPre.setEnabled(index != 0);
        if (index < fileViewBean.total - 1) {
            tvNext.setText(getString(R.string.word_next));
        } else {
            tvNext.setText(getString(R.string.app_compose));
        }
        tvPlayTts.setContentDescription(String.format("播放第%d句原文", (index + 1)));

        Common.setFocusView(tvPlayTts);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Common.ACTION_RECORD_FINISH);
        registerReceiver(recordReceiver, filter);

        tvRecord.post(new Runnable() {
            @Override
            public void run() {
                if (tvRecord != null && tvRecord.getParent() instanceof ViewGroup) {
                    ((ViewGroup) tvRecord.getParent()).setAccessibilityDelegate(new View.AccessibilityDelegate() {
                        @Override
                        public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
                            if ((event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED ||
                                    event.getEventType() == AccessibilityEvent.TYPE_VIEW_FOCUSED
                            ) && child != tvRecord || (event.getEventType() == AccessibilityEvent.TYPE_VIEW_CLICKED ||
                                    event.getEventType() == AccessibilityEvent.TYPE_VIEW_CONTEXT_CLICKED)) {
                                MediaPlayerUtil.getInstance().stop();
                            }
                            return super.onRequestSendAccessibilityEvent(host, child, event);
                        }
                    });
                }
            }
        });
    }

    @Override
    void getData() {
        ThreadUtil.execute(new Runnable() {
            @Override
            public void run() {
                if (fileViewBean != null) {
                    final List<WordBean> list = getDatabase().wordDao().getAll(fileViewBean.fileId);
                    if (list != null && list.size() > index) {
                        wordBean = list.get(index);
                        if (wordBean.status == Common.STATUS_DEFAULT) {
                            isFirst = true;
                            wordBean.status = Common.STATUS_HAD_READ;
                            getDatabase().wordDao().updateBean(wordBean);
                        } else {
                            isFirst = false;
                        }
                        final List<RecordBean> recordBeans = getDatabase().recordDao().getAll(wordBean.wordId);
                        recordBeanList.clear();
                        if (recordBeans != null) {
                            recordBeanList.addAll(recordBeans);
                        }
                        if (tvPlayRecord != null) {
                            tvPlayRecord.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvPlayRecord.setEnabled(recordBeanList.size() > 0);
                                }
                            });
                        }
                        if (tvRecord != null) {
                            tvRecord.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (tvRecord != null) {
                                        tvRecord.setText(isFirst ? "首次录音" : "再次录音");
                                    }
                                }
                            });
                        }
                    }
                }
            }
        });
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_RECORD;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_RECORD;
    }

    @Override
    List<String> getCommandList() {
        List<String> result = new ArrayList<>(Arrays.asList(COMMAND_PLAY_TTS, COMMAND_SELECT_RECORD, COMMAND_SELECT_RECORD2,
                COMMAND_START_RECORD, COMMAND_START_RECORD2, COMMAND_WORD_PRE, COMMAND_WORD_NEXT, COMMAND_COMPOSE, COMMAND_COMPOSE2));
        result.addAll(Common.COMMON_COMMAND_LIST);
        return result;
    }

    @Override
    void onCommand(String command) {
        switch (command) {
            case COMMAND_PLAY_TTS:
                playTts();
                break;
            case COMMAND_SELECT_RECORD:
            case COMMAND_SELECT_RECORD2:
                openRecord();
                break;
            case COMMAND_START_RECORD:
            case COMMAND_START_RECORD2:
                onRecord();
                break;
            case COMMAND_WORD_PRE:
                getWordPre();
                break;
            case COMMAND_WORD_NEXT:
                getWordNext();
                break;
            case COMMAND_COMPOSE:
            case COMMAND_COMPOSE2:
                composeRecord();
                break;
            default:
                break;
        }
    }

    @Override
    int getTitleRes() {
        return R.string.word_record_title;
    }

    @Override
    String getPreTitle() {
        return (index + 1) + "/" + fileViewBean.total;
    }

    @Override
    public void onClick(View view) {
        TtsUtil.getInstance().stop();
        switch (view.getId()) {
            case R.id.tv_play_tts:
                playTts();
                break;
            case R.id.tv_play_record:
                openRecord();
                break;
            case R.id.tv_record:
                onRecord();
                break;
            case R.id.tv_word_pre:
                getWordPre();
                break;
            case R.id.tv_word_next:
                if (index < fileViewBean.total - 1) {
                    getWordNext();
                } else {
                    composeRecord();
                }
                break;
            default:
                break;
        }
    }

    private void changeStatus(boolean enable) {
        if (tvTitle != null) {
            tvTitle.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        if (ivBack != null) {
            ivBack.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        tvNext.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tvPre.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tvPlayRecord.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tvRecord.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    private void playTts() {
        if (tvPlayTts != null && wordBean != null) {
            changeStatus(false);
            if (!isReading) {
                isReading = true;
                tvPlayTts.setText(R.string.app_play_tts_stop);
                tvPlayTts.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        TtsUtil.getInstance().speak(RecordActivity.this, StringUtil.getShowWordTxt(wordBean.content), new PcmAudioPlayer.PcmPlayerListener() {
                            @Override
                            public void onError(Throwable error) {
                                isReading = false;
                                tvPlayTts.setText(R.string.app_play_tts);
                                changeStatus(true);
                            }

                            @Override
                            public void onPaused() {

                            }

                            @Override
                            public void onResume() {

                            }

                            @Override
                            public void onPercent(int percent) {

                            }

                            @Override
                            public void onStoped() {
                                isReading = false;
                                SoundPoolUtils.getInstance().playEnd();
                                tvPlayTts.setText(R.string.app_play_tts);
                                changeStatus(true);
                            }
                        });
                    }
                }, Common.TIME_SLEEP_LENGTH);
            } else {
                isReading = false;
                tvPlayTts.setText(R.string.app_play_tts);
                TtsUtil.getInstance().stop();
                changeStatus(true);
            }
        }
    }

    private void openRecord() {
        if (recordBeanList.size() == 0) {
            return;
        }
        Intent intent = new Intent(this, SelectActivity.class);
        intent.putExtra(Common.INTENT_KEY_WORD, wordBean);
        startActivity(intent);
    }

    //根据是否已经开始录音开启服务以及谷歌自带的计时器
    private void onRecord() {
        if (System.currentTimeMillis() - currentTime < 2000) {
            return;
        }
        currentTime = System.currentTimeMillis();
        Intent intent = new Intent(this, RecordingService.class);
//        TextToSpeechUtil.getInstance().speak(this, "开始录音");
        File folder = new File(this.getCacheDir() + File.separator + wordBean.wordId);
        if (!folder.exists()) {
            folder.mkdir();
        }
        intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
        intent.putExtra(Common.INTENT_KEY_WORD, wordBean);

        if (recordDialog == null) {
            recordDialog = new RecordDialog(this, new DialogClickListener() {
                @Override
                public void onClickBtn(int position) {
                    if (position == 1) {
                        stopRecord();
                    }
                }
            }, StringUtil.getShowWordTxt(wordBean.content));
            recordDialog.setOnShowListener(new DialogInterface.OnShowListener() {
                @Override
                public void onShow(DialogInterface dialogInterface) {
                    startService(intent);

                    if (tvRecord != null) {
                        isFirst = false;
                        tvRecord.post(new Runnable() {
                            @Override
                            public void run() {
                                if (tvRecord != null) {
                                    tvRecord.setText(isFirst ? "首次录音" : "再次录音");
                                }
                            }
                        });
                    }
                }
            });
        }
        recordDialog.show();
    }

    private void stopRecord() {
        if (recordDialog != null && recordDialog.isShowing()) {
            Intent intent = new Intent(RecordActivity.this, RecordingService.class);
            stopService(intent);
            SoundPoolUtils.getInstance().playEnd();
            recordDialog.dismiss();
            HandlerUtil.postDelayed(new Runnable() {
                @Override
                public void run() {
                    getData();
                }
            }, 500);
        }
    }

    private void getWordPre() {
        Intent intent = new Intent(this, RecordActivity.class);
        intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
        intent.putExtra(Common.INTENT_KEY_INDEX, index - 1);
        startActivity(intent);
        finish();
    }

    private void getWordNext() {
        if (index < fileViewBean.total - 1) {
            Intent intent = new Intent(this, RecordActivity.class);
            intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
            intent.putExtra(Common.INTENT_KEY_INDEX, index + 1);
            startActivity(intent);
            finish();
        } else {
            Intent intent = new Intent(this, ListenActivity.class);
            intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
            startActivity(intent);
        }
    }

    private void composeRecord() {
        Intent intent = new Intent(this, ListenActivity.class);
        intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(recordReceiver);
    }

    private final BroadcastReceiver recordReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null) {
                String path = intent.getStringExtra(Common.INTENT_KEY_PATH);
                if (!TextUtils.isEmpty(path)) {
                    MediaPlayerUtil.getInstance().play(path);

                    Common.setFocusView(tvRecord);
                }
            }
        }
    };
}
