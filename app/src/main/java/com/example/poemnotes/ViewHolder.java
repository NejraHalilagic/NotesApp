package com.example.poemnotes;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ViewHolder extends RecyclerView.ViewHolder{

    TextView poemName;
    TextView date;


    public ViewHolder(@NonNull View itemView) {
        super(itemView);

        poemName = itemView.findViewById(R.id.poemName);
        date = itemView.findViewById(R.id.date);
    }
}
