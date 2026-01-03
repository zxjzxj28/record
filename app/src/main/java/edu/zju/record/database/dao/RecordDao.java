package edu.zju.record.database.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import edu.zju.record.bean.FileBean;
import edu.zju.record.bean.RecordBean;
import edu.zju.record.util.Common;

@Dao
public interface RecordDao {
    @Insert
    void insertBean(RecordBean bean);

    @Update
    void updateBean(RecordBean bean);

    @Update
    void updateBean(List<RecordBean> beans);

    @Query("SELECT * FROM recordbean WHERE wordId = :recordId")
    RecordBean getBean(String recordId);

    @Query("SELECT * FROM recordbean order by addTime desc")
    List<RecordBean> getAllBean();

    @Query("SELECT * FROM recordbean WHERE status > " + Common.STATUS_DELETE + " AND wordId = :wordId order by addTime desc")
    List<RecordBean> getAll(String wordId);

    @Query("SELECT * FROM recordbean WHERE status = " + Common.STATUS_DEFAULT + " AND wordId = :wordId order by addTime desc")
    List<RecordBean> getUn(String wordId);

    @Query("SELECT * FROM recordbean WHERE status = " + Common.STATUS_COMPLETE + " AND wordId = :wordId order by addTime desc")
    List<RecordBean> getDone(String wordId);

}
