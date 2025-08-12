package com.example.poemnotes;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.Executors;

public class ViewAdapter extends RecyclerView.Adapter<ViewHolder> {

   Context context;
   List<Item> items;
   StoredNotesDatabase notesDatabase;

   public ViewAdapter (Context context, List<Item>items, StoredNotesDatabase notesDatabase){
       this.context = context;
       this.items = items;
       this.notesDatabase = notesDatabase;

   }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.card_view_recycler_view, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

       Item item = items.get(position);

       holder.poemName.setText(items.get(position).getNameOfPoem());
       holder.date.setText(items.get(position).getDate());


       holder.itemView.setOnClickListener(new View.OnClickListener()
       {
           @Override
           public void onClick(View v) {
               //after clicking the item on recycler view this code here sends the id number of that item so it is compared to the
               //content thats been previously saved in database, so in other activity it could be displayed
               Intent intent = new Intent(context, Notes.class);
               intent.putExtra("noteId", item.getId());
               intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
               context.startActivity(intent);

           }
       });


       //NEW CODE HERE
       holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
           @Override
           public boolean onLongClick(View v) {
               int currentPosition = holder.getAbsoluteAdapterPosition();
               showDeleteDialogBox(currentPosition);
               return true;
           }

       });


    }


    @Override
    public int getItemCount() {
        return items.size();
    }

    //i also had to make adapter which would notify recycler view if something is added so it would display immediately
    public void addItem(Item newNote) {
        items.add(newNote);
        notifyItemInserted(items.size() - 1);  // Notify the adapter that the data has changed
    }


    //NEW CODE FROM HERE

    //this helps add existing items just once when i get back to the main screen
    public void setItems(List<Item> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        notifyDataSetChanged();
    }

    private void showDeleteDialogBox(int position){
       Activity activity = (Activity) context;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("Delete");
        builder.setMessage("Do you wish to delete the note?");
        builder.setPositiveButton("Yes", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                int noteId = items.get(position).getId();

                Executors.newSingleThreadExecutor().execute(() -> {
                    if (noteId != -1) {
                        StoredNote existingNote = notesDatabase.storedNoteDAO().getNoteById(noteId);

                        if (existingNote != null) {
                            notesDatabase.storedNoteDAO().deleteNote(existingNote);
                            Log.d("delete", "Note deleted:" + noteId);



                        }

                        activity.runOnUiThread(() -> {
                            items.remove(position);
                            notifyItemRemoved(position);
                        });
                    }
                });

            }
        });
        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.cancel();
            }
        });

        // Show the dialog
        AlertDialog dialog = builder.create();
        dialog.show();
    }



}
