package com.example.poemnotes;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.Room;
import androidx.sqlite.db.SupportSQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class Notes extends AppCompatActivity {

    SimpleDateFormat currentDate;
    EditText poemName;
    EditText poem;
    Button checkButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notes);

        StoredNotesDatabase notesDatabase = StoredNotesDatabase.getInstance(getApplicationContext());


        poemName = findViewById(R.id.typePoemName);
        poem = findViewById(R.id.typePoem);
        currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());


        //here the id number of an item is taken, compared and if the id is not null
        //the data from the database is displayed to existing editTexts
        int noteId = getIntent().getIntExtra("noteId", -1);

        Executors.newSingleThreadExecutor().execute(() -> {
            StoredNote note = notesDatabase.storedNoteDAO().getNoteById(noteId);

            if(note != null){
                runOnUiThread(()->{
                    poemName.setText(note.getNameOfPoem());
                    poem.setText(note.getContent());

                });
            }

        });


        //here the check button is used either to insert the data or to update the data
        //depending on the result of the if/else statement
        checkButton = findViewById(R.id.checkButton);
        checkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String typedName = poemName.getText().toString();
                String poemContent =  poem.getText().toString();
                String currentDateText = currentDate.format(new Date());

                if (typedName.isEmpty() && poemContent.isEmpty()) {
                    runOnUiThread(() -> finish());
                    return;
                }

                //this executros code here makes datatabase operations run in the background so it doesnt interapt the main thread <3
                Executors.newSingleThreadExecutor().execute(() -> {
                    if (noteId != -1) {
                        StoredNote existingNote = notesDatabase.storedNoteDAO().getNoteById(noteId);

                        if (existingNote != null) {
                            existingNote.setNameOfPoem(typedName);
                            existingNote.setContent(poemContent);

                            notesDatabase.storedNoteDAO().updateNote(existingNote);
                            Log.d("update", "Note updated:" + noteId);
                        }
                        runOnUiThread(() -> finish());  // Close the activity and go back

                    } else {


                            StoredNote note = new StoredNote(typedName, poemContent, currentDateText);
                            notesDatabase.storedNoteDAO().insertAllNotes(note);
                            List<StoredNote> notesList = notesDatabase.storedNoteDAO().getAllStoredNotes();
                            for (StoredNote list : notesList) {
                                Log.d("notes", list.getNameOfPoem() + " " + list.getContent() + " " + list.getDate());
                            }

                            //here i needed new id that is added with new note so i could send it to previous activity
                            //so it would display me what i have just entered if i click on it immediately after

                            int newNoteId = notesDatabase.storedNoteDAO().getLatestNote().getId();

                            Intent result = new Intent();
                            result.putExtra("noteId", newNoteId);
                            result.putExtra("noteName", note.getNameOfPoem());
                            result.putExtra("noteDate", note.getDate());


                            setResult(RESULT_OK, result);


                            runOnUiThread(() -> finish());  // Close the activity and go back


                    }

                });

            }
        });

    }


}