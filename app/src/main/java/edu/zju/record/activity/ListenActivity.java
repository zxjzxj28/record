package edu.zju.record.activity;

import android.content.Intent;
import android.media.MediaPlayer;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.listener.DialogClickListener;
import edu.zju.record.util.Common;
import edu.zju.record.util.ComposeUtil;
import edu.zju.record.util.ComposeUtilNew;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.MediaPlayerUtil;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.StringUtil;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.widget.ListenDialog;
import edu.zju.record.widget.ListenWholeDialog;

public class ListenActivity extends BaseActivity implements View.OnClickListener {
    private TextView tvCurrent;
    private TextView tvOne;
    private TextView tvRecord;
    private TextView tvCompose;
    private TextView tvWhole;

    private ListenDialog listenDialog;
    private ListenWholeDialog wholeDialog;

    private FileViewBean fileViewBean;
    private List<WordBean> wordBeanList = new ArrayList<>();
    private List<RecordBean> recordBeanList = new ArrayList<>();
    private List<String> wordTagList = new ArrayList<>();
    private int currentItem;
    private final int CODE = 1002;

    private volatile String wholeFilePath;
    private boolean hadClickCheck;

    private final String COMMAND_COMPOSE = "合成";
    private final String COMMAND_COMPOSE2 = "合成录音";

    @Override
    int getLayoutRes() {
        return R.layout.activity_listen;
    }

    @Override
    void initView() {
        tvCurrent = findViewById(R.id.tv_current);
        tvOne = findViewById(R.id.tv_one);
        tvRecord = findViewById(R.id.tv_record);
        tvCompose = findViewById(R.id.tv_compose);
        tvWhole = findViewById(R.id.tv_whole);
    }

    @Override
    void initData() {
        tvOne.setOnClickListener(this);
        tvRecord.setOnClickListener(this);
        tvCompose.setOnClickListener(this);
        tvWhole.setOnClickListener(this);
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getExtras().getSerializable(Common.INTENT_KEY_FILE);
        }
        if (fileViewBean != null) {
            tvWhole.setEnabled(!TextUtils.isEmpty(fileViewBean.path));
            wholeFilePath = FileUtil.getWholeFilePath(fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15)));
        }
        tvRecord.setEnabled(false);
        Common.setFocusView(tvOne);
    }

    @Override
    void getData() {
        ThreadUtil.execute(new Runnable() {
            @Override
            public void run() {
                recordBeanList.clear();
                wordBeanList.clear();
                wordTagList.clear();
                List<WordBean> list = getDatabase().wordDao().getAll(fileViewBean.fileId);
                if (list != null) {
                    wordBeanList.addAll(list);
                    for (int i = 0; i < list.size(); i++) {
                        WordBean wordBean = list.get(i);
                        List<RecordBean> recordList = getDatabase().recordDao().getDone(wordBean.wordId);
                        if (recordList != null && recordList.size() > 0) {
                            recordBeanList.add(recordList.get(0));
                            addTagByWord(wordBean);
                        } else {
                            recordList = getDatabase().recordDao().getUn(wordBean.wordId);
                            if (recordList != null && recordList.size() > 0) {
                                recordBeanList.add(recordList.get(0));
                                addTagByWord(wordBean);
                            }
                        }
                    }
                }
                if (tvOne != null) {
                    tvOne.post(() -> tvOne.setEnabled(recordBeanList.size() > 0));
                }
            }
        });
    }

    private void addTagByWord(WordBean wordBean) {
        String content = wordBean.content;
        if (content.endsWith(StringUtil.STR_SPLIT_LONG)) {
            wordTagList.add(StringUtil.STR_SPLIT_LONG);
        } else if (content.endsWith(StringUtil.STR_SPLIT_MID)) {
            wordTagList.add(StringUtil.STR_SPLIT_MID);
        } else {
            wordTagList.add(StringUtil.STR_SPLIT_SHORT);
        }
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_LISTEN;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_LISTEN;
    }

    @Override
    List<String> getCommandList() {
        List<String> result = new ArrayList<>(Arrays.asList(COMMAND_COMPOSE, COMMAND_COMPOSE2));
        result.addAll(Common.COMMON_COMMAND_LIST);
        return result;
    }

    @Override
    void onCommand(String command) {
        switch (command) {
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
        return R.string.app_lister_title;
    }

    @Override
    String getPreTitle() {
        return fileViewBean != null ? fileViewBean.title : null;
    }

    private void composeRecord() {
        if (recordBeanList.size() > 0) {
            Common.showProgressDialog(this, "音频合并中，请稍候");
            final List<String> paths = new ArrayList<>();
            for (RecordBean bean : recordBeanList) {
                paths.add(bean.path);
            }

            final String outPathParent = FileUtil.getRecordPath(this) + "whole_" + fileViewBean.fileId;
            final String outPath = outPathParent + File.separator + System.currentTimeMillis() + Common.VALUE_RECORD_TYPE;

            File dir = new File(outPathParent);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            ThreadUtil.execute(() -> {
//                boolean result = ComposeUtil.audioSynthesis(ListenActivity.this, paths, outPath);
                boolean result = ComposeUtilNew.getInstance().audioSynthesis(paths, outPath, wordTagList, ListenActivity.this);
                if (result) {
                    wholeFilePath = null;
                    if (fileViewBean != null) {
                        FileBean fileBean = getDatabase().fileDao().getBean(fileViewBean.fileId);
                        fileBean.path = outPath;
                        fileBean.length = Common.getLocalVideoDuration(outPath);
                        getDatabase().fileDao().updateBean(fileBean);
                        fileViewBean.path = fileBean.path;
                        fileViewBean.length = fileBean.length;
                        if (tvWhole != null) {
                            tvWhole.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvWhole.setEnabled(!TextUtils.isEmpty(fileViewBean.path));
                                }
                            });
                        }
                    }
//                            FileUtil.copyFile(new File(outPath), new File(FileUtil.getWholePath() + FileUtil.SIMPLE_DATE_FORMAT_MINUTE.format(new Date())
//                                    + "_" + fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15)) + Common.VALUE_RECORD_TYPE));
                }
                Common.hideProgressDialog();
                TtsUtil.getInstance().speak(ListenActivity.this, result ? getString(R.string.speak_tip_compose_success) : getString(R.string.speak_tip_compose_fail));
                if (result) {
//                    Common.setFocusView(tvWhole);
                    tvCompose.post(new Runnable() {
                        @Override
                        public void run() {
                            toSaveAndShare();
                        }
                    });
                }
            });
        }
    }

    private void playOneByOne() {
        if (currentItem < recordBeanList.size()) {
            tvCurrent.setText(getString(R.string.record_current) + StringUtil.getShowWordTxt(wordBeanList.get(currentItem).content));
            if (!hadClickCheck) {
                hadClickCheck = true;
                tvRecord.setEnabled(true);
            }
            MediaPlayerUtil.getInstance().play(recordBeanList.get(currentItem).path, new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mediaPlayer) {
                    if (pageIsActive) {
                        if (currentItem < recordBeanList.size() - 1) {
                            currentItem++;
                            playOneByOne();
                        } else {
                            currentItem = 0;
                            listenDialog.dismiss();
                            TtsUtil.getInstance().speak(ListenActivity.this, getString(R.string.speak_tip_records_finish));
                        }
                    }
                }
            });
        }
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_one:
                if (listenDialog != null) {
                    listenDialog.dismiss();
                }
                listenDialog = new ListenDialog(this, new DialogClickListener() {
                    @Override
                    public void onClickBtn(int position) {
                        if (position == 0) {
                            MediaPlayerUtil.getInstance().pause();
                            listenDialog.dismiss();
                            Common.setFocusView(tvRecord);
                        } else if (position == 1) {
                            MediaPlayerUtil.getInstance().stop();
                            currentItem = 0;
                            tvCurrent.post(new Runnable() {
                                @Override
                                public void run() {
                                    if (tvCurrent != null) {
                                        tvCurrent.setText(getString(R.string.record_current)
                                                + StringUtil.getShowWordTxt(wordBeanList.get(0).content));
                                    }
                                }
                            });
                            listenDialog.dismiss();
                        }
                    }
                });
                listenDialog.setOnDismissListener(dialogInterface -> MediaPlayerUtil.getInstance().stop());
                listenDialog.show();
                tvCurrent.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        playOneByOne();
                    }
                }, Common.TIME_SLEEP_LENGTH);
                break;
            case R.id.tv_record:
                Intent intent = new Intent(this, RecordActivity.class);
                intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                intent.putExtra(Common.INTENT_KEY_WORD, wordBeanList.get(currentItem));
                intent.putExtra(Common.INTENT_KEY_INDEX, currentItem);
                startActivityForResult(intent, CODE);
                break;
            case R.id.tv_compose:
                composeRecord();

                break;
            case R.id.tv_whole:
                toSaveAndShare();
                break;
            default:
                break;
        }
    }

    private void toSaveAndShare() {
        if (fileViewBean != null && !TextUtils.isEmpty(fileViewBean.path)) {
            currentItem = 0;
            if (!hadClickCheck) {
                hadClickCheck = true;
                tvRecord.setEnabled(true);
            }
            tvCurrent.setText(getString(R.string.record_current) + fileViewBean.content);
            Intent saveIntent = new Intent(this, RecordSaveActivity.class);
            saveIntent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
            saveIntent.putExtra(Common.INTENT_KEY_PATH, wholeFilePath);
            startActivity(saveIntent);

//                    if (wholeDialog != null) {
//                        wholeDialog.dismiss();
//                    }
//                    wholeDialog = new ListenWholeDialog(this, new DialogClickListener() {
//                        @Override
//                        public void onClickBtn(int position) {
//                            if (position == 0) {
//                                MediaPlayerUtil.getInstance().pause();
//                                wholeDialog.dismiss();
//                            } else if (position == 1) {
//                                MediaPlayerUtil.getInstance().stop();
//                                wholeDialog.dismiss();
//                            } else if (position == 2) {
//                                String folderPath = FileUtil.getWholePath();
//                                if (TextUtils.isEmpty(wholeFilePath)) {
//                                    wholeFilePath = folderPath + FileUtil.SIMPLE_DATE_FORMAT_MINUTE.format(new Date())
//                                            + "_" + fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15)) + Common.VALUE_RECORD_TYPE;
//                                    FileUtil.copyFile(new File(fileViewBean.path), new File(wholeFilePath));
//                                }
//                                FileUtil.openFilePath(ListenActivity.this, folderPath);
//                            } else if (position == 3) {
//                                String folderPath = FileUtil.getWholePath();
//                                if (TextUtils.isEmpty(wholeFilePath)) {
//                                    wholeFilePath = folderPath + FileUtil.SIMPLE_DATE_FORMAT_MINUTE.format(new Date())
//                                            + "_" + fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15)) + Common.VALUE_RECORD_TYPE;
//                                    FileUtil.copyFile(new File(fileViewBean.path), new File(wholeFilePath));
//                                }
//                                FileUtil.shareFile(ListenActivity.this, wholeFilePath);
//                            }
//                        }
//                    });
//                    wholeDialog.setOnDismissListener(dialogInterface -> MediaPlayerUtil.getInstance().stop());
//                    wholeDialog.show();
//                    tvCurrent.postDelayed(new Runnable() {
//                        @Override
//                        public void run() {
//                            if (pageIsActive) {
//                                MediaPlayerUtil.getInstance().play(fileViewBean.path, mediaPlayer -> {
//                                    if (pageIsActive) {
//                                        TtsUtil.getInstance().speak(ListenActivity.this, getString(R.string.speak_tip_records_finish));
//                                    }
//                                });
//                            }
//                        }
//                    }, Common.TIME_SLEEP_LENGTH);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODE) {
            getData();
        } else if (requestCode == Common.CODE_SHARE) {
            TtsUtil.getInstance().speak(this, "分享结束");
        }
    }

}
