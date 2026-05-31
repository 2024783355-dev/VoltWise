package com.aliesa.voltwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebateValue, tvTotalCharges, tvRebateAmount, tvFinalCost, tvError;
    private MaterialButton btnCalculate, btnSave, btnRecords, btnAbout;
    private CardView cardResults;
    private DatabaseHelper dbHelper;

    private String selectedMonth;
    private int units;
    private double rebatePercent;
    private double totalCharges;
    private double rebateAmount;
    private double finalCost;

    // Month array
    private String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Set title bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("VoltWise™");
            getSupportActionBar().setBackgroundDrawable(getDrawable(R.drawable.spinner_bg));
            getSupportActionBar().setElevation(0);
        }

        // Initialize views
        initViews();

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Setup month spinner
        setupSpinner();

        // Setup seekbar for rebate
        setupSeekBar();

        // Calculate Now button
        btnCalculate.setOnClickListener(v -> calculate());

        // Save button
        btnSave.setOnClickListener(v -> saveRecord());

        // Records button
        btnRecords.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RecordsActivity.class);
            startActivity(intent);
        });

        // About button
        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        // Show helpful notice
        Toast.makeText(this, "💡 Tip: Use slider to add rebate (0-5%)", Toast.LENGTH_LONG).show();
    }

    private void initViews() {
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvRebateAmount = findViewById(R.id.tvRebateAmount);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvError = findViewById(R.id.tvError);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnSave = findViewById(R.id.btnSave);
        btnRecords = findViewById(R.id.btnRecords);
        btnAbout = findViewById(R.id.btnAbout);
        cardResults = findViewById(R.id.cardResults);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        spinnerMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMonth = months[position];
                if (view != null) {
                    ((TextView) view).setTextColor(getColor(android.R.color.white));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSeekBar() {
        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                tvRebateValue.setText(rebatePercent + "%");
                if (cardResults.getVisibility() == View.VISIBLE) {
                    calculate();
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (cardResults.getVisibility() == View.VISIBLE) {
                    Toast.makeText(MainActivity.this, "Rebate set to " + rebatePercent + "%", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void calculate() {
        tvError.setText("");

        // Validate input
        String unitsStr = etUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            tvError.setText("⚠ Please enter the number of electricity units used");
            cardResults.setVisibility(View.GONE);
            return;
        }

        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            tvError.setText("⚠ Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            tvError.setText("⚠ Units must be between 1 and 1000 kWh");
            return;
        }

        // Calculate
        totalCharges = ElectricityCalculator.calculateTotalCharges(units);
        rebateAmount = totalCharges * (rebatePercent / 100);
        finalCost = totalCharges - rebateAmount;

        // Display results
        cardResults.setVisibility(View.VISIBLE);
        tvTotalCharges.setText(String.format("RM %.2f", totalCharges));
        tvRebateAmount.setText(String.format("- RM %.2f", rebateAmount));
        tvFinalCost.setText(String.format("RM %.2f", finalCost));

        Toast.makeText(this, "Calculation complete!", Toast.LENGTH_SHORT).show();
    }

    private void saveRecord() {
        if (cardResults.getVisibility() != View.VISIBLE) {
            tvError.setText("⚠ Please calculate first before saving");
            return;
        }

        // Check if month is selected
        if (selectedMonth == null || selectedMonth.isEmpty()) {
            tvError.setText("⚠ Please select a month");
            return;
        }

        boolean inserted = dbHelper.insertBill(selectedMonth, units, totalCharges, rebatePercent, finalCost);

        if (inserted) {
            Toast.makeText(this, "✅ Bill record saved for " + selectedMonth, Toast.LENGTH_LONG).show();

            // Clear the form after successful save
            clearForm();

            // Show confirmation
            Toast.makeText(this, "Form cleared! Ready for next entry", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "❌ Failed to save record", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        // Clear units input
        etUnits.setText("");

        // Reset rebate slider to 0
        sbRebate.setProgress(0);
        rebatePercent = 0;
        tvRebateValue.setText("0%");

        // Hide results card
        cardResults.setVisibility(View.GONE);

        // Clear error message
        tvError.setText("");

        // Reset calculation variables
        units = 0;
        totalCharges = 0;
        rebateAmount = 0;
        finalCost = 0;

        // Reset month spinner to first item (January)
        spinnerMonth.setSelection(0);

        // Clear focus from edit text
        etUnits.clearFocus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Clear any error messages when returning to app
        tvError.setText("");
    }
}