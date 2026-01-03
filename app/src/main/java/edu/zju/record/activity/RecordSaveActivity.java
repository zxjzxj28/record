package edu.zju.record.activity;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import java.io.File;
import java.util.Date;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.listener.DialogInputClickListener;
import edu.zju.record.util.Common;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.MediaPlayerUtil;
import edu.zju.record.util.SharedPreferencesUtil;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.util.ToastUtil;
import edu.zju.record.widget.SaveDialog;

public class RecordSaveActivity extends BaseActivity implements View.OnClickListener {
    //    private TextView tvPause;
//    private TextView tvStop;
    private TextView tvPlay;
    private TextView tvSave;
    private TextView tvShare;

    private FileViewBean fileViewBean;

    private volatile String wholeFilePath;
    private long currentTime;
    private int statue = 0;

    @Override
    int getLayoutRes() {
        return R.layout.activity_record_save;
    }

    @Override
    void initView() {
//        tvPause = findViewById(R.id.tv_pause);
//        tvStop = findViewById(R.id.tv_stop);
        tvPlay = findViewById(R.id.tv_play);
        tvSave = findViewById(R.id.tv_save);
        tvShare = findViewById(R.id.tv_share);
    }

    @Override
    void initData() {
//        tvPause.setOnClickListener(this);
//        tvStop.setOnClickListener(this);
        tvPlay.setOnClickListener(this);
        tvSave.setOnClickListener(this);
        tvShare.setOnClickListener(this);
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getExtras().getSerializable(Common.INTENT_KEY_FILE);
            wholeFilePath = intent.getExtras().getString(Common.INTENT_KEY_PATH);
        }
        if (fileViewBean != null) {
            tvShare.setEnabled(!TextUtils.isEmpty(fileViewBean.path));
            if (TextUtils.isEmpty(wholeFilePath)) {
                wholeFilePath = FileUtil.getWholeFilePath(fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15)));
            }
//            tvPlay.postDelayed(new Runnable() {
//                @Override
//                public void run() {
//                    if (pageIsActive && !TextUtils.isEmpty(fileViewBean.path)) {
//                        MediaPlayerUtil.getInstance().play(fileViewBean.path, mediaPlayer -> {
//                            if (pageIsActive) {
//                                TtsUtil.getInstance().speak(RecordSaveActivity.this, getString(R.string.speak_tip_records_finish));
//                            }
//                        });
////                        changeMediaStatus();
//                    }
//                }
//            }, Common.TIME_SLEEP_LENGTH);
        }
        Common.setFocusView(tvPlay);
    }

    @Override
    void getData() {
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_SAVE;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_SAVE;
    }

    @Override
    List<String> getCommandList() {
        return Common.COMMON_COMMAND_LIST;
    }

    @Override
    void onCommand(String command) {

    }

    @Override
    int getTitleRes() {
        return R.string.record_play_whole_title;
    }

    @Override
    String getPreTitle() {
        return fileViewBean != null ? fileViewBean.title : null;
    }

    private void changeStatus(boolean enable) {
        if (tvTitle != null) {
            tvTitle.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        if (ivBack != null) {
            ivBack.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        tvShare.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        tvSave.setImportantForAccessibility(enable ? View.IMPORTANT_FOR_ACCESSIBILITY_YES : View.IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
//            case R.id.tv_pause:
//                MediaPlayerUtil.getInstance().pause();
//                changeMediaStatus();
//                break;
//            case R.id.tv_stop:
//                MediaPlayerUtil.getInstance().stop();
//                changeMediaStatus();
//                break;
            case R.id.tv_play:
                if (statue == 0) {
                    statue = 1;
                    tvPlay.setText(getString(R.string.app_listen_stop));
                    changeStatus(false);
                    MediaPlayerUtil.getInstance().play(fileViewBean.path, mediaPlayer -> {
                        if (pageIsActive) {
                            tvPlay.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvPlay.setText(getString(R.string.app_listen_result));
                                }
                            });
                            changeStatus(true);
                            TtsUtil.getInstance().speak(RecordSaveActivity.this, getString(R.string.speak_tip_records_finish));
                        }
                    });
                } else {
                    statue = 0;
                    tvPlay.setText(getString(R.string.app_listen_result));
                    changeStatus(true);
                    MediaPlayerUtil.getInstance().stop();
                }
                break;
            case R.id.tv_save:
                if (System.currentTimeMillis() - currentTime < 2000) {
                    return;
                }
                currentTime = System.currentTimeMillis();
                final String folderPath = FileUtil.getWholePath();
                String name = FileUtil.SIMPLE_DATE_FORMAT_MINUTE.format(new Date())
                        + "_" + fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15));
                boolean autoSave = (boolean) SharedPreferencesUtil.get(this, Common.KEY_AUTO_SAVE, Common.VALUE_AUTO_SAVE_DEFAULT);
                Common.showProgressDialog(this, "文件保存中");
                if (autoSave) {
                    ThreadUtil.execute(new Runnable() {
                        @Override
                        public void run() {
                            FileUtil.copyFile(new File(fileViewBean.path), new File(wholeFilePath));
//                    FileUtil.openFilePath(this, folderPath);
                            TtsUtil.getInstance().speak(RecordSaveActivity.this, "已保存到recordApp文件夹下");
                            Common.hideProgressDialog();
                        }
                    });
                } else {
                    new SaveDialog(this, name, new DialogInputClickListener() {
                        @Override
                        public void onClickSubmit(String input) {
                            if (TextUtils.isEmpty(input)) {
                                ToastUtil.showToast(RecordSaveActivity.this, getResources().getString(R.string.err_file_title_empty));
                                return;
                            }
                            wholeFilePath = folderPath + input + Common.VALUE_RECORD_TYPE;

                            FileUtil.copyFile(new File(fileViewBean.path), new File(wholeFilePath));
                            TtsUtil.getInstance().speak(RecordSaveActivity.this, "已保存到recordApp文件夹下");
                            Common.hideProgressDialog();
//                            FileUtil.openFilePath(RecordSaveActivity.this, folderPath);
                        }
                    }).show();
                }
                break;
            case R.id.tv_share:
                String wholePath = FileUtil.getWholePath();
                if (TextUtils.isEmpty(wholeFilePath)) {
                    wholeFilePath = wholePath + FileUtil.SIMPLE_DATE_FORMAT_MINUTE.format(new Date())
                            + "_" + fileViewBean.title.substring(0, Math.min(fileViewBean.title.length(), 15)) + Common.VALUE_RECORD_TYPE;
                    FileUtil.copyFile(new File(fileViewBean.path), new File(wholeFilePath));
                }
                FileUtil.shareFile(this, wholeFilePath);
                break;
            default:
                break;
        }
    }

//    @Override
//    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
//        super.onActivityResult(requestCode, resultCode, data);
//        if (requestCode == Common.CODE_SHARE) {
//            TtsUtil.getInstance().speak(this, "分享结束");
//        }
//    }

//    private void changeMediaStatus() {
//        int status = MediaPlayerUtil.getInstance().getStatus();
//        if (status == MediaPlayerUtil.getInstance().STATUS_PLAY) {
//            tvPlay.setEnabled(false);
//            tvPause.setEnabled(true);
//            tvStop.setEnabled(true);
//        } else {
//            tvPlay.setEnabled(true);
//            tvPause.setEnabled(false);
//            tvStop.setEnabled(false);
//        }
//
//    }

}
