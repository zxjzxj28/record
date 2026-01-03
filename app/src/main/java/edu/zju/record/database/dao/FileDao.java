package edu.zju.record.database.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import edu.zju.record.bean.FileBean;
import edu.zju.record.util.Common;

@Dao
public interface FileDao {
    @Insert
    void insertBean(FileBean bean);

    @Update
    void updateBean(FileBean bean);

    @Query("SELECT * FROM fileBean WHERE fileId = :fileId")
    FileBean getBean(String fileId);

    @Query("SELECT * FROM fileBean WHERE status > " + Common.STATUS_DELETE + "  order by fileId desc")
    List<FileBean> getAll();

    @Query("SELECT * FROM fileBean WHERE status = " + Common.STATUS_DEFAULT + " order by fileId desc")
    List<FileBean> getUn();

    @Query("SELECT * FROM fileBean WHERE status = " + Common.STATUS_COMPLETE + " order by fileId desc")
    List<FileBean> getDone();

    @Query("SELECT * FROM fileBean WHERE status > " + Common.STATUS_DELETE + " AND title LIKE :title order by fileId desc")
    List<FileBean> getAll(String title);

    @Query("SELECT * FROM fileBean order by fileId desc")
    List<FileBean> getAllBean();
}
