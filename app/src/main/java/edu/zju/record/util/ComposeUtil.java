package edu.zju.record.util;

import android.content.Context;
import android.util.Log;

import com.arthenica.mobileffmpeg.Config;
import com.arthenica.mobileffmpeg.FFmpeg;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

import static com.arthenica.mobileffmpeg.Config.RETURN_CODE_CANCEL;
import static com.arthenica.mobileffmpeg.Config.RETURN_CODE_SUCCESS;

public class ComposeUtil {

    public static boolean audioSynthesis(Context context, List<String> inputPath, String outPath) {
        boolean result = false;
        try {
            clearWorkSpace(context);
            createJoinTxt(inputPath, context);
            for (String inputFile : inputPath) {
                deleteSilence(inputFile, context);
                insertSilence(inputFile, context);
                loudNorm(inputFile, context);
            }
            result = concatAudio(outPath, context);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private static boolean createJoinTxt(List<String> inputPath, Context context) throws IOException {
        boolean result = false;
        String dir = context.getExternalCacheDir() + File.separator;
        String folderName = "workspace"; // 文件夹名称

        File folder = new File(dir, folderName);
        if (!folder.exists()) {
            folder.mkdirs(); // 创建文件夹
        }
        File file = new File(dir + folderName, "join.txt");
        if (file.exists()) {
            file.delete();
        }
        result = file.createNewFile();
        BufferedWriter bw = new BufferedWriter(new FileWriter(file, true));
        for (int i = 0; i < inputPath.size(); i++) {
            String inputFilePath = inputPath.get(i);
            String fileName = getFileName(inputFilePath);
            String final_path = dir + "workspace/" + fileName + "_norm.mp3";
            String str = "file " + final_path;
            bw.write(str);
            if (i != inputPath.size() - 1) {
                bw.newLine();
            }
        }
        bw.close();
        return result;
    }

    private static boolean clearWorkSpace(Context context) {
        boolean result = false;
        String dir = context.getExternalCacheDir() + File.separator;
        String folderName = "workspace"; // 文件夹名称
        String workpath = dir + folderName;
        File directory = new File(dir, folderName);
        if (directory.exists() && directory.isDirectory()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    file.delete();  // 删除文件
                }
            }
            files = directory.listFiles();
            result = files.length == 0;
        }
        return result;
    }

    private static boolean deleteSilence(String inputFilePath, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象
        String fileName = getFileName(inputFilePath);
        //删除该文件
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String outputfile = workPath + File.separator + fileName + "_nosilence.mp3";
        String text = "-i " + inputFilePath + " -af silenceremove=start_periods=1:start_duration=0.65:start_threshold=-60dB:detection=peak,areverse,silenceremove=start_periods=1:start_duration=0.65:start_threshold=-60dB:detection=peak,areverse " + outputfile + " -y";
        int rc = FFmpeg.execute(text);
        if (rc == RETURN_CODE_SUCCESS) {
            Log.i(Config.TAG, inputFilePath + "删除静音成功");
            result = true;
        } else if (rc == RETURN_CODE_CANCEL) {
            Log.i(Config.TAG, inputFilePath + "删除静音取消");
        } else {
            Log.i(Config.TAG, String.format(inputFilePath + "删除静音失败 rc=%d 输出如下", rc));
            Config.printLastCommandOutput(Log.INFO);
        }
        return result;
    }

    private static boolean insertSilence(String inputFilePath, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象
        String fileName = getFileName(inputFilePath);
        //删除该文件
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String inputfile = workPath + File.separator + fileName + "_nosilence.mp3";
        String outputfile = workPath + File.separator + fileName + "_silence.mp3";
        String text = "-i " + inputfile + " -af adelay=100,apad=pad_len=0.10*44100 " + outputfile + " -y";
        int rc = FFmpeg.execute(text);
        if (rc == RETURN_CODE_SUCCESS) {
            Log.i(Config.TAG, inputFilePath + "插入静音成功");
            result = true;
        } else if (rc == RETURN_CODE_CANCEL) {
            Log.i(Config.TAG, inputFilePath + "插入静音取消");
        } else {
            Log.i(Config.TAG, String.format(inputFilePath + "插入静音失败 rc=%d 输出如下", rc));
            Config.printLastCommandOutput(Log.INFO);
        }
        return result;
    }

    private static boolean loudNorm(String inputFilePath, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象
        String fileName = getFileName(inputFilePath);
        //删除该文件
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String inputfile = workPath + File.separator + fileName + "_silence.mp3";
        String outputfile = workPath + File.separator + fileName + "_norm.mp3";
        String text = "-i " + inputfile + " -af loudnorm=i=-18 " + outputfile + " -y";
        int rc = FFmpeg.execute(text);
        if (rc == RETURN_CODE_SUCCESS) {
            Log.i(Config.TAG, inputFilePath + "音量标准化成功");
            result = true;
        } else if (rc == RETURN_CODE_CANCEL) {
            Log.i(Config.TAG, inputFilePath + "音量标准化取消");
        } else {
            Log.i(Config.TAG, String.format(inputFilePath + "音量标准化失败 rc=%d 输出如下", rc));
            Config.printLastCommandOutput(Log.INFO);
        }
        return result;
    }

    private static boolean concatAudio(String outputPath, Context context) {
        //是否拼接成功
        boolean result = false;
        String workPath = context.getExternalCacheDir() + File.separator + "workspace/join.txt";
        FileUtil.createOrExistsFile(new File(outputPath));

        String text = "-f concat -safe 0 -i " + workPath + " -c copy " + outputPath + " -y";
        int rc = FFmpeg.execute(text);
        if (rc == RETURN_CODE_SUCCESS) {
            Log.i(Config.TAG, "拼接成功，输出到" + outputPath);
            result = true;
        } else if (rc == RETURN_CODE_CANCEL) {
            Log.i(Config.TAG, "拼接取消");
        } else {
            Log.i(Config.TAG, String.format("拼接失败 rc=%d 输出如下", rc));
            Config.printLastCommandOutput(Log.INFO);
        }
        return result;
    }

    private static String getFileName(String filePath) {
        String fileName = "";
        File file = new File(filePath);
        // 使用File类的getName()方法获取文件名
        String fileNameWithExtension = file.getName();
        // 去除文件扩展名
        int dotIndex = fileNameWithExtension.lastIndexOf(".");
        fileName = fileNameWithExtension.substring(0, dotIndex);
        return fileName;
    }
}
