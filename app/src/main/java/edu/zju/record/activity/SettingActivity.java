package edu.zju.record.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.Date;
import java.util.List;

import edu.zju.record.BuildConfig;
import edu.zju.record.R;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.Common;
import edu.zju.record.util.FileZipUtil;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.HandlerUtil;
import edu.zju.record.util.SharedPreferencesUtil;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.util.ToastUtil;

public class SettingActivity extends BaseActivity implements View.OnClickListener {

    private View lSpeed;
    private View lSplit;
    private View lTime;
    private View lOut;
    private View lInt;
    private View lCommand;
    private View lSex;
    private TextView tvSex;
    private View lNew;
    private TextView tvNew;
    private View lAuto;
    private TextView tvAuto;
    private View lVersion;
    private TextView tvVersion;

    private static final int REQUEST_CODE_SELECT_FILE = 1001;

    @Override
    int getLayoutRes() {
        return R.layout.activity_setting;
    }

    @Override
    void initView() {
        lSpeed = findViewById(R.id.l_speed);
        lSplit = findViewById(R.id.l_split);
        lTime = findViewById(R.id.l_time);
        lOut = findViewById(R.id.l_out);
        lInt = findViewById(R.id.l_in);
        lCommand = findViewById(R.id.l_command);
        lSex = findViewById(R.id.l_sex);
        tvSex = findViewById(R.id.tv_sex);
        lNew = findViewById(R.id.l_new);
        tvNew = findViewById(R.id.tv_new);
        lAuto = findViewById(R.id.l_auto);
        tvAuto = findViewById(R.id.tv_auto);
        lVersion = findViewById(R.id.l_version);
        tvVersion = findViewById(R.id.tv_version);
    }

    @Override
    void initData() {
        lSpeed.setOnClickListener(this);
        lSplit.setOnClickListener(this);
        lTime.setOnClickListener(this);
        lOut.setOnClickListener(this);
        lInt.setOnClickListener(this);
        lCommand.setOnClickListener(this);
        lSex.setOnClickListener(this);
        lNew.setOnClickListener(this);
        lAuto.setOnClickListener(this);
        lVersion.setOnClickListener(this);
        tvSex.setText(TextUtils.equals((String) SharedPreferencesUtil.get(this, Common.KEY_SEX, Common.VALUE_SEX_DEFAULT), Common.VALUE_SEX_MEN) ?
                getString(R.string.app_men) : getString(R.string.app_women));
        tvAuto.setText((boolean) SharedPreferencesUtil.get(this, Common.KEY_AUTO_SAVE, Common.VALUE_AUTO_SAVE_DEFAULT) ?
                getString(R.string.app_open) : getString(R.string.app_close));
        tvNew.setText((boolean) SharedPreferencesUtil.get(this, Common.KEY_NEW, Common.VALUE_NEW_DEFAULT) ?
                getString(R.string.app_open) : getString(R.string.app_close));
        tvVersion.setText(BuildConfig.VERSION_NAME);
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_SETTING;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_SETTING;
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
        return R.string.set;
    }

    @Override
    String getPreTitle() {
        return null;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.l_speed: {
                Intent intent = new Intent(this, SpeedActivity.class);
                startActivity(intent);
            }
            break;
            case R.id.l_split: {
                Intent intent = new Intent(this, SplitActivity.class);
                startActivity(intent);
            }
            break;
            case R.id.l_time: {
                Intent intent = new Intent(this, TimeActivity.class);
                startActivity(intent);
            }
            break;
            case R.id.l_out:
                final String time = FileUtil.SIMPLE_DATE_FORMAT.format(new Date());
                Common.hideProgressDialog();
                Common.showProgressDialog(this, getString(R.string.app_outing));
                ThreadUtil.execute(new Runnable() {
                    @Override
                    public void run() {
//                        boolean result = getDatabase().backupDatabase(SettingActivity.this);
                        boolean result = getDatabase().backupDatabaseToJson(time);
                        if (result) {
                            result = FileUtil.backupRecord(SettingActivity.this, time);
                            if (result) {
                                try {
                                    FileZipUtil.zipFiles(FileUtil.getBackupPath(time), FileUtil.getBackupRootPath(), time + ".zip");
                                } catch (IOException e) {
                                    e.printStackTrace();
                                    result = false;
                                }
                                if (result) {
                                    HandlerUtil.postDelayed(new Runnable() {
                                        @Override
                                        public void run() {
                                            File file = new File(FileUtil.getBackupPath(time));
                                            FileUtil.deleteFile(file);
                                        }

                                    }, 5000);
                                }
//                                result = FileZipUtil.fileToZip(FileUtil.getBackupPath(), FileUtil.getBackupRootPath(), FileUtil.SIMPLE_DATE_FORMAT.format(new Date()));
                            }
                        }
                        ToastUtil.showToast(SettingActivity.this, result ? "导出成功" : "导出失败");
                        Common.hideProgressDialog();
                    }
                });
                break;
            case R.id.l_in: {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.setType("*/*");
                startActivityForResult(intent, REQUEST_CODE_SELECT_FILE);
            }
            break;
            case R.id.l_command: {
                Intent intent = new Intent(this, CommandActivity.class);
                startActivity(intent);
            }
            break;
            case R.id.l_sex:
                boolean isMan = !TextUtils.equals((String) SharedPreferencesUtil.get(this, Common.KEY_SEX, Common.VALUE_SEX_DEFAULT), Common.VALUE_SEX_MEN);
                SharedPreferencesUtil.put(this, Common.KEY_SEX, isMan ? Common.VALUE_SEX_MEN : Common.VALUE_SEX_WOMEN);
                tvSex.setText(isMan ? getString(R.string.app_men) : getString(R.string.app_women));
                TtsUtil.getInstance().setVcn(isMan ? Common.VALUE_SEX_MEN : Common.VALUE_SEX_WOMEN);
                TtsUtil.getInstance().speak(this, "音效已切换");
                break;
            case R.id.l_new:
                boolean isNew = !((boolean) SharedPreferencesUtil.get(this, Common.KEY_NEW, Common.VALUE_NEW_DEFAULT));
                SharedPreferencesUtil.put(this, Common.KEY_NEW, isNew);
                statusNew(isNew);
                TtsUtil.getInstance().speak(this, "已重置新手提示");
                break;
            case R.id.l_auto:
                boolean isAuto = !((boolean) SharedPreferencesUtil.get(this, Common.KEY_AUTO_SAVE, Common.VALUE_AUTO_SAVE_DEFAULT));
                SharedPreferencesUtil.put(this, Common.KEY_AUTO_SAVE, isAuto);
                statusAuto(isAuto);
                TtsUtil.getInstance().speak(this, "已重置自动保存录音文件");
                break;
            default:
                break;
        }
    }

    public void statusNew(boolean isNew) {
        if (tvNew != null) {
            tvNew.post(() -> {
                tvNew.setText(isNew ? getString(R.string.app_open) : getString(R.string.app_close));
                ToastUtil.showToast(SettingActivity.this, getString(R.string.set_new) + (isNew ? getString(R.string.app_open) : getString(R.string.app_close)));
                if (isNew) {
                    openNew();
                }
            });
        }
    }

    public void statusAuto(boolean isAuto) {
        if (tvAuto != null) {
            tvAuto.post(() -> {
                tvAuto.setText(isAuto ? getString(R.string.app_open) : getString(R.string.app_close));
                ToastUtil.showToast(SettingActivity.this, getString(R.string.set_auto) + (isAuto ? getString(R.string.app_open) : getString(R.string.app_close)));
            });
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable final Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_SELECT_FILE && resultCode == RESULT_OK && data != null) {
            Common.hideProgressDialog();
            Common.showProgressDialog(this, getString(R.string.app_importing));
            ThreadUtil.execute(() -> {
                Uri uri = data.getData();
                String fileName = FileUtil.getFileName(SettingActivity.this, uri);
                String path = uri.getPath();
                if (path.toLowerCase().startsWith("/document/primary:")) {
                    path = path.replace("/document/primary:", Environment.getExternalStorageDirectory().getAbsolutePath() + "/");
                }
                if (fileName.endsWith(".zip")) {
                    fileName = fileName.replace(".zip", "");
                }
                Log.e("====>", "===============>" + path);
                String tempPath = FileUtil.getTempPath(SettingActivity.this);
                boolean result = FileZipUtil.unZipFolder(path, tempPath);

                if (result) {
                    final String fileTempName = fileName;
                    HandlerUtil.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            ThreadUtil.execute(new Runnable() {
                                @Override
                                public void run() {
                                    String dbTempPath = tempPath + fileTempName + "/database/";
                                    getDatabase().importDataFromJson(SettingActivity.this, dbTempPath);
                                    String recordTempPath = tempPath + fileTempName + "/records/";
                                    String recordPath = FileUtil.getRecordPath(SettingActivity.this);
                                    boolean result = FileUtil.copyFile(new File(recordTempPath), new File(recordPath));
                                    if (result) {
                                        HandlerUtil.postDelayed(new Runnable() {
                                            @Override
                                            public void run() {
                                                File temp = new File(tempPath + fileTempName);
                                                FileUtil.deleteFile(temp);
                                            }
                                        }, 5000);
                                    }
                                    Common.hideProgressDialog();
                                    ToastUtil.showToast(SettingActivity.this, result ? "导入成功" : "导入失败");
                                }
                            });
                        }
                    }, 2000);

                } else {
                    Common.hideProgressDialog();
                    ToastUtil.showToast(SettingActivity.this, result ? "导入成功" : "导入失败");
                }
            });
        }
    }
}
