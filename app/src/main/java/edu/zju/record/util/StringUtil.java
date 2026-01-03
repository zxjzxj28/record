package edu.zju.record.util;

import android.content.Context;
import android.text.TextUtils;


import org.wltea.analyzer.core.IKSegmenter;
import org.wltea.analyzer.core.Lexeme;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

import edu.zju.record.R;

public class StringUtil {
    public final static String STR_SPLIT_SHORT = "￥";
    public final static String STR_SPLIT_MID = "￥￥";
    public final static String STR_SPLIT_LONG = "￥￥￥";

    public static String getProgressString(Context context, int num, int total) {
        return String.format("%s%s/%s", context.getString(R.string.app_record_progress), num, total);
    }

    public static String getProgressString(Context context, int status) {
        return String.format("%s%s", context.getString(R.string.app_record_progress), status == Common.STATUS_COMPLETE ? "已录制" : "未录制");
    }

    public static ArrayList<String> getWordsByFile(Context context, String file) {
        ArrayList<String> list = new ArrayList<>();
        if (TextUtils.isEmpty(file)) {
            return list;
        }
        int min = 16;
        int max = 40;
        try {
            min = Integer.parseInt(Common.getMinValue(context));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        try {
            max = Integer.parseInt(Common.getMaxValue(context));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        if (TextUtils.isEmpty(file)) {
            return list;
        }
        String[] words = file.replace("？", STR_SPLIT_LONG)
                .replace("?", STR_SPLIT_LONG)
                .replace("！", STR_SPLIT_LONG)
                .replace("!", STR_SPLIT_LONG)
                .replace("。", STR_SPLIT_LONG)
                .replace(".", STR_SPLIT_LONG)
                .replace("，", STR_SPLIT_LONG)
                .replace(",", STR_SPLIT_LONG)
                .replace("；", STR_SPLIT_LONG)
                .replace(";", STR_SPLIT_LONG)
                .replace(":", STR_SPLIT_LONG)
                .replace("：", STR_SPLIT_LONG)
                .replace("、", STR_SPLIT_LONG)
                .replace("\n", "")
                .replace("\t", "")
                .replace("\r", "")
                .replace("  ", " ")
                .replace(STR_SPLIT_LONG, STR_SPLIT_LONG)
                .split(STR_SPLIT_LONG);
        StringBuilder temp = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String[] word = words[i].split("，");
            for (int j = 0; j < word.length; j++) {
                String curStr = word[j].trim();
                if (temp.length() < min) {
                    if (temp.length() + curStr.length() > max) {
                        if (temp.length() >= min) {
                            list.add(temp.toString() + "\n");
                            temp.delete(0, temp.length());
                            temp.append(curStr).append(" ");
                        } else {
                            temp.append(curStr).append(" ");
                            list.add(temp.toString() + "\n");
                            temp.delete(0, temp.length());
                        }
                        continue;
                    }
                    if ((temp.length() + curStr.length() >= min) && (temp.length() + curStr.length() <= max)) {
                        temp.append(curStr).append(" ");
                        list.add(temp.toString() + "\n");
                        temp.delete(0, temp.length());
                        continue;
                    }
                } else {
                    list.add(temp.toString() + "\n");
                    temp.delete(0, temp.length());
                }
                temp.append(curStr).append(" ");
            }
        }
        if (temp.length() > 0) {
            if (temp.length() < min && list.size() > 0) {
                String last = list.get(list.size() - 1);
                list.remove(list.size() - 1);
                list.add(last.replace("\n", "") + temp.toString() + "\n");
            } else {
                list.add(temp.toString() + "\n");
            }
            temp.delete(0, temp.length());
        }
        return list;
    }

    public static List<String> getWordsByFileSave(Context context, String file) {
        int min = 16;
        int max = 40;
        try {
            min = Integer.parseInt(Common.getMinValue(context));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        try {
            max = Integer.parseInt(Common.getMaxValue(context));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        List<String> list = new ArrayList<>();
        if (TextUtils.isEmpty(file)) {
            return list;
        }
        String[] words = file.replace("？", STR_SPLIT_LONG)
                .replace("?", STR_SPLIT_LONG)
                .replace("！", STR_SPLIT_LONG)
                .replace("!", STR_SPLIT_LONG)
                .replace("。", STR_SPLIT_LONG)
                .replace(".", STR_SPLIT_LONG)
                .replace("，", STR_SPLIT_LONG)
                .replace(",", STR_SPLIT_LONG)
                .replace("；", STR_SPLIT_LONG)
                .replace(";", STR_SPLIT_LONG)
                .replace(":", STR_SPLIT_LONG)
                .replace("：", STR_SPLIT_LONG)
                .replace("、", STR_SPLIT_LONG)
                .replace("\n", "")
                .replace("\t", "")
                .replace("\r", "")
                .replace("  ", " ")
                .replace(STR_SPLIT_LONG, STR_SPLIT_LONG)
                .split(STR_SPLIT_LONG);
        StringBuilder temp = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            String[] word = words[i].split("，");
            for (int j = 0; j < word.length; j++) {
                String curStr = word[j].trim();
                if (temp.length() < min) {
                    if (temp.length() + curStr.length() > max) {
                        if (temp.length() >= min) {
                            list.add(temp.toString());
                            temp.delete(0, temp.length());
                            temp.append(curStr).append(" ");
                        } else {
                            temp.append(curStr).append(" ");
                            list.add(temp.toString());
                            temp.delete(0, temp.length());
                        }
                        continue;
                    }
                    if ((temp.length() + curStr.length() >= min) && (temp.length() + curStr.length() <= max)) {
                        temp.append(curStr).append(" ");
                        list.add(temp.toString());
                        temp.delete(0, temp.length());
                        continue;
                    }
                } else {
                    list.add(temp.toString());
                    temp.delete(0, temp.length());
                }
                temp.append(curStr).append(" ");
            }
        }
        if (temp.length() > 0) {
            if (temp.length() < min && list.size() > 0) {
                String last = list.get(list.size() - 1);
                list.remove(list.size() - 1);
                list.add(last + temp.toString());
            } else {
                list.add(temp.toString());
            }
            temp.delete(0, temp.length());
        }
        return list;
    }


    public static ArrayList<String> getWordsByFileNew(Context context, String file) {
        ArrayList<String> list = new ArrayList<>();
        if (TextUtils.isEmpty(file)) {
            return list;
        }
        int min = 8;
        int max = 18;
        try {
            min = Integer.parseInt(Common.getMinValue(context));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        try {
            max = Integer.parseInt(Common.getMaxValue(context));
        } catch (NumberFormatException e) {
            e.printStackTrace();
        }
        if (TextUtils.isEmpty(file)) {
            return list;
        }
        file = file.replace("？", STR_SPLIT_LONG)
                .replace("?", STR_SPLIT_LONG)
                .replace("！", STR_SPLIT_LONG)
                .replace("!", STR_SPLIT_LONG)
                .replace("。", STR_SPLIT_LONG)
                .replace(".", STR_SPLIT_LONG)
                .replace("，", STR_SPLIT_MID)
                .replace(",", STR_SPLIT_MID)
                .replace("；", STR_SPLIT_MID)
                .replace(";", STR_SPLIT_MID)
                .replace(":", STR_SPLIT_MID)
                .replace("：", STR_SPLIT_MID)
                .replace("、", "")
                .replace("\n", "")
                .replace("\t", "")
                .replace("\r", "")
                .replace("  ", " ");

        String[] longWords = file.split(STR_SPLIT_LONG);
        StringBuilder temp = new StringBuilder();
        for (int i = 0; i < longWords.length; i++) {
            String longWordCur = longWords[i].trim();
            if (longWordCur.length() < min) {
                int totalLength = getTempLength(temp) + getTempLength(longWordCur);
                if (totalLength > max) {
                    if (getTempLength(temp) >= min) {
                        list.add(temp.toString() + "\n");
                        temp.delete(0, temp.length());
                        temp.append(longWordCur).append(STR_SPLIT_LONG);
                    } else {
                        temp.append(longWordCur).append(STR_SPLIT_LONG);
                        list.add(temp.toString() + "\n");
                        temp.delete(0, temp.length());
                    }
                } else if (totalLength >= min) {
                    temp.append(longWordCur).append(STR_SPLIT_LONG);
                    list.add(temp.toString() + "\n");
                    temp.delete(0, temp.length());
                } else {
                    temp.append(longWordCur).append(STR_SPLIT_LONG);
                }
            } else {
                boolean b = longWordCur.length() >= min && longWordCur.length() <= max;
                if (b) {
                    int totalLength = getTempLength(temp) + getTempLength(longWordCur);
                    if (totalLength > max) {
                        if (getTempLength(temp) >= min) {
                            list.add(temp.toString() + "\n");
                            temp.delete(0, temp.length());
                            temp.append(longWordCur).append(STR_SPLIT_LONG);
                        } else {
                            temp.append(longWordCur).append(STR_SPLIT_LONG);
                            list.add(temp.toString() + "\n");
                            temp.delete(0, temp.length());
                        }
                    } else {
                        temp.append(longWordCur).append(STR_SPLIT_LONG);
                        list.add(temp.toString() + "\n");
                        temp.delete(0, temp.length());
                    }
                } else {
                    String[] midWords = longWordCur.split(STR_SPLIT_MID);
                    for (int j = 0; j < midWords.length; j++) {
                        String midWordCur = midWords[j].trim();
                        if (midWordCur.length() < min) {
                            int totalLength = getTempLength(temp) + getTempLength(midWordCur);
                            if (totalLength > max) {
                                if (getTempLength(temp) >= min) {
                                    list.add(temp.toString() + "\n");
                                    temp.delete(0, temp.length());
                                    temp.append(midWordCur).append(STR_SPLIT_MID);
                                } else {
                                    temp.append(midWordCur).append(STR_SPLIT_MID);
                                    list.add(temp.toString() + "\n");
                                    temp.delete(0, temp.length());
                                }
                            } else if (totalLength >= min) {
                                temp.append(midWordCur).append(STR_SPLIT_MID);
                                list.add(temp.toString() + "\n");
                                temp.delete(0, temp.length());
                            } else {
                                temp.append(midWordCur).append(STR_SPLIT_MID);
                            }
                        } else {
                            boolean mb = midWordCur.length() >= min && midWordCur.length() <= max;
                            if (mb) {
                                int totalLength = getTempLength(temp) + getTempLength(midWordCur);
                                if (totalLength > max) {
                                    if (getTempLength(temp) >= min) {
                                        list.add(temp.toString() + "\n");
                                        temp.delete(0, temp.length());
                                        temp.append(midWordCur).append(STR_SPLIT_MID);
                                    } else {
                                        temp.append(midWordCur).append(STR_SPLIT_MID);
                                        list.add(temp.toString() + "\n");
                                        temp.delete(0, temp.length());
                                    }
                                } else {
                                    temp.append(midWordCur).append(STR_SPLIT_MID);
                                    list.add(temp.toString() + "\n");
                                    temp.delete(0, temp.length());
                                }
                            } else {
                                //TODO 分词算法处
                                if (getTempLength(temp) >= min) {
                                    list.add(temp.toString() + "\n");
                                    temp.delete(0, temp.length());
                                } else if (list.size() > 0) {
                                    String last = list.get(list.size() - 1);
                                    list.remove(list.size() - 1);
                                    list.add(last.replace("\n", "") + temp.toString() + "\n");
                                    temp.delete(0, temp.length());
                                }
//                                List<String> result = split(midWordCur);
//                                if (result.size() > 0) {
//                                    for (String str : result) {
//                                        temp.append(str);
//                                        if (temp.length() > min) {
//                                            temp.append(STR_SPLIT_SHORT);
//                                            list.add(temp.toString() + "\n");
//                                            temp.delete(0, temp.length());
//                                        }
//                                    }
//                                    if (temp.length() > 0 && list.size() > 0) {
//                                        String last = list.get(list.size() - 1);
//                                        list.remove(list.size() - 1);
//                                        temp.append(STR_SPLIT_SHORT);
//                                        list.add(last.replace("\n", "") + temp.toString() + "\n");
//                                        temp.delete(0, temp.length());
//                                    }
//                                    //去除末尾的短分割，添加中/长分割
//                                    if (list.size() > 0) {
//                                        String last = list.get(list.size() - 1);
//                                        last = last.substring(0, last.length() - 1);
//                                        list.remove(list.size() - 1);
//                                        if (j == midWords.length - 1) {
//                                            temp.append(STR_SPLIT_LONG);
//                                        } else {
//                                            temp.append(STR_SPLIT_MID);
//                                        }
//                                        list.add(last.replace("\n", "") + temp.toString() + "\n");
//                                        temp.delete(0, temp.length());
//                                    }
//                                } else {
                                temp.append(midWordCur).append(STR_SPLIT_MID);
                                list.add(temp.toString() + "\n");
                                temp.delete(0, temp.length());
//                                }
                            }
                        }
                    }
                }
            }
        }
        if (temp.length() > 0) {
            if (temp.length() < min && list.size() > 0) {
                String last = list.get(list.size() - 1);
                list.remove(list.size() - 1);
                list.add(last.replace("\n", "") + temp.toString() + "\n");
            } else {
                list.add(temp.toString() + "\n");
            }
            temp.delete(0, temp.length());
        }
        return list;
    }

    private static List<String> split(String str) {
        List<String> resArray = new ArrayList<>();

        StringReader sr = new StringReader(str);
        IKSegmenter ik = new IKSegmenter(sr, true);
        //开始分词
        Lexeme lex;
        try {
            while ((lex = ik.next()) != null) {
                resArray.add(lex.getLexemeText());
            }
        } catch (IOException e) {
            e.printStackTrace();
            resArray.clear();
        }
        return resArray;
    }

    private static int getTempLength(CharSequence temp) {
        return temp.toString().trim().replace(STR_SPLIT_SHORT, "").length();
    }

    public static String getShowWordTxt(String word) {
        if (TextUtils.isEmpty(word)) {
            return "";
        }
        return word.replace(STR_SPLIT_SHORT, " ").replace("  ", " ").trim();
    }

    public static String getRealWordTxt(String total, String word) {
        if (TextUtils.isEmpty(word)) {
            return "";
        }
        String[] words = word.trim().split(" ");
        if (words.length > 0) {
            if (total.contains(words[words.length - 1] + STR_SPLIT_LONG)) {
                return word.trim() + STR_SPLIT_LONG;
            }
            if (total.contains(words[words.length - 1] + STR_SPLIT_MID)) {
                return word.trim() + STR_SPLIT_MID;
            }
        }
        return word.trim() + STR_SPLIT_SHORT;
    }

}
