package edu.zju.record.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

/**
 * 文件夹打压缩包
 *
 * @author ZYGisComputer
 */
public final class FileZipUtil {
    private static final int BUFF_SIZE = 1024 * 1024; // 1M Byte

    public static void zipFiles(String resFile, String zipFile, String name) throws IOException {
        File outFile = new File(zipFile, name);
        if (!outFile.exists()) {
            FileUtil.createOrExistsFile(outFile);
        }
        ZipOutputStream zipout = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(
                outFile), BUFF_SIZE));
        zipFile(new File(resFile), zipout, "");
        zipout.close();
    }

    /**
     * 压缩文件
     *
     * @param resFile  需要压缩的文件（夹）
     * @param zipout   压缩的目的文件
     * @param rootpath 压缩的文件路径
     * @throws FileNotFoundException 找不到文件时抛出
     * @throws IOException           当压缩过程出错时抛出
     */
    private static void zipFile(File resFile, ZipOutputStream zipout, String rootpath)
            throws FileNotFoundException, IOException {
        rootpath = rootpath + (rootpath.trim().length() == 0 ? "" : File.separator)
                + resFile.getName();
        rootpath = new String(rootpath.getBytes("8859_1"), "GB2312");
        if (resFile.isDirectory()) {
            File[] fileList = resFile.listFiles();
            for (File file : fileList) {
                zipFile(file, zipout, rootpath);
            }
        } else {
            byte buffer[] = new byte[BUFF_SIZE];
            BufferedInputStream in = new BufferedInputStream(new FileInputStream(resFile),
                    BUFF_SIZE);
            zipout.putNextEntry(new ZipEntry(rootpath));
            int realLength;
            while ((realLength = in.read(buffer)) != -1) {
                zipout.write(buffer, 0, realLength);
            }
            in.close();
            zipout.flush();
            zipout.closeEntry();
        }
    }

    public static boolean unZipFolder(String zipFileString, String outPathString) {
        boolean result = false;
        FileInputStream fis = null; //文件输入流
        ZipInputStream inZip = null; // android提供的zip包输入流
        try {
            fis = new FileInputStream(zipFileString); //先读取文件,
            inZip = new ZipInputStream(fis);//将文件流变成zip输入流
            ZipEntry zipEntry; //zip实体
            String szName = "";
            while ((zipEntry = inZip.getNextEntry()) != null) { //while(true)循环解析
                szName = zipEntry.getName();
                if (zipEntry.isDirectory()) {// 如果是文件夹
                    szName = szName.substring(0, szName.length() - 1);
                    File folder = new File(outPathString + File.separator + szName);
                    folder.mkdirs();
                } else {//如果是文件
                    File file = new File(outPathString + File.separator + szName);
                    FileUtil.createOrExistsFile(file);
                    FileOutputStream out = new FileOutputStream(file);
                    int length;
                    byte[] buffer = new byte[1024];
                    while ((length = inZip.read(buffer)) != -1) {
                        out.write(buffer, 0, length);
                        out.flush();
                    }
                    if (out != null) {
                        out.close();
                    }
                }
            }
            result = true;
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (fis != null) {
                try {
                    fis.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (inZip != null) {
                try {
                    inZip.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return result;

    }
}