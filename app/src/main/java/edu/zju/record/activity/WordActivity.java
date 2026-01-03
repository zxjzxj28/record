package edu.zju.record.activity;

import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.adapter.WordAdapter;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.ifly.IvwUtil;
import edu.zju.record.util.Common;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.ThreadUtil;

public class WordActivity extends BaseActivity {
    private ViewGroup rgGroup;
    private RecyclerView rvMain;

    private WordAdapter adapter;
    private List<WordBean> beanList = new ArrayList<>();
    private FileViewBean fileViewBean = null;

    private final String COMMAND_WORD_ALL = "筛选全部句子";
    private final String COMMAND_WORD_UN = "筛选未录制完";
    private final String COMMAND_WORD_DONE = "筛选已录制完";
    private int currentStatus = -1;

    @Override
    int getLayoutRes() {
        return R.layout.activity_word;
    }

    @Override
    void initView() {
        rgGroup = findViewById(R.id.rg_group);
        rvMain = findViewById(R.id.rv_main);
    }

    @Override
    void initData() {
        if (getIntent() != null && getIntent().getExtras() != null) {
            fileViewBean = (FileViewBean) getIntent().getSerializableExtra(Common.INTENT_KEY_FILE);
        }
        setGroupItemClick(rgGroup, index -> {
            getDataByStatus(index / 2);
        });
        rgGroup.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
                if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED && child instanceof TextView) {
                    if (child == host.getChildAt(0)) {
                        child.setContentDescription("筛选" + ((TextView) child).getText() + "按钮" + (currentStatus == 0 ? "已选中" : "未选中"));
                    } else if (child == host.getChildAt(2)) {
                        child.setContentDescription("筛选" + ((TextView) child).getText() + "按钮" + (currentStatus == 1 ? "已选中" : "未选中"));
                    } else if (child == host.getChildAt(4)) {
                        child.setContentDescription("筛选" + ((TextView) child).getText() + "按钮" + (currentStatus == 2 ? "已选中" : "未选中"));
                    } else if (child == host.getChildAt(6)) {
                        child.setContentDescription("筛选" + ((TextView) child).getText() + "按钮" + (currentStatus == 3 ? "已选中" : "未选中"));
                    }
                }
                return super.onRequestSendAccessibilityEvent(host, child, event);
            }
        });
        adapter = new WordAdapter(this, beanList, index -> {
            Intent intent = new Intent(this, RecordActivity.class);
            intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
            intent.putExtra(Common.INTENT_KEY_WORD, beanList.get(index));
            intent.putExtra(Common.INTENT_KEY_INDEX, index);
            startActivity(intent);
        });
        rvMain.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        rvMain.setAdapter(adapter);

    }

    @Override
    void getData() {
        ThreadUtil.execute(() -> {
            if (fileViewBean != null) {
                final List<WordBean> list = getDatabase().wordDao().getAll(fileViewBean.fileId);
                if (list != null && rvMain != null) {
                    rvMain.post(() -> {
                        beanList.clear();
                        beanList.addAll(list);
                        adapter.notifyDataSetChanged();
                    });
                }
            }
        });
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_WORD;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_WORD;
    }

    @Override
    List<String> getCommandList() {
        List<String> result = new ArrayList<>(Arrays.asList(COMMAND_WORD_ALL, COMMAND_WORD_UN, COMMAND_WORD_DONE));
        result.addAll(Common.COMMON_COMMAND_LIST);
        return result;
    }

    @Override
    void onCommand(String command) {
        switch (command) {
            case COMMAND_WORD_ALL:
                getDataByStatus(0);
                changeGroupItemStyle(rgGroup, 0);
                TtsUtil.getInstance().speak(this, "已执行命令" + command);
                break;
            case COMMAND_WORD_UN:
                getDataByStatus(1);
                changeGroupItemStyle(rgGroup, 2);
                TtsUtil.getInstance().speak(this, "已执行命令" + command);
                break;
            case COMMAND_WORD_DONE:
                getDataByStatus(2);
                changeGroupItemStyle(rgGroup, 4);
                TtsUtil.getInstance().speak(this, "已执行命令" + command);
                break;
            default:
                break;
        }
    }

    @Override
    int getTitleRes() {
        return R.string.word_list_title;
    }

    @Override
    String getPreTitle() {
        return fileViewBean != null ? fileViewBean.title : null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        getData();
    }

    private void getDataByStatus(final int status) {
        if (currentStatus == status) {
            return;
        }
        if (currentStatus == 3) {
            IvwUtil.getInstance().startIvw();
        }
        currentStatus = status;
        ThreadUtil.execute(() -> {
            if (fileViewBean != null) {
                final List<WordBean> list;
                if (status == 0 || status == 3) {
                    list = getDatabase().wordDao().getAll(fileViewBean.fileId);
                } else if (status == 1) {
                    list = getDatabase().wordDao().getAll(fileViewBean.fileId, Common.STATUS_DEFAULT, Common.STATUS_HAD_READ);
                } else {
                    list = getDatabase().wordDao().getAll(fileViewBean.fileId, Common.STATUS_COMPLETE);
                }
                if (status == 3) {
                    IvwUtil.getInstance().stopIvw();
                    TtsUtil.getInstance().speak(WordActivity.this, "演讲跟读模式已选中，语音控制已关闭");
                }
                if (list != null && rvMain != null) {
                    rvMain.post(() -> {
                        beanList.clear();
                        beanList.addAll(list);
                        adapter.setStatus(status);
                        adapter.notifyDataSetChanged();
                    });
                }
            }
        });
    }
}
