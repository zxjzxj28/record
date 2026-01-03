package edu.zju.record.bean;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity
public class FileBean implements Serializable {
    @PrimaryKey
    @NonNull
    public String fileId;
    public String title;
    public String content;
    public long addTime;
    public String path;
    public long length;
    public int status;
}
