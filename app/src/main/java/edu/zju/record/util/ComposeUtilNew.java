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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static com.arthenica.mobileffmpeg.Config.RETURN_CODE_CANCEL;
import static com.arthenica.mobileffmpeg.Config.RETURN_CODE_SUCCESS;

public class ComposeUtilNew {
    private static ComposeUtilNew compile;

    public static ComposeUtilNew getInstance() {
        if (compile == null) {
            synchronized (ComposeUtilNew.class) {
                if (compile == null) {
                    compile = new ComposeUtilNew();
                }
            }
        }
        return compile;
    }

    private double meanVolume;

    public boolean audioSynthesis(List<String> inputPathList, String outputPath, List<String> tagList, Context context) {
        boolean result = false;
        try {
            createJoinTxt(inputPathList, context);
            for (int i = 0; i < inputPathList.size(); i++) {
                meanVolume = 0;
//                preProcessBeforeDelete(inputPathList.get(i),context);
                deleteSilence(inputPathList.get(i), context);
                insertSilence(inputPathList.get(i), tagList.get(i), context);
                preProcessBeforeNorm(inputPathList.get(i), context);
                loudNorm(inputPathList.get(i), context);
            }
            result = concatAudio(outputPath, context);
            clearWorkSpace(context);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    private boolean createJoinTxt(List<String> inputPath, Context context) {
        boolean result = true;
        try {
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
        } catch (IOException e) {
            Log.e(Config.TAG, "创建workspace/join.txt失败");
            return false;
        }

    }

    private boolean clearWorkSpace(Context context) {
        boolean result = false;
        String dir = context.getExternalCacheDir() + File.separator;
        String folderName = "workspace"; // 文件夹名称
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

    private boolean deleteSilence(String inputFilePath, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象
        String fileName = getFileName(inputFilePath);
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String inputfile = inputFilePath;
        String outputfile = workPath + File.separator + fileName + "_nosilence.mp3";
        String text = "-i " + inputfile + " -af silenceremove=start_periods=1:start_duration=0.25:start_threshold=-65dB:detection=peak,areverse,silenceremove=start_periods=1:start_duration=0.25:start_threshold=-65dB:detection=peak,areverse " + outputfile + " -y";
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

    private boolean insertSilence(String inputFilePath, String tag, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象
        String fileName = getFileName(inputFilePath);
        //删除该文件
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String inputfile = workPath + File.separator + fileName + "_nosilence.mp3";
        File file = new File(inputfile);
        if (!file.exists()) {
            inputfile = inputFilePath;
        }

        double apad = 0.2;
        if (tag.equals("￥￥")) {

            apad = apad * 2;
        } else if (tag.equals("￥￥￥")) {

            apad = apad * 4;
        }
        String outputfile = workPath + File.separator + fileName + "_silence.mp3";
        String text = "-i " + inputfile + " -af apad=pad_len=" + apad + "*44100 " + outputfile + " -y";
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

    private boolean loudNorm(String inputFilePath, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象
        String fileName = getFileName(inputFilePath);
        //删除该文件
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String inputFile = workPath + File.separator + fileName + "_preProcessNorm.mp3";
        String outputFile = workPath + File.separator + fileName + "_norm.mp3";
        String text = "-i " + inputFile + " -af loudnorm=i=-18 " + outputFile + " -y";
        int rc = FFmpeg.execute(text);
        getMeanVolume();
        volumeDetect(outputFile, context);
        String errorProcessFile = workPath + File.separator + fileName + "_normError.mp3";
        loudNormErrorProcess(outputFile, errorProcessFile);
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

    private void loudNormErrorProcess(String inputFile, String outputFile) {
        System.out.println(meanVolume);
        if (meanVolume != 0 && meanVolume < -23) {
            double volumeIncrease = (meanVolume + 18) * -1;
            String text = "-i " + inputFile + " -af volume=" + volumeIncrease + "dB " + outputFile + " -y";
            int rc = FFmpeg.execute(text);
            if (rc == RETURN_CODE_SUCCESS) {
                Log.i(Config.TAG, "响度标准化错误处理成功");
            } else if (rc == RETURN_CODE_CANCEL) {
                Log.i(Config.TAG, "响度标准化错误处理取消");
            } else {
                Log.i(Config.TAG, String.format("响度标准化错误处理失败 rc=%d 输出如下", rc));
                Config.printLastCommandOutput(Log.INFO);
            }
            File sourceFile = new File(inputFile);
            File destFile = new File(outputFile);

            // 如果目标文件已经存在，先删除它
            if (sourceFile.exists()) {
                boolean deleted = sourceFile.delete();
                if (!deleted) {
                    // 处理删除失败的情况
                    Log.e("FileOperation", "Failed to delete existing file: " + sourceFile.getPath());
                    return;
                }
            }
            // 重命名文件
            boolean renamed = destFile.renameTo(sourceFile);
            if (!renamed) {
                // 处理重命名失败的情况
                Log.e("FileOperation", "Failed to rename file: " + destFile.getPath());
            } else {
                Log.i("FileOperation", "File renamed successfully: " + sourceFile.getPath());
            }
        }
    }

    private boolean concatAudio(String outputPath, Context context) {
        //是否拼接成功
        boolean result = false;
        String workPath = context.getExternalCacheDir() + File.separator + "workspace/join.txt";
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

    private boolean volumeDetect(String inputFile, Context context) {
        //是否删除成功
        boolean result = false;
        // 使用File类创建文件对象

        String text = "-i " + inputFile + " -af \"volumedetect\" -f null /dev/null ";
        int rc = FFmpeg.execute(text);
        if (rc == RETURN_CODE_SUCCESS) {
            Log.i(Config.TAG, inputFile + "音量检测成功");
            result = true;
        } else if (rc == RETURN_CODE_CANCEL) {
            Log.i(Config.TAG, inputFile + "音量检测取消");
        } else {
            Log.i(Config.TAG, String.format(inputFile + "音量检测失败 rc=%d 输出如下", rc));
            Config.printLastCommandOutput(Log.INFO);
        }
        return result;
    }

    //    private boolean loud(String inputFile,Context context){
//        //是否删除成功
//        boolean result=false;
//        // 使用File类创建文件对象
//        String text="-i "+inputFile+" -af loudnorm=i=-18:TP=-1.5:LRA=11:print_format=json -f null - ";
//        int rc = FFmpeg.execute(text);
//        if (rc == RETURN_CODE_SUCCESS) {
//            Log.i(Config.TAG, inputFile+"音量成功");
//            result=true;
//        } else if (rc == RETURN_CODE_CANCEL) {
//            Log.i(Config.TAG, inputFile+"音量取消");
//        } else {
//            Log.i(Config.TAG, String.format(inputFile+"音量失败 rc=%d 输出如下", rc));
//            Config.printLastCommandOutput(Log.INFO);
//        }
//        return result;
//    }
    private boolean preProcessBeforeNorm(String inputFilePath, Context context) {
        boolean result = false;
        String fileName = getFileName(inputFilePath);
        String workPath = context.getExternalCacheDir() + File.separator + "workspace";
        String inputfile = workPath + File.separator + fileName + "_silence.mp3";
        String outputfile = workPath + File.separator + fileName + "_preProcessNorm.mp3";
//        acompressor=threshold=-10dB:ratio=3:attack=5:release=50
        String text = "-i " + inputfile + " -af volume=2.0 -ar 44100 -ab 192k " + outputfile + " -y";
        int rc = FFmpeg.execute(text);
        ;
        if (rc == RETURN_CODE_SUCCESS) {
            Log.i(Config.TAG, inputFilePath + "标准化预处理成功");
            result = true;
        } else if (rc == RETURN_CODE_CANCEL) {
            Log.i(Config.TAG, inputFilePath + "标准化预处理取消");
        } else {
            Log.i(Config.TAG, String.format(inputFilePath + "标准化预处理失败 rc=%d 输出如下", rc));
            Config.printLastCommandOutput(Log.INFO);
        }
        return result;
    }

    //    private boolean preProcessBeforeDelete(String inputFilePath,Context context){
//        //是否删除成功
//        boolean result=false;
//        // 使用File类创建文件对象
//        String fileName=getFileName(inputFilePath);
//        //删除该文件
//        String workPath=context.getExternalCacheDir() + File.separator+"workspace";
////        String inputfile=workPath+File.separator+fileName+"_silence.mp3";
//
//        String outputfile=workPath+File.separator+fileName+"_preProcessDelete.mp3";
//        String text="-i "+inputFilePath+" -af dynaudnorm=f=100 "+outputfile+" -y";
//        int rc = FFmpeg.execute(text);;
//        if (rc == RETURN_CODE_SUCCESS) {
//            Log.i(Config.TAG, inputFilePath+"预处理成功");
//            result=true;
//        } else if (rc == RETURN_CODE_CANCEL) {
//            Log.i(Config.TAG, inputFilePath+"预处理取消");
//        } else {
//            Log.i(Config.TAG, String.format(inputFilePath+"预处理失败 rc=%d 输出如下", rc));
//            Config.printLastCommandOutput(Log.INFO);
//        }
//        return result;
//    }
//    private boolean loudNorm1(String inputFilePath,Context context){
//        //是否删除成功
//        boolean result=false;
//        // 使用File类创建文件对象
//        String fileName=getFileName(inputFilePath);
//        //删除该文件
//        String workPath=context.getExternalCacheDir() + File.separator+"workspace";
////        String inputfile=workPath+File.separator+fileName+"_silence.mp3";
//        String inputfile=workPath+File.separator+fileName+".wav";
//        String outputfile=workPath+File.separator+fileName+"_norm.mp3";
////        volumeDetect(inputfile,context);
//        String text="-i "+inputfile+" -af loudnorm=i=-18 "+outputfile+" -y";
//        FFmpegSession session = FFmpegKit.execute(text);
//        if (ReturnCode.isSuccess(session.getReturnCode())) {
//
//            // SUCCESS
//
//        } else if (ReturnCode.isCancel(session.getReturnCode())) {
//
//            // CANCEL
//
//        } else {
//
//            // FAILURE
//            Log.d("1", String.format("Command failed with state %s and rc %s.%s", session.getState(), session.getReturnCode(), session.getFailStackTrace()));
//
//        }
//        return result;
//    }
    private void getMeanVolume() {

        Config.enableLogCallback(message -> {
            String text = message.getText();
            // 检查日志信息是否包含音量数据
            if (text.contains("mean_volume") || text.contains("max_volume")) {
                // 解析音量数据
                Pattern pattern = Pattern.compile("mean_volume:\\s+([-\\d.]+)\\s*dB");
                Matcher matcher = pattern.matcher(text);

                if (matcher.find()) { // 如果找到匹配
                    String volumeData = matcher.group(1); // 获取第一组匹配，即数字部分
                    meanVolume = Double.parseDouble(volumeData);
                }
            }
        });
    }

    private String getFileName(String filePath) {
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
