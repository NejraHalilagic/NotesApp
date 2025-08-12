package com.example.poemnotes;

public class Item {
    int id;
    String nameOfPoem;
    String date;

    public Item(int id, String nameOfPoem, String date){

        this.id = id;
        this.nameOfPoem = nameOfPoem;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNameOfPoem() {
        return nameOfPoem;
    }

    public void setNameOfPoem(String nameOfPoem) {

        this.nameOfPoem = nameOfPoem;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }


}
