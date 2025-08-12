package com.example.poemnotes;


import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StoredNoteDAO {

    @Insert
    public void insertAllNotes(StoredNote... storedNotes);

    @Query("SELECT * FROM storednote")
    List<StoredNote> getAllStoredNotes();

    @Query("SELECT * FROM storednote WHERE id = :noteId")
    StoredNote getNoteById(int noteId);

    @Query("SELECT * FROM storednote ORDER BY id DESC LIMIT 1")
    StoredNote getLatestNote();

    @Update
    void updateNote(StoredNote note);

    @Delete
    void deleteNote(StoredNote note);

}
