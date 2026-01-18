package com.example.bmicalculator;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.jetbrains.annotations.Contract;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private EditText editTextHeight, editTextWeight;
    private LinearLayout resultCard;
    private TextView textViewBMIValue, textViewBMICategory, textViewEmptyHistory;
    private ListView listViewHistory;
    private BMIDatabase bmiDatabase;
    private List<BMIRecord> historyList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        editTextHeight = findViewById(R.id.editTextHeight);
        editTextWeight = findViewById(R.id.editTextWeight);
        Button buttonCalculate = findViewById(R.id.buttonCalculate);
        Button buttonClearHistory = findViewById(R.id.buttonClearHistory);
        resultCard = findViewById(R.id.resultCard);
        textViewBMIValue = findViewById(R.id.textViewBMIValue);
        textViewBMICategory = findViewById(R.id.textViewBMICategory);
        textViewEmptyHistory = findViewById(R.id.textViewEmptyHistory);
        listViewHistory = findViewById(R.id.listViewHistory);

        bmiDatabase = BMIDatabase.getInstance(this);

        loadHistory();

        buttonCalculate.setOnClickListener(v -> calculateBMI());

        buttonClearHistory.setOnClickListener(v -> clearHistory());

        listViewHistory.setOnItemLongClickListener((parent, view, position, id) -> {
            deleteRecord(position);
            return true;
        });
    }

    private void calculateBMI(){
        String heightStr = editTextHeight.getText().toString();
        String weightStr = editTextWeight.getText().toString();

        if(heightStr.isEmpty() || weightStr.isEmpty()){
            Toast.makeText(this, "Please enter height and weight", Toast.LENGTH_SHORT).show();
            return;
        }

        double height, weight;

        try{
            height = Double.parseDouble(heightStr);
            weight = Double.parseDouble(weightStr);
        } catch (NumberFormatException e){
            Toast.makeText(this, "Please enter valid numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        if(height <= 0 || weight <= 0){
            Toast.makeText(this, "Height and Weight must be greater than 0", Toast.LENGTH_SHORT).show();
            return;
        }

        double heightInMeters = height / 100.0;
        double bmi = weight / (heightInMeters * heightInMeters);

        String category = getBMICategory(bmi);
        int color = getCategoryColor(category);

        DecimalFormat df = new DecimalFormat("#.#");
        textViewBMIValue.setText(df.format(bmi));
        textViewBMICategory.setText(category);
        textViewBMICategory.setTextColor(color);
        resultCard.setVisibility(View.VISIBLE);

        BMIRecord record = new BMIRecord(height, weight, bmi, category, System.currentTimeMillis());
        bmiDatabase.bmiDao().insert(record);

        loadHistory();

        Toast.makeText(this, "BMI Calculated!", Toast.LENGTH_SHORT).show();
    }

    @NonNull
    @Contract(pure = true)
    private String getBMICategory(double bmi){
        if(bmi < 18.5) {
            return "Underweight";
        } else if(bmi < 25.0) {
            return "Normal Weight";
        } else if(bmi < 30.0) {
            return "Overweight";
        } else {
            return "Obese";
        }
    }

    private int getCategoryColor(@NonNull String category) {
        switch(category){
            case "Underweight":
                return Color.parseColor("#3498db");
            case "Normal Weight":
                return Color.parseColor("#27ae60");
            case "Overweight":
                return Color.parseColor("#f39c12");
            case "Obese":
                return Color.parseColor("#e74c3c");
            default:
                return Color.BLACK;
        }
    }

    private void loadHistory(){
        historyList = bmiDatabase.bmiDao().getAllRecords();

        if(historyList.isEmpty()){
            textViewEmptyHistory.setVisibility(View.VISIBLE);
            listViewHistory.setVisibility(View.GONE);
            resultCard.setVisibility(View.GONE);
        } else {
            textViewEmptyHistory.setVisibility(View.GONE);
            listViewHistory.setVisibility(View.VISIBLE);
        }

        List<String> displayList = new ArrayList<>();
        DecimalFormat df = new DecimalFormat("#.#");
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault());

        for(BMIRecord record : historyList){
            String date = dateFormat.format(new Date(record.getTimestamp()));
            String display = "BMI: " + df.format(record.getBmi()) + " - " + record.getCategory() +
                    "\nH: " + df.format(record.getHeight()) + "cm, W: " + df.format(record.getWeight()) + "kg\n" + date;
            displayList.add(display);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewHistory.setAdapter(adapter);
    }

    private void clearHistory() {
        if(historyList.isEmpty()){
            Toast.makeText(this, "History is already empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle("Clear History")
                .setMessage("Are you sure to delete all BMI record ?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    bmiDatabase.bmiDao().deleteAllRecords();
                    loadHistory();
                    Toast.makeText(this, "History Cleared!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRecord(int position){
        BMIRecord record = historyList.get(position);
        
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure to delete this BMI record ?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    bmiDatabase.bmiDao().delete(record);
                    loadHistory();
                    Toast.makeText(this, "Record Deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
