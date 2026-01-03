package edu.zju.record.activity;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.listener.DialogClickListener;
import edu.zju.record.util.Common;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.widget.FileDeleteDialog;

public class FileActivity extends BaseActivity implements View.OnClickListener {
    private TextView tvWord;
    private TextView tvListen;
    private TextView tvEdit;
    private TextView tvDel;

    private FileViewBean fileViewBean;
    private String title;
    private int num;
    private int total;
    private FileDeleteDialog deleteDialog;
    private final int CODE = 1001;

    private final String COMMAND_COMPOSE = "合成";

    @Override
    int getLayoutRes() {
        return R.layout.activity_file;
    }

    @Override
    void initView() {
        tvWord = findViewById(R.id.tv_word);
        tvListen = findViewById(R.id.tv_listen);
        tvEdit = findViewById(R.id.tv_edit);
        tvDel = findViewById(R.id.tv_delete);
    }

    @Override
    void initData() {
        tvWord.setOnClickListener(this);
        tvListen.setOnClickListener(this);
        tvEdit.setOnClickListener(this);
        tvDel.setOnClickListener(this);
        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getExtras().getSerializable(Common.INTENT_KEY_FILE);
            title = intent.getExtras().getString(Common.INTENT_KEY_TITLE);
            num = intent.getExtras().getInt(Common.INTENT_KEY_NUM, 0);
            total = intent.getExtras().getInt(Common.INTENT_KEY_TOTAL, 1);
            if (title == null) {
                title = "";
            }
            if (title.length() > 15) {
                title = title.substring(0, 15);
            }
            title += " 文档处理菜单（步骤3/7）";
        }
        setTitleStr(title);
        setSubtitle(num, total);
        tvEdit.setEnabled(num == 0);
        tvListen.setEnabled(num != 0);
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_FILE;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_FILE;
    }

    @Override
    List<String> getCommandList() {
        List<String> result = new ArrayList<>(Arrays.asList(COMMAND_COMPOSE));
        result.addAll(Common.COMMON_COMMAND_LIST);
        return result;
    }

    @Override
    void onCommand(String command) {
        switch (command) {
            case COMMAND_COMPOSE: {
                Intent intent = new Intent(this, ListenActivity.class);
                intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                startActivity(intent);
            }
            break;
            default:
                break;
        }
    }

    @Override
    int getTitleRes() {
        return -1;
    }

    @Override
    String getPreTitle() {
        return fileViewBean != null ? fileViewBean.title : null;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_word: {
                Intent intent = new Intent(this, WordActivity.class);
                intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                startActivity(intent);
            }
            break;
            case R.id.tv_listen: {
                Intent intent = new Intent(this, ListenActivity.class);
                intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                startActivity(intent);
            }
            break;
            case R.id.tv_edit: {
                Intent intent = new Intent(this, FileAddActivity.class);
                intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                startActivityForResult(intent, CODE);
            }
            break;
            case R.id.tv_delete: {
                if (deleteDialog != null) {
                    deleteDialog.dismiss();
                }
                deleteDialog = new FileDeleteDialog(this, new DialogClickListener() {
                    @Override
                    public void onClickBtn(int position) {
                        if (position == 0) {
                            TtsUtil.getInstance().speak(FileActivity.this, "取消删除");
                            deleteDialog.dismiss();
                        } else if (position == 1) {
                            ThreadUtil.execute(new Runnable() {
                                @Override
                                public void run() {
                                    FileBean bean = getDatabase().fileDao().getBean(fileViewBean.fileId);
                                    if (bean != null) {
                                        bean.status = Common.STATUS_DELETE;
                                        getDatabase().fileDao().updateBean(bean);
                                    }
                                    TtsUtil.getInstance().speak(FileActivity.this, "已删除");
                                    deleteDialog.dismiss();
                                    finish();
                                }
                            });
                        }
                    }
                });
                deleteDialog.show();
            }
            break;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CODE && resultCode == RESULT_OK) {
            if (data != null && data.getExtras() != null) {
                fileViewBean = (FileViewBean) data.getExtras().getSerializable(Common.INTENT_KEY_FILE);
                title = data.getExtras().getString(Common.INTENT_KEY_TITLE);
                num = data.getExtras().getInt(Common.INTENT_KEY_NUM, 0);
                total = data.getExtras().getInt(Common.INTENT_KEY_TOTAL, 1);
                setTitleStr(title);
                setSubtitle(num, total);
                tvEdit.setEnabled(num == 0);
                tvListen.setEnabled(num != 0);
            }
        }
    }
}
