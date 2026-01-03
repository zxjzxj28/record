package edu.zju.record.activity;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.util.Common;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.ToastUtil;

public class SplitActivity extends BaseActivity implements View.OnClickListener {
    private TextView tvMin;
    private TextView tvMinSub;
    private TextView tvMinAdd;
    private EditText etMin;
    private TextView tvMax;
    private TextView tvMaxSub;
    private TextView tvMaxAdd;
    private EditText etMax;
    private TextView tvSubmit;

    private final String COMMAND_SUBMIT = "确定";

    @Override
    int getLayoutRes() {
        return R.layout.activity_split;
    }

    @Override
    void initView() {
        tvMin = findViewById(R.id.tv_min);
        tvMinSub = findViewById(R.id.min_sub);
        tvMinAdd = findViewById(R.id.min_add);
        etMin = findViewById(R.id.et_min);
        tvMax = findViewById(R.id.tv_max);
        tvMaxSub = findViewById(R.id.max_sub);
        tvMaxAdd = findViewById(R.id.max_add);
        etMax = findViewById(R.id.et_max);
        tvSubmit = findViewById(R.id.tv_submit);
    }

    @Override
    void initData() {
        tvMinSub.setOnClickListener(this);
        tvMinAdd.setOnClickListener(this);
        tvMaxSub.setOnClickListener(this);
        tvMaxAdd.setOnClickListener(this);
        tvSubmit.setOnClickListener(this);
        String min = Common.getMinValue(this);
        String max = Common.getMaxValue(this);
        tvMin.setText(String.format("%s%s", getString(R.string.set_split_min), min));
        tvMax.setText(String.format("%s%s", getString(R.string.set_split_max), max));
        etMin.setText(min);
        etMax.setText(max);
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_SPLIT;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_SPLIT;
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
        return R.string.set_split;
    }

    @Override
    String getPreTitle() {
        return null;
    }

    @Override
    public void onClick(View view) {
        String minSrt = etMin.getText().toString();
        String maxStr = etMax.getText().toString();
        int min = 20;
        int max = 40;
        try {
            min = Integer.parseInt(minSrt);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        try {
            max = Integer.parseInt(maxStr);
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        switch (view.getId()) {
            case R.id.min_sub:
                if (min > 16) {
                    min--;
                    etMin.setText(min + "");
                    TtsUtil.getInstance().speak(this, String.format("%s%s", getString(R.string.set_split_min), min));
                } else {
                    TtsUtil.getInstance().speak(this, "最小字数不得小于16个字");
                }
                break;
            case R.id.min_add:
                min++;
                etMin.setText(min + "");
                TtsUtil.getInstance().speak(this, String.format("%s%s", getString(R.string.set_split_min), min));
                break;
            case R.id.max_sub:
                if (max > min) {
                    max--;
                    etMax.setText(max + "");
                    TtsUtil.getInstance().speak(this, String.format("%s%s", getString(R.string.set_split_max), max));
                } else {
                    TtsUtil.getInstance().speak(this, "最大字数不得小于最小字数");
                }
                break;
            case R.id.max_add:
                max++;
                etMax.setText(max + "");
                TtsUtil.getInstance().speak(this, String.format("%s%s", getString(R.string.set_split_max), max));
                break;
            case R.id.tv_submit:
                doSubmit();
                break;
            default:
                break;
        }
    }

    private void doSubmit() {
        String min = etMin.getText().toString();
        String max = etMax.getText().toString();
        if (TextUtils.isEmpty(min)) {
            ToastUtil.showToast(this, "请输入分句的最小字数");
        } else if (TextUtils.isEmpty(max)) {
            ToastUtil.showToast(this, "请输入分句的最大字数");
        } else {
            Common.setMinValue(this, min);
            Common.setMaxValue(this, max);
            finish();
        }
    }
}
