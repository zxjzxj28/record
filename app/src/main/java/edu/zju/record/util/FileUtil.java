package edu.zju.record.util;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.OpenableColumns;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;

import edu.zju.record.App;
import edu.zju.record.BuildConfig;

public class FileUtil {
    public final static SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("yyyyMMddHHmmss");
    public final static SimpleDateFormat SIMPLE_DATE_FORMAT_DAY = new SimpleDateFormat("yyyyMMdd");
    public final static SimpleDateFormat SIMPLE_DATE_FORMAT_MINUTE = new SimpleDateFormat("yyyyMMddHHmm");
    public final static String WORK_DIR_NAME = "iflytekAikit";

    public static String getWorkDirPath() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/recordApp/" + WORK_DIR_NAME;
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getWholePath() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/recordApp/" + SIMPLE_DATE_FORMAT_DAY.format(new Date()) + File.separator;
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getDirPath() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/recordApp/";
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getRootDirPath() {
        String path = Environment.getExternalStorageDirectory().getAbsolutePath() + "/";
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getBackupRootPath() {
        return Environment.getExternalStorageDirectory().getAbsolutePath() + "/recordApp/backup/";
    }

    public static String getBackupPath() {
        return getBackupRootPath() + SIMPLE_DATE_FORMAT.format(new Date()) + File.separator;
    }

    public static String getBackupPath(String time) {
        return getBackupRootPath() + time + File.separator;
    }

    public static String getRecordPath(Context context) {
        String path = context.getCacheDir() + "/records/";
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getTempPath(Context context) {
        String path = context.getCacheDir() + "/temp/";
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getDatabasePath(Context context) {
        return context.getCacheDir() + "/database/";
    }

    public static boolean backupRecord(Context context, String time) {
        boolean result = true;
        String path = getRecordPath(context);
        File rootFile = new File(path);
        if (rootFile.exists()) {
            File[] files = rootFile.listFiles();
            if (files != null && files.length > 0) {
                String backupPath = getRecordBackupPath(time);
                for (File file : files) {
                    boolean rlt = copyFile(file, new File(file.getAbsolutePath().replace(path, backupPath)));
                    if (!rlt) {
                        result = false;
                    }
                }
            }
        }
        return result;
    }

    public static String getDatabaseBackupPath(String time) {
        String path = getBackupPath(time) + "database/";
        createOrExistsDir(new File(path));
        return path;
    }

    public static String getRecordBackupPath(String time) {
        String path = getBackupPath(time) + "records/";
        createOrExistsDir(new File(path));
        return path;
    }

    public static boolean copyFile(File fromFile, File toFile) {
        if (toFile == null || fromFile == null) {
            return false;
        }
        if (fromFile.isDirectory()) {
            if (!createOrExistsDir(toFile)) {
                return false;
            }
        } else {
            if (!createOrExistsFile(toFile)) {
                return false;
            }
        }

        if (fromFile.isDirectory()) {
            if (!toFile.exists()) {
                toFile.mkdirs();
            }
            File[] files = fromFile.listFiles();
            boolean result = true;
            if (files != null) {
                for (File file : files) {
                    boolean temp = copyFile(file, new File(toFile.getAbsolutePath(), file.getName()));
                    if (!temp) {
                        result = false;
                    }
                }
            }
            return result;
        }
        OutputStream os = null;
        InputStream is = null;
        try {
            os = new BufferedOutputStream(new FileOutputStream(toFile, false));
            is = new FileInputStream(fromFile);
            byte data[] = new byte[1024];
            int len;
            while ((len = is.read(data, 0, 1024)) != -1) {
                os.write(data, 0, len);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } finally {
            closeIO(is, os);
        }
    }

    /**
     * 关闭IO
     *
     * @param closeables closeable
     */
    public static void closeIO(Closeable... closeables) {
        if (closeables == null) {
            return;
        }
        for (Closeable closeable : closeables) {
            if (closeable != null) {
                try {
                    closeable.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * 判断文件是否存在，不存在则判断是否创建成功
     *
     * @param file 文件
     * @return {@code true}: 存在或创建成功<br>{@code false}: 不存在或创建失败
     */
    public static boolean createOrExistsFile(File file) {
        if (file == null) {
            return false;
        }
        // 如果存在，是文件则返回true，是目录则返回false
        if (file.exists()) {
            return file.isFile();
        }
        if (file.isDirectory()) {
            return file.mkdirs();
        }
        if (!createOrExistsDir(file.getParentFile())) {
            return false;
        }
        try {
            return file.createNewFile();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 判断目录是否存在，不存在则判断是否创建成功
     *
     * @param file 文件
     * @return {@code true}: 存在或创建成功<br>{@code false}: 不存在或创建失败
     */
    public static boolean createOrExistsDir(File file) {
        // 如果存在，是目录则返回true，是文件则返回false，不存在则返回是否创建成功
        return file != null && (file.exists() ? file.isDirectory() : file.mkdirs());
    }

    public static String getFileName(Context context, Uri uri) {
        String fileName = "";
        try {
            if (uri != null) {
                Cursor cursor = context.getContentResolver().query(uri, null, null, null, null);
                if (cursor != null && cursor.moveToFirst()) {
                    int displayNameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    fileName = cursor.getString(displayNameIndex);
                }
                cursor.close();
            }
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return fileName;
    }

    public static String readDocxFile(Context context, Uri uri) {
        String file_content = null;
        try {
            InputStream inputStream = context.getContentResolver().openInputStream(uri);
            XWPFDocument doc = new XWPFDocument(inputStream);
            XWPFWordExtractor extractor = new XWPFWordExtractor(doc);
            file_content = extractor.getText();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return file_content;
    }

    public static String readDocFile(Context context, Uri uri) {
        String file_content = null;
        try {
            ContentResolver contentResolver = context.getContentResolver();
            InputStream inputStream = contentResolver.openInputStream(uri);
            FileInputStream fileInputStream = convertInputStreamToFileInputStream(context, inputStream);
            //PoiFs ：管理整个文件系统生命周期
            POIFSFileSystem pfs = new POIFSFileSystem(fileInputStream);
            //获取文档所有的数据结构 : 文档对象
            HWPFDocument hwpfDocument = new HWPFDocument(pfs);
            file_content = hwpfDocument.getText().toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return file_content;
    }

    public static String readPdfFile(Context context, Uri uri) {
        String file_content = null;
        try {
            // 打开PDF文件的InputStream

            System.out.println("pdf");
            InputStream inputStream = context.getContentResolver().openInputStream(uri);

            // 创建PDDocument对象
            PDDocument document = PDDocument.load(inputStream);

            // 创建PDFTextStripper对象
            PDFTextStripper pdfTextStripper = new PDFTextStripper();

            // 提取文本内容
            file_content = pdfTextStripper.getText(document);

            // 关闭PDDocument对象和InputStream
            document.close();
            inputStream.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
        return file_content;
    }

    public static FileInputStream convertInputStreamToFileInputStream(Context context, InputStream inputStream) {
        if (inputStream instanceof FileInputStream) {
            return (FileInputStream) inputStream;
        }
        try {
            // 创建临时文件
            String tempFilePath = context.getCacheDir().getAbsolutePath() + "/temp_file"; // 替换为您的临时文件路径
            File tempFile = new File(tempFilePath);
            FileOutputStream fileOutputStream = new FileOutputStream(tempFile);

            // 将输入流复制到临时文件
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                fileOutputStream.write(buffer, 0, bytesRead);
            }

            // 关闭流
            inputStream.close();
            fileOutputStream.close();

            // 返回临时文件的输入流
            return new FileInputStream(tempFile);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static String readTxtFile(Context context, Uri uri) throws Exception {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        BufferedReader br = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        StringBuilder sb = new StringBuilder();
        while ((line = br.readLine()) != null) {
            sb.append(line).append("\n");
        }
        String result = sb.toString();
        return result.length() > 2 ? result : result.substring(0, result.length() - 1);
    }

    public static String readJsonFromFile(String filePath) {
        String content = ""; //文件内容字符串
        //打开文件
        File file = new File(filePath);
        if (!file.exists()) {
            return "";
        }
        //如果path是传递过来的参数，可以做一个非目录的判断
        if (!file.isDirectory()) {
            try {
                InputStream instream = new FileInputStream(file);
                if (instream != null) {
                    InputStreamReader inputreader = new InputStreamReader(instream);
                    BufferedReader buffreader = new BufferedReader(inputreader);
                    String line;
                    //分行读取
                    while ((line = buffreader.readLine()) != null) {
                        content += line;
                    }
                    instream.close();
                }
            } catch (java.io.FileNotFoundException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return content;
    }


    public static void writeJsonToFile(String filePath, String json, boolean isAppend) {
        try {
            BufferedWriter bw = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(filePath, isAppend), "UTF-8"));
            if (isAppend) {
                bw.write("\n");
            }
            bw.write(json);
            bw.flush();
            bw.close();
        } catch (IOException e) {
        }
    }

    public static void deleteFile(File file) {
        if (file != null && file.exists()) {
            if (file.isDirectory()) {
                File[] files = file.listFiles();
                if (files != null) {
                    for (File file1 : files) {
                        deleteFile(file1);
                    }
                }
            }
            file.delete();
        }
    }

    public static void copyAssetsToSD(final Context context, final String srcPath, final String sdPath) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                copyAssetsToDst(context, srcPath, sdPath);
            }
        }).start();
    }

    private static void copyAssetsToDst(Context context, String srcPath, String dstPath) {
        try {
            String fileNames[] = context.getAssets().list(srcPath);
            File file = new File(getDirPath(), dstPath);
            if (fileNames != null && fileNames.length > 0) {
                if (!file.exists()) {
                    file.mkdirs();
                }
                for (String fileName : fileNames) {
                    if (!srcPath.equals("")) { // assets 文件夹下的目录
                        copyAssetsToDst(context, srcPath + File.separator + fileName, dstPath + File.separator + fileName);
                    } else { // assets 文件夹
                        copyAssetsToDst(context, fileName, dstPath + File.separator + fileName);
                    }
                }
            } else {
                try (InputStream is = context.getAssets().open(srcPath); FileOutputStream fos = new FileOutputStream(file)) {
                    byte[] buffer = new byte[1024];
                    int byteCount;
                    while ((byteCount = is.read(buffer)) != -1) {
                        fos.write(buffer, 0, byteCount);
                    }
                    fos.flush();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void openFilePath(Activity context, String absolutePath) {
//        File file = new File(fileName.substring(0, fileName.length() - 1));
        String path;
        if (isExternalStoragePath(absolutePath)) {
            path = buildPath(absolutePath);
        } else {
            path = absolutePath.replace("/", "%2f");
        }
        Uri uri = Uri.parse("content://com.android.externalstorage.documents/document/primary:" + path);
//        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("*/*");
        intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, uri);
        //返回以后获得uri把它转换成内存卡地址就能读取想要的文件了
        context.startActivityForResult(intent, 1223);
    }


    private static String buildPath(String absolutePath) {
        return absolutePath
                .substring(Environment.getExternalStorageDirectory().getAbsolutePath().length())
                .replace("/", "%2f");

    }

    private static boolean isExternalStoragePath(String path) {
        return path.startsWith(Environment.getExternalStorageDirectory().getAbsolutePath());

    }
//    public static void openFilePath(Context context, String fileName) {
//        File file = new File(fileName.substring(0, fileName.length() - 1));
//        if (file.exists()) {
//            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
//            Uri uri;
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//                uri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".fileprovider", file);
//            } else {
//                uri = Uri.fromFile(file);
//            }
//            intent.setDataAndType(uri, "*/*");
//            context.startActivity(intent);
//        }
//    }

    public static String getWholeFilePath(String title) {
        File rootFile = new File(getDirPath());
        if (rootFile.exists() && rootFile.isDirectory()) {
            File[] dateFiles = rootFile.listFiles();
            if (dateFiles != null) {
                Arrays.sort(dateFiles, (file, file2) -> file2.getName().compareTo(file.getName()));
                for (File dateFile : dateFiles) {
                    if (dateFile.isDirectory()) {
                        File[] files = dateFile.listFiles();
                        if (files != null) {
                            Arrays.sort(files, (file, file2) -> file2.getName().compareTo(file.getName()));
                            for (File file : files) {
                                if (!file.isDirectory() && file.getName().contains("_" + title + Common.VALUE_RECORD_TYPE)) {
                                    return file.getAbsolutePath();
                                }
                            }
                        }
                    }
                }
            }
        }
        return null;
    }

    public static void shareFile(Activity context, String fileName) {
        File file = new File(fileName);
        if (null != file && file.exists()) {
            Intent share = new Intent(Intent.ACTION_SEND);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Uri contentUri = FileProvider.getUriForFile(context, BuildConfig.APPLICATION_ID + ".fileprovider", file);
                share.putExtra(Intent.EXTRA_STREAM, contentUri);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } else {
                share.putExtra(Intent.EXTRA_STREAM, Uri.fromFile(file));
            }
            share.setType("audio/*");//此处可发送多种文件
            share.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivityForResult(Intent.createChooser(share, "分享文件"), Common.CODE_SHARE);
        } else {
            Toast.makeText(context, "分享文件不存在", Toast.LENGTH_SHORT).show();
        }
    }
}
