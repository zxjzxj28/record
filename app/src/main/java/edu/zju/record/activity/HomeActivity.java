package edu.zju.record.activity;

import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityEvent;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.adapter.FileAdapter;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.ifly.IvwUtil;
import edu.zju.record.update.constant.Constant;
import edu.zju.record.update.update.OnCheckUpdateListener;
import edu.zju.record.update.update.OnUpdateListener;
import edu.zju.record.update.update.UpdateManager;
import edu.zju.record.util.Common;
import edu.zju.record.ifly.IFlytekAbilityManager;
import edu.zju.record.util.PermissionHelper;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.ThreadUtil;

import static androidx.recyclerview.widget.RecyclerView.SCROLL_STATE_IDLE;

public class HomeActivity extends BaseActivity implements View.OnClickListener {
    private RecyclerView rvMain;
    private ViewGroup rgGroup;
    private TextView tvAdd;
    private TextView tvSearch;
    private FileAdapter adapter;
    private List<FileViewBean> beanList = new ArrayList<>();
    private int lastItemPosition;
    private int currentPage;
    private int currentStatus = 0;//0全部，1未完成，2已完成
    private boolean isAll;
    private PermissionHelper mPermissionHelper;

    private final int CODE_FILE_ADD = 1000;
    private volatile boolean needRefresh;

    private final String COMMAND_FILE_ALL = "筛选全部文档";
    private final String COMMAND_FILE_UN = "筛选未录制完";
    private final String COMMAND_FILE_DONE = "筛选已录制完";

    private UpdateManager mUpdateManager;
    private ProgressDialog mProgressDialog;

    @Override
    int getLayoutRes() {
        return R.layout.activity_home;
    }

    @Override
    void initView() {
        rgGroup = findViewById(R.id.rg_group);
        rvMain = findViewById(R.id.rv_main);
        tvAdd = findViewById(R.id.tv_add);
        tvSearch = findViewById(R.id.tv_search);
    }

    @Override
    void initData() {
        tvAdd.setOnClickListener(this);
        tvSearch.setOnClickListener(this);

        setGroupItemClick(rgGroup, index -> setDataByStatus(index / 2));
        rgGroup.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public boolean onRequestSendAccessibilityEvent(ViewGroup host, View child, AccessibilityEvent event) {
                if (event.getEventType() == AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED && child instanceof TextView) {
                    if (child == host.getChildAt(0)) {
                        child.setContentDescription(String.format("筛选%s按钮%s", ((TextView) child).getText(), currentStatus == 0 ? "已选中" : "未选中"));
                    } else if (child == host.getChildAt(2)) {
                        child.setContentDescription(String.format("筛选%s按钮%s", ((TextView) child).getText(), currentStatus == 1 ? "已选中" : "未选中"));
                    } else if (child == host.getChildAt(4)) {
                        child.setContentDescription(String.format("筛选%s按钮%s", ((TextView) child).getText(), currentStatus == 2 ? "已选中" : "未选中"));
                    }
                }
                return super.onRequestSendAccessibilityEvent(host, child, event);
            }
        });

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
                if (newState == SCROLL_STATE_IDLE && lastItemPosition == adapter.getItemCount() - 4) {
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                intent.setData(Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            }
        }

        // 当系统为6.0以上时，需要申请权限
        mPermissionHelper = new PermissionHelper(this);
        mPermissionHelper.setOnApplyPermissionListener(new PermissionHelper.OnApplyPermissionListener() {
            @Override
            public void onAfterApplyAllPermission() {
                if (!IFlytekAbilityManager.getInstance().hadInit) {
                    IFlytekAbilityManager.getInstance().initIfy(HomeActivity.this);
                }
            }
        });
        // 如果权限全部申请了，那就直接跑应用逻辑
        if (mPermissionHelper.isAllRequestedPermissionGranted()) {
            if (!IFlytekAbilityManager.getInstance().hadInit) {
                IFlytekAbilityManager.getInstance().initIfy(HomeActivity.this);
            }
        } else {
            // 如果还有权限为申请，而且系统版本大于23，执行申请权限逻辑
            mPermissionHelper.applyPermissions();
        }

        initProgressDialog();
        mUpdateManager = UpdateManager.getInstance();
        mUpdateManager.checkUpdate(Constant.VERSION_INFO_URL, new OnCheckUpdateListener() {
            @Override
            public void onFindNewVersion(String versionName, String title, String content, String url) {
                content = "最新版本号: " + versionName + "\n" + content;
                buildNewVersionDialog(title, content, url);
            }

            @Override
            public void onNewest() {
                dismissProgressDialog();
            }
        });
    }

    @Override
    void getData() {
        ThreadUtil.execute(new Runnable() {
            @Override
            public void run() {
                if (needRefresh) {
                    if (rvMain != null) {
                        rvMain.scrollTo(0, 0);
                    }
                    if (rgGroup != null) {
                        rgGroup.post(new Runnable() {
                            @Override
                            public void run() {
                                changeGroupItemStyle(rgGroup, 0);
                            }
                        });
                    }
                    currentStatus = 0;
                    currentPage = 0;
                    isAll = false;
                }
                final List<FileViewBean> list;
                if (currentStatus == 0) {
                    list = getDatabase().fileViewDao().getAll(currentPage);
                } else if (currentStatus == 1) {
                    list = getDatabase().fileViewDao().getAll(currentPage, Common.STATUS_DEFAULT);
                } else {
                    list = getDatabase().fileViewDao().getAll(currentPage, Common.STATUS_COMPLETE);
                }
                if (list != null && rvMain != null) {
                    rvMain.post(() -> {
                        if (currentPage == 0) {
                            beanList.clear();
                        }
                        beanList.addAll(list);
                        adapter.notifyDataSetChanged();
                    });
                }
                if (list == null || list.size() < 10) {
                    isAll = true;
                }
                adapter.setState(FileAdapter.STATE_HIDE);
                if (needRefresh) {
                    needRefresh = false;
                    selectFirstItem();
                }
            }
        });
    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_HOME;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_HOME;
    }

    @Override
    List<String> getCommandList() {
        List<String> result = new ArrayList<>(Arrays.asList(COMMAND_FILE_ALL, COMMAND_FILE_UN, COMMAND_FILE_DONE));
        result.addAll(Common.COMMON_COMMAND_LIST);
        return result;
    }

    @Override
    void onCommand(String command) {
        switch (command) {
            case COMMAND_FILE_ALL:
                setDataByStatus(0);
                changeGroupItemStyle(rgGroup, 0);
                TtsUtil.getInstance().speak(this, "已执行命令" + command);
                break;
            case COMMAND_FILE_UN:
                setDataByStatus(1);
                changeGroupItemStyle(rgGroup, 2);
                TtsUtil.getInstance().speak(this, "已执行命令" + command);
                break;
            case COMMAND_FILE_DONE:
                setDataByStatus(2);
                changeGroupItemStyle(rgGroup, 4);
                TtsUtil.getInstance().speak(this, "已执行命令" + command);
                break;
            default:
                break;
        }
    }

    @Override
    int getTitleRes() {
        return R.string.app_home;
    }

    @Override
    String getPreTitle() {
        return null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        getData();
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_add:
                startActivityForResult(new Intent(this, FileAddActivity.class), CODE_FILE_ADD);
                break;
            case R.id.tv_search:
                startActivity(new Intent(this, SearchActivity.class));
                break;
            default:
                break;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODE_FILE_ADD) {
            needRefresh = true;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mPermissionHelper.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    private void setDataByStatus(int status) {
        if (rvMain != null) {
            rvMain.scrollTo(0, 0);
        }
        currentStatus = status;
        currentPage = 0;
        isAll = false;
        getData();
    }

    private void selectFirstItem() {
        if (rvMain != null && beanList.size() > 0) {
            View view = rvMain.getChildAt(0);
            Common.setFocusView(view);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        IvwUtil.getInstance().destroyIvw();
        if (esrHelper != null) {
            esrHelper.destroy();
        }
    }

    private void initProgressDialog() {
        mProgressDialog = new ProgressDialog(this);
        mProgressDialog.setTitle("版本更新");
        mProgressDialog.setMessage("安装包下载中，请稍候...");
        mProgressDialog.setMax(100);
        mProgressDialog.setIcon(R.mipmap.logo);
        mProgressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        mProgressDialog.setCancelable(false);
        mProgressDialog.setCanceledOnTouchOutside(false);
        mProgressDialog.setButton(DialogInterface.BUTTON_NEGATIVE, "取消", new DialogInterface
                .OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                mUpdateManager.cancleUpdate();
            }
        });
    }

    private void buildNewVersionDialog(String title, String message, String url) {
        if (TextUtils.isEmpty(title)) {
            title = "发现新版本";
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(title)
                .setIcon(R.mipmap.logo)
                .setMessage(message)
                .setPositiveButton("更新", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        mUpdateManager.startToUpdate(url, mOnUpdateListener);
                    }
                })
                .setNegativeButton("取消", null)
                .create();
        dialog.show();
    }

    private OnUpdateListener mOnUpdateListener = new OnUpdateListener() {
        @Override
        public void onStartUpdate() {
            mProgressDialog.show();
        }

        @Override
        public void onProgress(int progress) {
            mProgressDialog.setProgress(progress);
        }

        @Override
        public void onApkDownloadFinish(String apkPath) {
            Log.e("tag", "newest apk download finish. apkPath: " + apkPath);
            dismissProgressDialog();
            //所有的更新全部在updateManager中完成，Activity在这里只是做一些界面上的处理
        }

        @Override
        public void onUpdateFailed() {
            Log.e("tag", "update failed.");
            dismissProgressDialog();
        }

        @Override
        public void onUpdateCanceled() {
            Log.e("tag", "update cancled.");
            dismissProgressDialog();
        }

        @Override
        public void onUpdateException() {
            Log.e("tag", "update exception.");
            dismissProgressDialog();
        }
    };

    private void dismissProgressDialog() {
        mProgressDialog.setProgress(0);
        if (mProgressDialog.isShowing())
            mProgressDialog.dismiss();
    }
}
