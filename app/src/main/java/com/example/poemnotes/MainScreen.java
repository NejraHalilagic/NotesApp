package com.example.poemnotes;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class MainScreen extends AppCompatActivity {

    ViewAdapter adapter;
    List<Item> items = new ArrayList<>();
    ;
    StoredNotesDatabase notesDatabase;

    // ActivityResultLauncher to handle result from Notes activity
    //i need this code here so the new note that i make would display when i get back to MainScreen activity
    //without shutting the application first
    private final ActivityResultLauncher<Intent> noteLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {

                    Intent data = result.getData();

                    // Get the new or updated note details
                    int noteId = data.getIntExtra("noteId", -1);
                    String noteName = data.getStringExtra("noteName");
                    String noteDate = data.getStringExtra("noteDate");


                    if (noteId != -1) {
                        // Create a new Item from the returned note
                        Item newItem = new Item(noteId, noteName, noteDate);
                        // Add the new item to the list and update the adapter
                        items.add(newItem);
                        adapter.addItem(newItem);

                    }
                }
            }
    );




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main_screen);


        notesDatabase = StoredNotesDatabase.getInstance(getApplicationContext());
        List<StoredNote> notesList = notesDatabase.storedNoteDAO().getAllStoredNotes();


        for (StoredNote list : notesList) {
            Item item = new Item(list.getId(), list.getNameOfPoem(), list.getDate());
            items.add(item);
        }


        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(new ViewAdapter(getApplicationContext(), items, StoredNotesDatabase.getInstance(getApplicationContext())));


        adapter = new ViewAdapter(this, items, StoredNotesDatabase.getInstance(this));
        recyclerView.post(() -> {
            recyclerView.scrollToPosition(items.size() - 1);
        });
        recyclerView.setAdapter(adapter);

        FloatingActionButton floatingAddButton = findViewById(R.id.floatingAddButton);
        floatingAddButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainScreen.this, Notes.class);
                //startActivity(intent);
                noteLauncher.launch(intent);
            }
        });



    }

    //this here resolves the problem of getting the correct list on recycler view
    //so nothing is duplicated when it gets back
    @Override
    protected void onResume() {
        super.onResume();
        loadNotes(); // Refresh the list every time the activity resumes
    }

    private void loadNotes() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<StoredNote> allNotes = notesDatabase.storedNoteDAO().getAllStoredNotes();
            List<Item> itemList = new ArrayList<>();
            for (StoredNote note : allNotes) {
                itemList.add(new Item(note.getId(), note.getNameOfPoem(), note.getDate()));
            }
            runOnUiThread(() -> {
                adapter.setItems(itemList); // Use setItems to replace the list
            });

        });

    }
}

