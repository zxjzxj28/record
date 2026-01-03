package edu.zju.record.activity;

import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.Common;
import edu.zju.record.util.SharedPreferencesUtil;
import edu.zju.record.util.ToastUtil;

public class TimeActivity extends BaseActivity implements View.OnClickListener {
    private TextView tvTime;
    private TextView tvSub;
    private TextView tvAdd;
    private TextView tvSubmit;
    private BigDecimal mTime;

    private final String COMMAND_SUBMIT = "确定";

    @Override
    int getLayoutRes() {
        return R.layout.activity_time;
    }

    @Override
    void initView() {
        tvTime = findViewById(R.id.tv_time);
        tvSub = findViewById(R.id.tv_sub);
        tvAdd = findViewById(R.id.tv_add);
        tvSubmit = findViewById(R.id.tv_submit);
    }

    @Override
    void initData() {
        tvSub.setOnClickListener(this);
        tvAdd.setOnClickListener(this);
        tvSubmit.setOnClickListener(this);
        String time = Common.getTimeValue(this);
        try {
            mTime = new BigDecimal(time);
        } catch (Exception e) {
            mTime = new BigDecimal(Common.VALUE_TIME_DEFAULT);
        }
        tvTime.setText(String.format("%s%s秒", getString(R.string.set_time_tip), time));
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_TIME;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_TIME;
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
        return R.string.set_time;
    }

    @Override
    String getPreTitle() {
        return null;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_sub:
                if (mTime.floatValue() > 0.11f) {
                    BigDecimal len = new BigDecimal("0.1");
                    mTime = mTime.subtract(len);
                    tvTime.setText(String.format("%s%s秒", getString(R.string.set_time_tip), mTime.setScale(1, RoundingMode.HALF_UP)));
                    TtsUtil.getInstance().speak(this, String.format("%s秒", mTime));
                } else {
                    TtsUtil.getInstance().speak(this, "不得低于0.1秒");
                }
                break;
            case R.id.tv_add:
                BigDecimal len = new BigDecimal("0.1");
                mTime = mTime.add(len);
                tvTime.setText(String.format("%s%s秒", getString(R.string.set_time_tip), mTime.setScale(1, RoundingMode.HALF_UP)));
                TtsUtil.getInstance().speak(this, String.format("%s秒", mTime));
                break;
            case R.id.tv_submit:
                doSubmit();
                break;
            default:
                break;
        }
    }

    private void doSubmit() {
        SharedPreferencesUtil.put(this, Common.KEY_TIME, mTime.setScale(1, RoundingMode.HALF_UP) + "");
        finish();
    }
}
