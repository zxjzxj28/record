package edu.zju.record.widget;

import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import edu.zju.record.R;
import edu.zju.record.listener.DialogClickListener;
import edu.zju.record.listener.DialogInputClickListener;
import edu.zju.record.util.Common;
import edu.zju.record.util.ToastUtil;

public class SaveDialog extends BaseDialog {

    public SaveDialog(final Context context, String str, DialogInputClickListener clickListener) {
        super(context);
        final EditText etTitle = findViewById(R.id.et_title);
        if (!TextUtils.isEmpty(str)) {
            etTitle.setText(str);
        }
        TextView tvSubmit = findViewById(R.id.tv_submit);
        tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String title = etTitle.getText().toString().trim();
                if (clickListener != null) {
                    clickListener.onClickSubmit(title);
                }
                dismiss();
            }
        });
        setOnDismissListener(new OnDismissListener() {
            @Override
            public void onDismiss(DialogInterface dialogInterface) {
                Common.hideProgressDialog();
            }
        });
    }

    @Override
    int getLayoutRes() {
        return R.layout.dialog_save;
    }

}
