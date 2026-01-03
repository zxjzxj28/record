package edu.zju.record.bean;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity
public class RecordBean implements Serializable {
    @PrimaryKey
    @NonNull
    public String recordId;
    public String wordId;
    public String name;
    public String path;
    public long length;
    public long addTime;
    public int status;
}
