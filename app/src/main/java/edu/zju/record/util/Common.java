package edu.zju.record.util;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.BatteryManager;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import edu.zju.record.widget.LoadingDialog;

import static android.content.Context.BATTERY_SERVICE;

public class Common {

    @SuppressLint("SimpleDateFormat")
    private final static SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("HH时mm分");

    public final static long TIME_SLEEP_LENGTH = 1000L;
    public final static int STATUS_DEFAULT = 0;
    public final static int STATUS_DELETE = -1;
    public final static int STATUS_HAD_READ = 1;
    public final static int STATUS_COMPLETE = 10;

    public final static String KEY_VERSION = "version";
    public final static String KEY_VERSION_CODE = "versionCode";
    public final static int CODE_SHARE = 1111;

    public final static String VALUE_RECORD_TYPE = ".mp3";
    public final static String VALUE_SEX_MEN = "xiaofeng";
    public final static String VALUE_SEX_WOMEN = "xiaoyan";

    public final static String INTENT_KEY_INDEX = "index";
    public final static String INTENT_KEY_FILE = "file";
    public final static String INTENT_KEY_CONTENT = "content";
    public final static String INTENT_KEY_CONTENT_BASE = "contentBase";
    public final static String INTENT_KEY_WORD = "word";
    public final static String INTENT_KEY_RECORD = "record";
    public final static String INTENT_KEY_TITLE = "title";
    public final static String INTENT_KEY_NUM = "num";
    public final static String INTENT_KEY_TOTAL = "total";
    public final static String INTENT_KEY_PATH = "path";

    public final static String ACTION_RECORD_FINISH = "recordFinishAction";

    public final static String KEY_SPEED = "speed";
    public final static String KEY_NEW = "new";
    public final static String KEY_MIN = "min";
    public final static String KEY_MAX = "max";
    public final static String KEY_TIME = "time";
    public final static String KEY_SEX = "sex";
    public final static String KEY_RECORD_TIP = "recordTip";
    public final static String KEY_AUTO_SAVE = "autoSave";

    public final static String VALUE_SPEED_DEFAULT = "50";
    public final static String VALUE_MIN_DEFAULT = "16";
    public final static String VALUE_MAX_DEFAULT = "40";
    public final static String VALUE_TIME_DEFAULT = "1.5";
    public final static String VALUE_SEX_DEFAULT = "xiaoyan";
    public final static boolean VALUE_NEW_DEFAULT = false;
    public final static boolean VALUE_AUTO_SAVE_DEFAULT = false;

    public final static String FILE_NAME_FILE = "fileJson.json";
    public final static String FILE_NAME_WORD = "wordJson.json";
    public final static String FILE_NAME_RECORD = "recordJson.json";

    public final static List<String> COMMON_COMMAND_LIST = Arrays.asList("开启新手提示模式", "关闭新手提示模式",
            "调节语速为X", "调节速度为X", "调整语速为X", "调整速度为X", "电池电量", "当前时间", "现在几点",
            "返回主界面", "返回主页面", "返回主页", "回到主界面", "回到主页面", "回到主页", "返回上一页", "回到上一页");

    public final static String PAGE_TIP_HOME = "当前在主页面，您可以：\n" +
            "1.点击设置按钮对系统进行设置。\n" +
            "2.点击“全部文档”“未录制完”“已录制完”按钮，切换全部文档列表显示模式。\n" +
            "3.在全部（或筛选后的）文档列表，通过点击进入文档处理菜单。按时间倒序排列，新文档在上。\n" +
            "4.点击“添加文档”按钮，从系统导入文档。\n" +
            "5.点击“搜索”按钮，进入搜索页面。";
    public final static String PAGE_TIP_FILE = "当前在文档处理菜单页面，您可以：\n" +
            "1.点击位于最上部的“某文档处理菜单”，返回上一级“主界面”\n" +
            "2.点击位于上部“文档句子列表”按钮，进入文档句子列表管理，准备录制工作。\n" +
            "3.点击位于中部“录音试听与合成”按钮，进入句子合成页面。\n" +
            "4.点击位于左下角的“编辑文档”按钮，再次进入“添加文档”页面。\n" +
            "5.点击位于右下角的“删除文档”按钮，可以选择删除该文档。";
    public final static String PAGE_TIP_WORD = "当前在文档句子列表页面，页面布置类似主界面，您可以：\n" +
            "1.点击位于最上部的“某文档句子处理列表”，返回上一级“文档处理菜单”\n" +
            "2.点击“全部句子”“未录制完”“已录制完”按钮，切换全部句子列表显示模式。\n" +
            "3..在全部（或筛选后的）句子列表，通过点击进入句子录音页面。";
    public final static String PAGE_TIP_RECORD = "当前在句子录音页面，\n" +
            "默认首次录音顺序为：首次进入该页面，系统自动播报该句子，句子完成后播报“叮咚”结束音，而后自动开始录音，您可以双击结束录音。若无需修改，点击屏幕右下角“下一句”。若为最后一句，则进入合成界面。\n" +
            "若您希望重新录制句子，您可以：\n" +
            "1.点击位于最上部的“X/Y文档句子列表”，返回上一级“文档句子列表”\n" +
            "2.点击左上角“播放原文”按钮，系统自动读原句。\n" +
            "3.点击右上角“录音选择”按钮，从刚才录制的多条语句中选择一条作为最终合成语句。\n" +
            "4.点击中心“开始录音”按钮，在“叮咚”声之后开始录音，再次点击结束录音。\n" +
            "5. 点击左下角“上一句”按钮，跳转上一句。\n" +
            "6. 点击左下角“上一句”或“合成”按钮，跳转下一句或合成页面。";
    public final static String PAGE_TIP_SELECT = "当前在候选音频页面，您可以：\n" +
            "1.在下列列表中选择用于最终合成的语句。\n" +
            "2.点击句子预览录音，点击下方确认，确认选择。";
    public final static String PAGE_TIP_FILE_ADD = "当前在添加文档页面，您可以：\n" +
            "1.在文档名输入框，手动输入文档名。\n" +
            "2.文档内容输入框，手动输入在文档内容。\n" +
            "3.点击“选择文件”按钮，从系统导入文件，APP将自动填充文档名和文档内容。\n" +
            "4.输入完成后，点击“分句”按钮，APP将自动将全文分解成较短的句子，并自动跳转到分句管理页面。";
    public final static String PAGE_TIP_FILE_SPLIT = "当前在分句管理页面，您可以：\n" +
            "1.对文章内容进行分句管理。\n" +
            "2.编辑完成后，点击“完成并保存分句”按钮，APP将保存分句内容，并且跳转主页面。";
    public final static String PAGE_TIP_SEARCH = "当前在搜索页面，您可以：\n" +
            "在搜索框中输入文字，文档列表中将显示搜索后的结果，通过点击进入文档处理菜单。";
    public final static String PAGE_TIP_LISTEN = "当前在录音试听与合成页面，您可以：\n" +
            "1.点击位于屏幕最上部的“某文档录音试听与合成”，返回上一级“文档处理菜单”\n" +
            "2.点击左上角“逐句检查”，系统顺序开始播放录制的句子，可点击按钮“暂停”或“停止”播放。\n" +
            "3.点击右上角“重新录制”，系统可跳转到在“逐句检查”中暂停的句子录制页面，方便快捷重新录制。\n" +
            "4.点击左下角“录音合成”，系统将进行智能降噪、截取并合并句子。\n" +
            "5.点击右下角“试听与保存”，打开试听与保存页面，系统将自动播放合并后的语音，您可以保存文件或分享文件。";
    public final static String PAGE_TIP_SAVE = "当前在试听与保存页面，页面布置类似文档句子列表页面，打开页面自动播放合成后的录音。您可以：\n" +
            "1.点击位于屏幕最上部的“某文档试听与保存”，返回上一级“录音试听与合成”\n" +
            "2.点击左上角的“暂停”、右上角的“停止”按钮暂停、停止播放。\n" +
            "3.点击中心“播放”按钮，继续播放录音。\n" +
            "4.点击左下角“保存文件”，您可以将录音文件保存到设备中，并自动打开存储路径。\n" +
            "5.点击右下角“分享文件”，您可以选择设备支持的分享渠道对录音文件进行分享。";
    public final static String PAGE_TIP_SETTING = "当前在设置页面，您可以：\n" +
            "1.文档分句设置：可设置文档最小最大分句字数。\n" +
            "2.播报语速设置：设置播放语速。\n" +
            "3.播报音色设置：设置朗读句子为男声或女声。\n" +
            "4.提示音延迟设置：设置“叮咚”提示音延迟。\n" +
            "5.备份数据导入。\n" +
            "6.备份数据导出。\n" +
            "7.重置新手提示模式：重新打开已经阅读过一次的新手提示。\n" +
            "8.语音控制命令列表：查看语音控制命令列表。";

    public final static String PAGE_TIP_SPEED = "当前在播报语速设置页面，您可以：\n" +
            "设置播放语速。";
    public final static String PAGE_TIP_SPLIT = "当前在文档分句设置页面，您可以：\n" +
            "设置文档最小、最大分句字数。";
    public final static String PAGE_TIP_TIME = "当前在提示音延迟设置页面，您可以：\n" +
            "设置“叮咚”提示音延迟。";
    public final static String PAGE_TIP_COMMAND = "当前在命令列表页面，您可以：\n" +
            "查阅语音控制命令列表。";

    public final static String PAGE_KEY_HOME = "key_home";
    public final static String PAGE_KEY_FILE = "key_file";
    public final static String PAGE_KEY_WORD = "key_word";
    public final static String PAGE_KEY_RECORD = "key_record";
    public final static String PAGE_KEY_SELECT = "key_select";
    public final static String PAGE_KEY_FILE_ADD = "key_add";
    public final static String PAGE_KEY_FILE_SPLIT = "key_split";
    public final static String PAGE_KEY_SEARCH = "key_search";
    public final static String PAGE_KEY_LISTEN = "key_listen";
    public final static String PAGE_KEY_SAVE = "key_save";
    public final static String PAGE_KEY_SETTING = "key_setting";
    public final static String PAGE_KEY_SPEED = "key_speed";
    public final static String PAGE_KEY_SPLIT = "key_split";
    public final static String PAGE_KEY_TIME = "key_time";
    public final static String PAGE_KEY_COMMAND = "key_command";


    public static LoadingDialog loadingDialog;

    public static void showProgressDialog(final Context context) {
        showProgressDialog(context, null);
    }

    public static void showProgressDialog(final Context context, final String str) {
        HandlerUtil.post(() -> {
            try {
                hideProgressDialog();
                loadingDialog = new LoadingDialog(context, str);
                loadingDialog.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public static void hideProgressDialog() {
        HandlerUtil.post(() -> {
            try {
                if (loadingDialog != null) {
                    loadingDialog.dismiss();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    /**
     * get Local video and audio duration
     *
     * @return
     */
    public static int getLocalVideoDuration(String path) {
        //时长(毫秒)
        int duration;
        try {
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            mmr.setDataSource(path);
            duration = Integer.parseInt(mmr.extractMetadata
                    (MediaMetadataRetriever.METADATA_KEY_DURATION)) / 1000;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
        return duration;
    }

    /**
     * get Local video and audio duration
     *
     * @return
     */
    public static int getLocalVideoDuration(Context context, Uri uri) {
        MediaPlayer mediaPlayer = new MediaPlayer();
        try {
            mediaPlayer.setDataSource(context, uri);
            mediaPlayer.prepare();
            return mediaPlayer.getDuration();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public static int getCurrentBatteryVal(Context context) {
        BatteryManager batteryManager = (BatteryManager) context.getSystemService(BATTERY_SERVICE);
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    }

    public static String getTimeValue(Context context) {
        return (String) SharedPreferencesUtil.get(context, KEY_TIME, VALUE_TIME_DEFAULT);
    }

    public static String getMinValue(Context context) {
        return (String) SharedPreferencesUtil.get(context, KEY_MIN, VALUE_MIN_DEFAULT);
    }

    public static void setMinValue(Context context, String value) {
        SharedPreferencesUtil.put(context, KEY_MIN, value);
    }

    public static String getMaxValue(Context context) {
        return (String) SharedPreferencesUtil.get(context, KEY_MAX, VALUE_MAX_DEFAULT);
    }

    public static void setMaxValue(Context context, String value) {
        SharedPreferencesUtil.put(context, KEY_MAX, value);
    }

    public static void setFocusView(final View view) {
        if (view != null) {
            view.postDelayed(new Runnable() {
                @Override
                public void run() {
                    view.requestFocus();
                    view.performAccessibilityAction(AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null);
                    view.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_SELECTED);
                }
            }, 500);
        }
    }


    public static String getCurrentTime() {
        return DATE_FORMAT.format(new Date());
    }

}
