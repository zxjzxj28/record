package edu.zju.record.database;

import android.content.Context;
import android.text.TextUtils;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.alibaba.fastjson.JSONArray;

import java.io.File;
import java.util.Date;
import java.util.List;

import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.FileViewBean;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.database.dao.*;
import edu.zju.record.util.Common;
import edu.zju.record.util.FileUtil;

@Database(entities = {FileBean.class, WordBean.class, RecordBean.class}, views = {FileViewBean.class},
        version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static final String DATABASE_NAME = "record_db";
    //    private static final String DATABASE_NAME = "2023112614";
    private static final String SQLITE_WALFILE_SUFFIX = "-wal";
    private static final String SQLITE_SHMFILE_SUFFIX = "-shm";

    private static AppDatabase database;

    public static synchronized AppDatabase getInstance(Context context) {
        if (database == null) {
            database = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, DATABASE_NAME).build();
        }
        return database;
    }

    public abstract FileDao fileDao();

    public abstract WordDao wordDao();

    public abstract RecordDao recordDao();

    public abstract FileViewDao fileViewDao();

    public boolean backupDatabaseToJson(String time) {
        if (database == null) {
            return false;
        }
        try {
            boolean result = true;
            try {
                List<FileBean> fileBeanList = database.fileDao().getAllBean();
                if (fileBeanList != null && fileBeanList.size() > 0) {
                    FileUtil.writeJsonToFile(FileUtil.getDatabaseBackupPath(time) + Common.FILE_NAME_FILE, JSONArray.toJSONString(fileBeanList), false);
                }
                List<WordBean> wordBeanList = database.wordDao().getAllBean();
                if (wordBeanList != null && wordBeanList.size() > 0) {
                    FileUtil.writeJsonToFile(FileUtil.getDatabaseBackupPath(time) + Common.FILE_NAME_WORD, JSONArray.toJSONString(wordBeanList), false);
                }
                List<RecordBean> recordBeanList = database.recordDao().getAllBean();
                if (recordBeanList != null && recordBeanList.size() > 0) {
                    FileUtil.writeJsonToFile(FileUtil.getDatabaseBackupPath(time) + Common.FILE_NAME_RECORD, JSONArray.toJSONString(recordBeanList), false);
                }
            } catch (Exception e) {
                e.printStackTrace();
                result = false;
            }
            return result;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }


    public boolean importDataFromJson(Context context, String path) {
        try {
            String fileJson = FileUtil.readJsonFromFile(path + Common.FILE_NAME_FILE);
            String wordJson = FileUtil.readJsonFromFile(path + Common.FILE_NAME_WORD);
            String recordJson = FileUtil.readJsonFromFile(path + Common.FILE_NAME_RECORD);
            if (!TextUtils.isEmpty(fileJson)) {
                List<FileBean> fileBeanList = JSONArray.parseArray(fileJson, FileBean.class);
                if (fileBeanList != null && fileBeanList.size() > 0) {
                    for (FileBean bean : fileBeanList) {
                        if (database.fileDao().getBean(bean.fileId) == null) {
                            database.fileDao().insertBean(bean);
                        }
                    }
                }
            }
            if (!TextUtils.isEmpty(wordJson)) {
                List<WordBean> wordBeanList = JSONArray.parseArray(wordJson, WordBean.class);
                if (wordBeanList != null && wordBeanList.size() > 0) {
                    for (WordBean bean : wordBeanList) {
                        if (database.wordDao().getBean(bean.wordId) == null) {
                            database.wordDao().insertBean(bean);
                        }
                    }
                }
            }
            if (!TextUtils.isEmpty(recordJson)) {
                List<RecordBean> recordBeanList = JSONArray.parseArray(recordJson, RecordBean.class);
                if (recordBeanList != null && recordBeanList.size() > 0) {
                    for (RecordBean bean : recordBeanList) {
                        if (database.recordDao().getBean(bean.recordId) == null) {
                            database.recordDao().insertBean(bean);
                        }
                    }
                }
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}