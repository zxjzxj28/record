package edu.zju.record.activity;

import androidx.annotation.LayoutRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import edu.zju.record.R;
import edu.zju.record.database.AppDatabase;
import edu.zju.record.ifly.EsrHelper;
import edu.zju.record.ifly.IvwUtil;
import edu.zju.record.listener.AbilityCallback;
import edu.zju.record.listener.ItemClickListener;
import edu.zju.record.util.Common;
import edu.zju.record.util.HandlerUtil;
import edu.zju.record.util.InstallUtil;
import edu.zju.record.util.MediaPlayerUtil;
import edu.zju.record.util.SharedPreferencesUtil;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.SoundPoolUtils;
import edu.zju.record.widget.TipDialog;

public abstract class BaseActivity extends AppCompatActivity implements AbilityCallback {

    protected TextView tvTitle;
    protected View ivBack;
    private TextView tvSubtitle;

    protected EsrHelper esrHelper = null;
    private TipDialog tipDialog = null;

    public volatile boolean pageIsActive;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("");
        setContentView(getLayoutRes());
        initTitle();
        initView();
        initData();
        setTitleRes(getPreTitle(), getTitleRes());
        getData();

        boolean isNew = (boolean) SharedPreferencesUtil.get(this, Common.KEY_NEW, Common.VALUE_NEW_DEFAULT);
        if (isNew) {
            boolean showTip = (boolean) SharedPreferencesUtil.get(this, getPageKey(), true);
            if (showTip) {
                tipDialog = new TipDialog(this, getPageKey(), getPageTip());
                tipDialog.show();
            }
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        //控制talkback不播报appName
        ViewCompat.setAccessibilityPaneTitle(getWindow().getDecorView(), " ");
    }

    @Override
    public boolean dispatchPopulateAccessibilityEvent(AccessibilityEvent event) {
        //控制talkback不播报appName
        ViewCompat.setAccessibilityPaneTitle(getWindow().getDecorView(), " ");
        return super.dispatchPopulateAccessibilityEvent(event);
    }

    @LayoutRes
    abstract int getLayoutRes();

    abstract void initView();

    abstract void initData();

    abstract void getData();

    abstract String getPageKey();

    abstract String getPageTip();

    abstract List<String> getCommandList();

    abstract void onCommand(String command);

    @StringRes
    abstract int getTitleRes();

    abstract String getPreTitle();

    public AppDatabase getDatabase() {
        return AppDatabase.getInstance(this);
    }

    private void initTitle() {
        View rootView = findViewById(R.id.ll_title);
        if (rootView != null) {
            if (BaseActivity.this instanceof HomeActivity) {
//                rootView.setContentDescription(getString(R.string.description_link_set));
                View set = rootView.findViewById(R.id.iv_set);
                if (set != null) {
                    set.setOnClickListener(e -> {
                        startActivity(new Intent(this, SettingActivity.class));
                    });
                }
            } else {
//                rootView.setContentDescription(getString(R.string.description_link_finish));
                ivBack = rootView.findViewById(R.id.iv_back);
                if (ivBack != null) {
                    ivBack.setOnClickListener(e -> {
                        finish();
                    });
                }
            }
        }
        ImageView imageView = findViewById(R.id.iv_set);
        if (imageView != null) {
            imageView.setOnClickListener(v -> startActivity(new Intent(this, SettingActivity.class)));
        }
        tvTitle = findViewById(R.id.tv_title);
        tvSubtitle = findViewById(R.id.tv_subtitle);

        Common.setFocusView(tvTitle);
    }

    private void setTitleRes(int res) {
        setTitleRes(null, res);
    }

    private void setTitleRes(String preTitle, int res) {
        if (res > 0 && tvTitle != null) {
            setTitleStr(preTitle, getString(res));
        }
    }

    public void setTitleStr(String title) {
        setTitleStr(null, title);
    }

    public void setTitleStr(String preTitle, String title) {
        if (!TextUtils.isEmpty(title) && tvTitle != null) {
            if (preTitle != null) {
                title = preTitle.substring(0, Math.min(preTitle.length(), 15)) + " " + title;
            }
            tvTitle.setText(title);
        }
    }

    public void setSubtitle(int sum, int total) {
        if (tvSubtitle != null) {
            tvSubtitle.setText(String.format("%s%s/%s", getString(R.string.app_record_progress), sum, total));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        pageIsActive = true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        pageIsActive = false;
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onStop() {
        super.onStop();
        TtsUtil.getInstance().stop();
        MediaPlayerUtil.getInstance().pause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        MediaPlayerUtil.getInstance().release();
        stopEsr();
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onAbilityBegin() {
        Log.e("ifly====>", "命令词识别开始");
    }

    /**
     * esr命令词识别内容回调
     */
    @Override
    public void onAbilityResult(String result) {
//        tvResult.append(result+"\n");
        Log.e("========", "识别到命令词:" + result);
        if (!TextUtils.equals("开始录音", result) && !TextUtils.equals("开始录制", result)) {
            SoundPoolUtils.getInstance().playEnd();
        }
        switch (result) {
//            case "提示命令": {
//                HandlerUtil.post(() -> {
//                    if (tipDialog != null) {
//                        tipDialog.dismiss();
//                    }
//                    tipDialog = new TipDialog(this, null, getHelpTip());
//                    tipDialog.show();
//                });
//            }
//            break;
            case "开启新手提示模式": {
                SharedPreferencesUtil.put(this, Common.KEY_NEW, true);
                if (this instanceof SettingActivity) {
                    ((SettingActivity) this).statusNew(true);
                } else {
                    openNew();
                }
                HandlerUtil.post(() -> {
                    if (tipDialog != null) {
                        tipDialog.dismiss();
                    }
                    tipDialog = new TipDialog(this, getPageKey(), getPageTip());
                    tipDialog.show();
                });
            }
            break;
            case "关闭新手提示模式": {
                SharedPreferencesUtil.put(this, Common.KEY_NEW, false);
                if (this instanceof SettingActivity) {
                    ((SettingActivity) this).statusNew(false);
                }
                HandlerUtil.post(() -> {
                    if (tipDialog != null) {
                        tipDialog.dismiss();
                    }
                });
            }
            break;
            case "电池电量":
                TtsUtil.getInstance().speak(this, "当前电池电量为：" + Common.getCurrentBatteryVal(this));
                break;
            case "当前时间":
            case "现在几点":
                TtsUtil.getInstance().speak(this, "当前时间为：" + Common.getCurrentTime());
                break;
            case "返回主界面":
            case "返回主页面":
            case "返回主页":
            case "回到主界面":
            case "回到主页面":
            case "回到主页":
                startActivity(new Intent(this, HomeActivity.class));
                break;
            case "返回上一页":
            case "回到上一页":
                if (!(this instanceof HomeActivity)) {
                    finish();
                }
                break;
            case "调节语速为一":
            case "调节速度为一":
            case "调整语速为一":
            case "调整语度为一":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_1));
                TtsUtil.getInstance().speak(this, "当前语速为一");
                break;
            case "调节语速为二":
            case "调节速度为二":
            case "调整语速为二":
            case "调整语度为二":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_2));
                TtsUtil.getInstance().speak(this, "当前语速为二");
                break;
            case "调节语速为三":
            case "调节速度为三":
            case "调整语速为三":
            case "调整语度为三":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_3));
                TtsUtil.getInstance().speak(this, "当前语速为三");
                break;
            case "调节语速为四":
            case "调节速度为四":
            case "调整语速为四":
            case "调整语度为四":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_4));
                TtsUtil.getInstance().speak(this, "当前语速为四");
                break;
            case "调节语速为五":
            case "调节速度为五":
            case "调整语速为五":
            case "调整语度为五":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_5));
                TtsUtil.getInstance().speak(this, "当前语速为五");
                break;
            case "调节语速为六":
            case "调节速度为六":
            case "调整语速为六":
            case "调整语度为六":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_6));
                TtsUtil.getInstance().speak(this, "当前语速为六");
                break;
            case "调节语速为七":
            case "调节速度为七":
            case "调整语速为七":
            case "调整语度为七":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_7));
                TtsUtil.getInstance().speak(this, "当前语速为七");
                break;
            case "调节语速为八":
            case "调节速度为八":
            case "调整语速为八":
            case "调整语度为八":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_8));
                TtsUtil.getInstance().speak(this, "当前语速为八");
                break;
            case "调节语速为九":
            case "调节速度为九":
            case "调整语速为九":
            case "调整语度为九":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_9));
                TtsUtil.getInstance().speak(this, "当前语速为九");
                break;
            case "调节语速为十":
            case "调节速度为十":
            case "调整语速为十":
            case "调整语度为十":
                TtsUtil.getInstance().setSpeed(this, getString(R.string.tag_speed_10));
                TtsUtil.getInstance().speak(this, "当前语速为十");
                break;
            default:
                if (getCommandList().contains(result)) {
                    onCommand(result);
                } else {
                    TtsUtil.getInstance().speak(this, getString(R.string.app_tip_help_err));
                }
                break;
        }
        esrHelper.stopAudioRecord();
    }

    int times = 0;

    @Override
    public void onAbilityError(int code, Throwable error) {
        Log.e("ifly====>", "命令词识别error---" + code + ", msg=" + error.getMessage());
        if (esrHelper != null) {
            Log.e("ifly====>", "命令词识别结束--stopAudioRecord");
            esrHelper.stopAudioRecord();
        }
        IvwUtil.getInstance().startIvw();
    }

    @Override
    public void onAbilityEnd() {
        Log.e("ifly====>", "命令词识别结束--");
        IvwUtil.getInstance().startIvw();
    }

    public void startEsr() {
        try {
            IvwUtil.getInstance().stopIvw();
            if (esrHelper == null) {
                esrHelper = new EsrHelper(this);
            }
            esrHelper.startAudioRecord();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopEsr() {
        try {
            if (esrHelper != null) {
                esrHelper.stopAudioRecord();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void setGroupItemClick(ViewGroup group, ItemClickListener clickListener) {
        if (group != null) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View view = group.getChildAt(i);
                final int index = i;
                view.setOnClickListener(v -> {
                    clickListener.onClick(index);
                    changeGroupItemStyle(group, index);
                });
            }
        }
    }

    public void changeGroupItemStyle(ViewGroup group, int index) {
        if (group != null) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (group.getChildAt(i) instanceof TextView) {
                    TextView view = (TextView) group.getChildAt(i);
                    view.setTextColor(getColor(i == index ? R.color.btn_active : R.color.txt));
                }
            }
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    public void changeGroupItemDrawable(ViewGroup group, int index) {
        if (group != null) {
            for (int i = 0; i < group.getChildCount(); i++) {
                if (group.getChildAt(i) instanceof TextView) {
                    TextView view = (TextView) group.getChildAt(i);
                    changeItemDrawable(view, i == index);
                }
            }
        }
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    public void changeItemDrawable(TextView view, boolean checked) {
        if (view != null) {
            Drawable drawableChecked = getDrawableByRes(R.mipmap.radio_on);
            Drawable drawableUnChecked = getDrawableByRes(R.mipmap.radio_off);
            Drawable drawableBottom = getDrawableByRes(R.drawable.shape_drive_item_line);
            view.setCompoundDrawables(null, null, checked ? drawableChecked : drawableUnChecked, drawableBottom);
        }
    }

    private Drawable getDrawableByRes(int res) {
        Drawable drawable = getDrawable(res);
        drawable.setBounds(0, 0, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        return drawable;
    }

    public void openNew() {
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_HOME);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_FILE);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_WORD);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_RECORD);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_SELECT);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_FILE_ADD);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_SEARCH);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_LISTEN);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_SETTING);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_SPEED);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_SPLIT);
        SharedPreferencesUtil.remove(this, Common.PAGE_KEY_COMMAND);
    }

    private String getHelpTip() {
        StringBuilder builder = new StringBuilder();
        builder.append(getString(R.string.app_tip_help));
        List<String> list = getCommandList();
        for (String s : list) {
            builder.append("\n").append(s);
        }
        return builder.toString();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == InstallUtil.INSTALL_APP_CODE) {
            InstallUtil.installApk(this, InstallUtil.installAppPath);
        }
    }
}