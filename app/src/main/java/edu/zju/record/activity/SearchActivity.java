package edu.zju.record.activity;

import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.adapter.FileAdapter;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.util.Common;
import edu.zju.record.util.ThreadUtil;

import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE;

public class SearchActivity extends BaseActivity {
    private EditText etInput;
    private RecyclerView rvMain;
    private FileAdapter adapter;
    private List<FileViewBean> beanList = new ArrayList<>();
    private int lastItemPosition;
    private int currentPage;
    private boolean isAll;

    @Override
    int getLayoutRes() {
        return R.layout.activity_search;
    }

    @Override
    void initView() {
        etInput = findViewById(R.id.et_input);
        rvMain = findViewById(R.id.rv_main);
    }

    @Override
    void initData() {
        adapter = new FileAdapter(this, beanList, index -> {
            Intent intent = new Intent(this, FileActivity.class);
            intent.putExtra(Common.INTENT_KEY_FILE, beanList.get(index));
            intent.putExtra(Common.INTENT_KEY_TITLE, beanList.get(index).title);
            intent.putExtra(Common.INTENT_KEY_NUM, beanList.get(index).num);
            intent.putExtra(Common.INTENT_KEY_TOTAL, beanList.get(index).total);
            startActivity(intent);
        });
        rvMain.setLayoutManager(new LinearLayoutManager(this, RecyclerView.VERTICAL, false));
        rvMain.setAdapter(adapter);
        rvMain.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                if (newState == SCROLL_STATE_IDLE && lastItemPosition == adapter.getItemCount()) {
                    if (!isAll) {
                        adapter.setState(FileAdapter.STATE_LOADING);
                        currentPage++;
                        getData();
                    }
                }
            }

            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
                if (layoutManager instanceof LinearLayoutManager) {
                    LinearLayoutManager manager = (LinearLayoutManager) layoutManager;
                    int firstVisibleItem = manager.findFirstVisibleItemPosition();
                    int l = manager.findLastCompletelyVisibleItemPosition();
                    lastItemPosition = firstVisibleItem + (l - firstVisibleItem) + 1;

                }
            }
        });
        etInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                getData();
            }
        });
    }

    @Override
    void getData() {
        ThreadUtil.execute(new Runnable() {
            @Override
            public void run() {
                String txt = etInput.getText().toString().trim();
                final List<FileViewBean> list = getDatabase().fileViewDao().getAll(currentPage, "%" + txt + "%");
                if (list != null && rvMain != null) {
                    rvMain.post(new Runnable() {
                        @Override
                        public void run() {
                            beanList.clear();
                            beanList.addAll(list);
                            adapter.notifyDataSetChanged();
                        }
                    });
                }
                if (list == null || list.size() < 10) {
                    isAll = true;
                }
                adapter.setState(FileAdapter.STATE_HIDE);
            }
        });
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_SEARCH;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_SEARCH;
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
        return R.string.app_search;
    }

    @Override
    String getPreTitle() {
        return null;
    }
}
