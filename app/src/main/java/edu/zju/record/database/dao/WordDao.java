package edu.zju.record.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.WordBean;
import edu.zju.record.util.Common;

@Dao
public interface WordDao {
    @Insert
    void insertBean(WordBean bean);

    @Insert
    void insertBean(List<WordBean> beanList);

    @Update
    void updateBean(WordBean bean);

    @Delete
    void deleteBean(WordBean bean);

    @Delete
    void deleteBean(List<WordBean> beanList);

    @Query("SELECT * FROM wordbean WHERE wordId = :wordId")
    WordBean getBean(String wordId);

    @Query("SELECT * FROM wordbean order by wordId asc")
    List<WordBean> getAllBean();

    @Query("SELECT * FROM wordbean WHERE status > " + Common.STATUS_DELETE + " AND fileId = :fileId order by wordId asc")
    List<WordBean> getAll(String fileId);

    @Query("SELECT * FROM wordbean WHERE status = :status AND fileId = :fileId order by wordId asc")
    List<WordBean> getAll(String fileId, int status);

    @Query("SELECT * FROM wordbean WHERE (status = :status OR status = :status2) AND fileId = :fileId order by wordId asc")
    List<WordBean> getAll(String fileId, int status, int status2);

}
