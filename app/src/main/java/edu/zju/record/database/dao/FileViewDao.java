package edu.zju.record.database.dao;

import androidx.room.Dao;
import androidx.room.Query;

import java.util.List;

import edu.zju.record.bean.FileViewBean;
import edu.zju.record.util.Common;

@Dao
public interface FileViewDao {

    @Query("SELECT * FROM fileviewbean WHERE fileId = :fileId")
    FileViewBean getBean(String fileId);

    @Query("SELECT * FROM fileviewbean WHERE status > " + Common.STATUS_DELETE + " order by fileId desc limit 10 offset (:page * 10)")
    List<FileViewBean> getAll(int page);

    @Query("SELECT * FROM fileviewbean WHERE status = :status order by fileId desc limit 10 offset (:page * 10)")
    List<FileViewBean> getAll(int page, int status);

    @Query("SELECT * FROM fileviewbean WHERE status > " + Common.STATUS_DELETE + " and title LIKE :title order by fileId desc limit 10 offset (:page * 10)")
    List<FileViewBean> getAll(int page, String title);

}
