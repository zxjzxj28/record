package edu.zju.record.bean;

import androidx.annotation.NonNull;
import androidx.room.DatabaseView;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

import edu.zju.record.util.Common;


@DatabaseView("SELECT f.*, f1.num, f2.total " +
        "FROM filebean AS f " +
        "LEFT JOIN (SELECT w.fileId,count(w.wordId) as num from filebean as f left join wordbean as w on w.fileId=f.fileId where w.status=" + Common.STATUS_COMPLETE + " group by f.fileId) as f1 on f1.fileId=f.fileId " +
        "LEFT JOIN (SELECT w.fileId,count(w.wordId) as total from filebean as f left join wordbean as w on w.fileId=f.fileId where w.status>" + Common.STATUS_DELETE + " group by f.fileId) as f2 on f2.fileId=f.fileId " +
        "WHERE f.status>" + Common.STATUS_DELETE)
public class FileViewBean implements Serializable {
    @PrimaryKey
    @NonNull
    public String fileId;
    public String title;
    public String content;
    public long addTime;
    public String path;
    public long length;
    public int status;
    public int num;
    public int total;
}
