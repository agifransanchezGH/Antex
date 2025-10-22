package com.example.antex2;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import kotlin.reflect.KFunction;

public class HistoryActivity extends AppCompatActivity {
    private RecyclerView recyclerView;

    ImageButton goBack;
    private ExpenseAdapter adapter;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        recyclerView = findViewById(R.id.rv_expense_history);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ExpenseAdapter(ExpenseRepository.getExpenses(), false);
        recyclerView.setAdapter(adapter);

        goBack = findViewById(R.id.return_button);
        goBack.setOnClickListener(v -> goToRegister());

    }

    private void goToRegister() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
