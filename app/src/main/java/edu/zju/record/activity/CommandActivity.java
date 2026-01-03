package edu.zju.record.activity;

import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.adapter.CommandAdapter;
import edu.zju.record.ifly.IvwUtil;
import edu.zju.record.util.Common;

public class CommandActivity extends BaseActivity {
    private RecyclerView rvMain;
    private CommandAdapter adapter;

    private List<String> commandList = Arrays.asList("晓曦晓曦",
            "开启新手提示模式、关闭新手提示模式", "调节语速为X",
            "电池电量", "当前时间、现在几点", "返回主界面、返回主页面", "返回上一页、回到上一页",
            "播放原文", "候选音频选择、录音选择",
            "开始录音、开始录制", "上一句",
            "下一句", "合成、合成录音",
            "筛选全部文档、筛选全部句子、筛选未录制完、筛选已录制完");
    private List<String> commandInfoList = Arrays.asList("唤醒语音提示，可在唤醒语音助手后播报语音命令",
            "开启/关闭新手模式，第一次默认关闭", "调节语音播报速度，X为一至十的数字",
            "提示当前电池电量", "提示当前系统时间", "结束所有页面，返回主页面", "返回上一个页面，相当于点击“返回”按钮",
            "在文档句子列表可使用，相当于点击“播放原文”按钮", "在文档句子列表可使用，相当于点击“录音选择”按钮",
            "在文档句子列表可使用，相当于点击“首次录音”、“再次录音”按钮", "在文档句子列表可使用，相当于点击“上一句”按钮",
            "在文档句子列表可使用，相当于点击“下一句”按钮", "跳转到“录音试听与合成”页",
            "相当于点击“全部文档”、“未录制完”、“已录制完”按钮");


    @Override
    int getLayoutRes() {
        return R.layout.activity_command;
    }

    @Override
    void initView() {
        rvMain = findViewById(R.id.rv_main);
    }

    @Override
    void initData() {
        adapter = new CommandAdapter(this, commandList, commandInfoList);
        rvMain.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        rvMain.setAdapter(adapter);
        rvMain.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
                if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED && child == rvMain.getChildAt(0)) {
                    IvwUtil.getInstance().stopIvw();
                } else if (!IvwUtil.getInstance().hadStarted()) {
                    IvwUtil.getInstance().startIvw();
                }
                return super.onRequestSendAccessibilityEvent(host, child, event);
            }
        });
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_COMMAND;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_COMMAND;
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
        return R.string.set_command;
    }

    @Override
    String getPreTitle() {
        return null;
    }
}
