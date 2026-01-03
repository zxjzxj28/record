package edu.zju.record.bean;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity
public class WordBean implements Serializable {
    @PrimaryKey
    @NonNull
    public String wordId;
    public String fileId;
    public String content;
    public int status;
}
