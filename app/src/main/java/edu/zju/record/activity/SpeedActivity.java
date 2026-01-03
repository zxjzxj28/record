package edu.zju.record.activity;

import android.view.ViewGroup;
import android.widget.TextView;

import java.util.List;

import edu.zju.record.R;
import edu.zju.record.util.Common;
import edu.zju.record.ifly.TtsUtil;

public class SpeedActivity extends BaseActivity {
    private ViewGroup rgGroup;

    @Override
    int getLayoutRes() {
        return R.layout.activity_speed;
    }

    @Override
    void initView() {
        rgGroup = findViewById(R.id.rg_group);
    }

    @Override
    void initData() {
        setGroupItemClick(rgGroup, index -> {
            changeGroupItemDrawable(rgGroup, index);
            TextView item = (TextView) rgGroup.getChildAt(index);
            if (item != null && item.getTag() instanceof String) {
                try {
                    TtsUtil.getInstance().setSpeed(SpeedActivity.this, item.getTag().toString());
                    TtsUtil.getInstance().speak(SpeedActivity.this, "当前语速为" + item.getText().toString().replace("语速", ""));
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        });
        String tag = TtsUtil.getInstance().getSpeed(this);
        TextView current = rgGroup.findViewWithTag(tag);
        if (current != null) {
            changeItemDrawable(current, true);
            current.setTextColor(getColor(R.color.btn_active));
        }
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_SPEED;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_SPEED;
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
        return R.string.set_speed;
    }

    @Override
    String getPreTitle() {
        return null;
    }

}
