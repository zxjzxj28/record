package edu.zju.record.activity;

import android.content.Context;
import android.content.Intent;
import android.hardware.input.InputManager;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.InputMethod;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.alibaba.fastjson.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import edu.zju.record.R;
import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.util.ActivityManagerUtil;
import edu.zju.record.util.Common;
import edu.zju.record.util.FileUtil;
import edu.zju.record.util.PermissionHelper;
import edu.zju.record.util.StringUtil;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.util.ToastUtil;

public class FileAddActivity extends BaseActivity implements View.OnClickListener {
    private EditText etTitle;
    private TextView tvContentTip;
    private EditText etContent;
    private TextView tvImport;
    private TextView tvSave;

    private FileViewBean fileViewBean;

    private PermissionHelper mPermissionHelper;
    private static final int REQUEST_CODE_SELECT_FILE = 1001;
    private static final int REQUEST_CODE_SPLIT_FILE = 1002;

    @Override
    int getLayoutRes() {
        return R.layout.activity_file_add;
    }

    @Override
    void initView() {
        etTitle = findViewById(R.id.et_title);
        tvContentTip = findViewById(R.id.tv_content_tip);
        etContent = findViewById(R.id.et_content);
        tvImport = findViewById(R.id.tv_import);
        tvSave = findViewById(R.id.tv_save);
    }

    @Override
    void initData() {
        tvImport.setOnClickListener(this);
        tvSave.setOnClickListener(this);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            fileViewBean = (FileViewBean) intent.getExtras().getSerializable(Common.INTENT_KEY_FILE);

            if (fileViewBean != null) {
                etTitle.setText(fileViewBean.title);
                etContent.setText(fileViewBean.content);
            }
        }
        etTitle.setSelection(etTitle.getText().toString().length());

        etContent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                updateTip();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        if (intent != null && intent.getData() != null) {
            Uri uri = intent.getData();
            importByFile(uri);
        }

        try {
            InputMethodManager inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            View view = getCurrentFocus();
            if (inputManager != null && view != null) {
                inputManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateTip() {
        if (tvContentTip != null && etContent != null) {
            String tip = etContent.getText().toString();
            if (TextUtils.isEmpty(tip.trim())) {
                tvContentTip.setText("");
            } else {
                int time = (tip.length() + 299) / 300;
                tvContentTip.setText(String.format("%s个字，预计阅读%s分钟", tip.length(), time));
            }
        }
    }

    public void openFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        startActivityForResult(intent, REQUEST_CODE_SELECT_FILE);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (intent != null && intent.getData() != null) {
            Uri uri = intent.getData();
            importByFile(uri);
        }
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_FILE_ADD;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_FILE_ADD;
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
        return R.string.file_add_title;
    }

    @Override
    String getPreTitle() {
        return null;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_import:
                if (Build.VERSION.SDK_INT < 23) {
                    // 如果系统版本低于23，直接跑应用的逻辑
                    openFile();
                } else {
                    // 当系统为6.0以上时，需要申请权限
                    mPermissionHelper = new PermissionHelper(this);
                    mPermissionHelper.setOnApplyPermissionListener(new PermissionHelper.OnApplyPermissionListener() {
                        @Override
                        public void onAfterApplyAllPermission() {
                            openFile();
                        }
                    });
                    // 如果权限全部申请了，那就直接跑应用逻辑
                    if (mPermissionHelper.isAllRequestedPermissionGranted()) {
                        openFile();
                    } else {
                        // 如果还有权限为申请，而且系统版本大于23，执行申请权限逻辑
                        mPermissionHelper.applyPermissions();
                    }
                }
                break;
            case R.id.tv_save:
                String title = etTitle.getText().toString().trim();
                if (TextUtils.isEmpty(title)) {
                    ToastUtil.showToast(this, getString(R.string.err_title_empty));
                    return;
                }
                String content = etContent.getText().toString().trim();
                if (TextUtils.isEmpty(content)) {
                    ToastUtil.showToast(this, getString(R.string.err_content_empty));
                    return;
                }
//                ArrayList<String> words = StringUtil.getWordsByFile(this, content);
                ArrayList<String> words = StringUtil.getWordsByFileNew(this, content);
//                String words = content;
                Intent intent = new Intent(FileAddActivity.this, FileSplitActivity.class);
                intent.putExtra(Common.INTENT_KEY_TITLE, title);
                intent.putStringArrayListExtra(Common.INTENT_KEY_CONTENT, words);
                intent.putExtra(Common.INTENT_KEY_CONTENT_BASE, content);
                if (fileViewBean != null) {
                    intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                }
                startActivityForResult(intent, REQUEST_CODE_SPLIT_FILE);
                break;
            default:
                break;
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        mPermissionHelper.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_SELECT_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            importByFile(uri);
        } else if (requestCode == REQUEST_CODE_SPLIT_FILE && resultCode == RESULT_OK && data != null) {
            setResult(RESULT_OK, data);
            if (ActivityManagerUtil.getInstance().getActivitySize() <= 2) {
                Intent intent = new Intent(this, HomeActivity.class);
                startActivity(intent);
            }
            finish();
        }
    }


    private void importByFile(Uri uri) {
        String fileName = null;
        String file_content = null;
        fileName = FileUtil.getFileName(this, uri);
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1);
        try {
            if (extension.equalsIgnoreCase("txt")) {
                // 文件类型为txt
                file_content = FileUtil.readTxtFile(this, uri);
            } else if (extension.equalsIgnoreCase("pdf")) {
                // 打开PDF文件的InputStream
                file_content = FileUtil.readPdfFile(this, uri);
                // 文件类型为pdf
            } else if (extension.equalsIgnoreCase("doc")) {
                // 文件类型为word文档
                // 打开PDF文件的InputStream
                file_content = FileUtil.readDocFile(this, uri);
            } else if (extension.equalsIgnoreCase("docx")) {
                file_content = FileUtil.readDocxFile(this, uri);
            } else {
                ToastUtil.showToast(this, "暂时不支持该文件类型");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        etTitle.setText(fileName.substring(0, fileName.lastIndexOf(".")));
        etContent.setText(file_content);
        etTitle.setSelection(etTitle.getText().toString().length());
        Common.setFocusView(tvTitle);
        try {
            InputMethodManager inputManager = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            View view = getCurrentFocus();
            if (inputManager != null && view != null) {
                inputManager.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
