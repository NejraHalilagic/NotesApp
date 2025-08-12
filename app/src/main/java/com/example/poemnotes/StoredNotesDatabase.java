package com.example.poemnotes;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {StoredNote.class}, version = 1)
public abstract class StoredNotesDatabase extends RoomDatabase {

    private static StoredNotesDatabase instance;
    public abstract StoredNoteDAO storedNoteDAO();


    public static synchronized StoredNotesDatabase getInstance(Context context){
        if(instance == null){
            instance = Room.databaseBuilder(context.getApplicationContext(),
                    StoredNotesDatabase.class, "NotesDatabase")
                    .allowMainThreadQueries().build();
        }
        return instance;

    }


}
