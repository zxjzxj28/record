package edu.zju.record.activity;

import android.content.Intent;
import android.media.MediaPlayer;
import android.text.TextUtils;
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
import edu.zju.record.adapter.SelectAdapter;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.Common;
import edu.zju.record.util.HandlerUtil;
import edu.zju.record.util.MediaPlayerUtil;
import edu.zju.record.util.SoundPoolUtils;
import edu.zju.record.util.StringUtil;
import edu.zju.record.util.ThreadUtil;

public class SelectActivity extends BaseActivity {

    private RecyclerView rvMain;
    private TextView tvSubmit;

    private SelectAdapter adapter;
    private List<RecordBean> beanList = new ArrayList<>();

    private FileViewBean fileViewBean;
    private WordBean wordBean;
    private int selectIndex = 0;

    private final String COMMAND_SUBMIT = "确定";

    @Override
    int getLayoutRes() {
        return R.layout.activity_select;
    }

    @Override
    void initView() {
        rvMain = findViewById(R.id.rv_main);
        tvSubmit = findViewById(R.id.tv_submit);
    }

    @Override
    void initData() {
        adapter = new SelectAdapter(this, beanList, index -> {
            selectIndex = index;
            adapter.setCheckedItem(index);
            MediaPlayerUtil.getInstance().stop();
            TtsUtil.getInstance().speak(SelectActivity.this, "已选中候选" + (index + 1));
            doSubmit();
        });
        rvMain.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        rvMain.setAdapter(adapter);

        rvMain.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
                int index = -1;
                for (int i = 0; i < rvMain.getChildCount(); i++) {
                    if (child == rvMain.getChildAt(i)) {
                        index = i;
                        break;
                    }
                }
                if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED && index >= 0) {
                    final int curIndex = index;
                    HandlerUtil.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            MediaPlayerUtil.getInstance().play(beanList.get(curIndex).path, new MediaPlayer.OnCompletionListener() {
                                @Override
                                public void onCompletion(MediaPlayer mediaPlayer) {
                                    SoundPoolUtils.getInstance().playEnd();
                                }
                            });
                        }
                    }, 1000);
                }
                return super.onRequestSendAccessibilityEvent(host, child, event);
            }
        });

//        tvSubmit.setOnClickListener(view -> {
//            doSubmit();
//        });
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getExtras().getSerializable(Common.INTENT_KEY_FILE);
            wordBean = (WordBean) intent.getExtras().getSerializable(Common.INTENT_KEY_WORD);
        }
    }

    @Override
    void getData() {
        ThreadUtil.execute(() -> {
            final List<RecordBean> list = getDatabase().recordDao().getAll(wordBean.wordId);
            if (list != null && rvMain != null) {
                rvMain.post(() -> {
                    beanList.clear();
                    beanList.addAll(list);
                    adapter.notifyDataSetChanged();
                });
            }
        });
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_SELECT;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_SELECT;
    }

    @Override
    List<String> getCommandList() {
        List<String> result = new ArrayList<>(Arrays.asList(COMMAND_SUBMIT));
        result.addAll(Common.COMMON_COMMAND_LIST);
        return result;
    }

    @Override
    void onCommand(String command) {
        if (TextUtils.equals(COMMAND_SUBMIT, command)) {
            doSubmit();
        }
    }

    @Override
    int getTitleRes() {
        return R.string.record_list;
    }

    @Override
    String getPreTitle() {
        return wordBean != null ? StringUtil.getShowWordTxt(wordBean.content) : null;
    }

    private void doSubmit() {
        ThreadUtil.execute(new Runnable() {
            @Override
            public void run() {
                if (beanList != null) {
                    for (int i = 0; i < beanList.size(); i++) {
                        if (i == selectIndex) {
                            beanList.get(i).status = Common.STATUS_COMPLETE;
//                        } else {
//                            beanList.get(i).status = Common.STATUS_DELETE;
                        }
                    }
                    getDatabase().recordDao().updateBean(beanList);
//                    finish();
                }
            }
        });
    }
}
