package edu.zju.record.activity;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import edu.zju.record.R;
import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.ifly.TtsUtil;
import edu.zju.record.util.Common;
import edu.zju.record.util.StringUtil;
import edu.zju.record.util.ThreadUtil;
import edu.zju.record.util.ToastUtil;

public class FileSplitActivity extends BaseActivity implements View.OnClickListener {
    private TextView tvTips;
    private EditText etContent;
    private TextView tvSave;

    private String title;
    private String contentBase;
    private ArrayList<String> wordList;

    private String totalWord;

    private FileViewBean fileViewBean;

    @Override
    int getLayoutRes() {
        return R.layout.activity_file_split;
    }

    @Override
    void initView() {
        tvTips = findViewById(R.id.tv_tips);
        etContent = findViewById(R.id.et_content);
        tvSave = findViewById(R.id.tv_save);
    }

    @Override
    void initData() {
//        tvTitle.setText(String.format("%s表示短切分符号(逗号、顿号等)\n" +
//                "%s表示长切分符号(句号、叹号等)\n" +
//                "可在下方编辑框自行添加切分符号\n" +
//                "为保证录音质量，请确保每条分句字数不低于16个字", StringUtil.STR_SPLIT, StringUtil.STR_SPLIT_LONG));
        tvSave.setOnClickListener(this);

        Intent intent = getIntent();
        if (intent != null && intent.getExtras() != null) {
            title = intent.getExtras().getString(Common.INTENT_KEY_TITLE);
            wordList = intent.getExtras().getStringArrayList(Common.INTENT_KEY_CONTENT);
            contentBase = intent.getExtras().getString(Common.INTENT_KEY_CONTENT_BASE);

            if (wordList != null) {
                StringBuilder totalBuilder = new StringBuilder();
                StringBuilder stringBuilder = new StringBuilder();
                for (int i = 0; i < wordList.size(); i++) {
                    String str = wordList.get(i);

                    stringBuilder.append("分句").append(i + 1).append("：")
                            .append(str.replace("\\n", "\n")
                                    .replace(StringUtil.STR_SPLIT_SHORT, " ")
                                    .replace("  ", " "));
                    String tmp = str.replace("\\n", "\n")
                            .replace("\n", "");
                    totalBuilder.append(tmp);

                    totalBuilder.append(tmp);
                }
                String words = stringBuilder.toString();
                if (words.endsWith("\n")) {
                    words = words.substring(0, words.length() - 1);
                }
                etContent.setText(words);

                totalWord = totalBuilder.toString();
                if (totalWord.endsWith("\n")) {
                    totalWord = totalWord.substring(0, totalWord.length() - 1);
                }
            }

            fileViewBean = (FileViewBean) intent.getExtras().getSerializable(Common.INTENT_KEY_FILE);
        }
        Common.setFocusView(etContent);
    }

    @Override
    void getData() {

    }

    @Override
    String getPageKey() {
        return Common.PAGE_KEY_FILE_SPLIT;
    }

    @Override
    String getPageTip() {
        return Common.PAGE_TIP_FILE_SPLIT;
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
        return R.string.file_split_title;
    }

    @Override
    String getPreTitle() {
        return null;
    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.tv_save:
                if (TextUtils.isEmpty(title)) {
                    ToastUtil.showToast(this, getString(R.string.err_split_title_empty));
                    return;
                }
                final String content = etContent.getText().toString().trim();
                if (TextUtils.isEmpty(content)) {
                    ToastUtil.showToast(this, getString(R.string.err_split_content_empty));
                    return;
                }
                Common.showProgressDialog(this);
                ThreadUtil.execute(new Runnable() {
                    @Override
                    public void run() {
                        if (FileSplitActivity.this.fileViewBean != null) {
                            FileBean bean = getDatabase().fileDao().getBean(FileSplitActivity.this.fileViewBean.fileId);
                            if (bean != null) {
                                bean.status = Common.STATUS_DELETE;
                                getDatabase().fileDao().updateBean(bean);
                                List<WordBean> wordBeanList = getDatabase().wordDao().getAll(FileSplitActivity.this.fileViewBean.fileId);
                                if (wordBeanList != null && wordBeanList.size() > 0) {
                                    getDatabase().wordDao().deleteBean(wordBeanList);
                                }
                            }
                        }
                        FileBean bean = new FileBean();
                        long time = System.currentTimeMillis();
                        bean.fileId = "file" + time;
                        bean.title = title;
                        bean.content = contentBase;
                        bean.status = Common.STATUS_DEFAULT;
                        bean.addTime = time;
                        getDatabase().fileDao().insertBean(bean);

//                        List<String> words = StringUtil.getWordsByFileSave(FileSplitActivity.this, content);
//                        List<String> words = StringUtil.getWordsByFileSave(FileSplitActivity.this, content);
                        String[] words = content.split("\n");
                        List<WordBean> beanList = new ArrayList<>();
                        for (int i = 0; i < words.length; i++) {
                            WordBean wordBean = new WordBean();
                            wordBean.wordId = "word" + (time + i);
                            wordBean.fileId = bean.fileId;
                            String word = words[i].trim();
                            int start = word.indexOf("：");
                            if (start > 0) {
                                word = word.substring(start + 1);
                            }
                            wordBean.content = StringUtil.getRealWordTxt(totalWord, word);
                            wordBean.status = Common.STATUS_DEFAULT;
                            beanList.add(wordBean);
                        }
                        getDatabase().wordDao().insertBean(beanList);
                        Common.hideProgressDialog();

                        if (getIntent() != null) {
                            Intent intent = new Intent();
                            FileViewBean fileViewBean = getDatabase().fileViewDao().getBean(bean.fileId);
                            intent.putExtra(Common.INTENT_KEY_FILE, fileViewBean);
                            intent.putExtra(Common.INTENT_KEY_TITLE, title);
                            intent.putExtra(Common.INTENT_KEY_NUM, fileViewBean.num);
                            intent.putExtra(Common.INTENT_KEY_TOTAL, fileViewBean.total);
                            setResult(RESULT_OK, intent);
                        }
                        TtsUtil.getInstance().speak(FileSplitActivity.this, getString(R.string.speak_tip_split_finish));
                        finish();
                    }
                });
                break;
            default:
                break;
        }
    }

}
