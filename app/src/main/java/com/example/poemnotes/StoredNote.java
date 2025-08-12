package com.example.poemnotes;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class StoredNote {

    @PrimaryKey(autoGenerate = true)
    public int id;


    @ColumnInfo(name = "Name Of Poem")
    public String nameOfPoem;

    @ColumnInfo(name = "Content of Poem")
    public String content;

    @ColumnInfo(name = "Date")
    public  String date;

    public StoredNote(String nameOfPoem, String content, String date){
        this.nameOfPoem = nameOfPoem;
        this.content = content;
        this.date= date;
    }

    public int getId() {
        return id;
    }
    public String getNameOfPoem() {
        return nameOfPoem;
    }

    public String getContent() {
        return content;
    }
    public String getDate() {
        return date;
    }

    public void setId(int id) {this.id = id;}

    public void setNameOfPoem(String nameOfPoem) {
        this.nameOfPoem = nameOfPoem;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
