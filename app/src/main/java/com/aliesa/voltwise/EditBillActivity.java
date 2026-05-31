package com.aliesa.voltwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class EditBillActivity extends AppCompatActivity {

    private Spinner spinnerEditMonth;
    private TextInputEditText etEditUnits;
    private SeekBar sbEditRebate;
    private TextView tvEditRebateValue, tvEditTotalCharges, tvEditFinalCost, tvEditError;
    private MaterialButton btnUpdateBill;
    private Button btnBackEdit;
    private CardView cardEditResults;
    private DatabaseHelper dbHelper;

    private int billId;
    private String selectedMonth;
    private int units;
    private double rebatePercent;
    private double totalCharges;
    private double finalCost;

    private String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_bill);

        initViews();
        dbHelper = new DatabaseHelper(this);

        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this, "Error loading bill", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillData();
        setupSpinner();
        setupSeekBar();

        btnBackEdit.setOnClickListener(v -> finish());
        btnUpdateBill.setOnClickListener(v -> updateBillAndGoToRecords());

        etEditUnits.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                calculateAndDisplay();
            }
        });
    }

    private void initViews() {
        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        sbEditRebate = findViewById(R.id.sbEditRebate);
        tvEditRebateValue = findViewById(R.id.tvEditRebateValue);
        tvEditTotalCharges = findViewById(R.id.tvEditTotalCharges);
        tvEditFinalCost = findViewById(R.id.tvEditFinalCost);
        tvEditError = findViewById(R.id.tvEditError);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnBackEdit = findViewById(R.id.btnBackEdit);
        cardEditResults = findViewById(R.id.cardEditResults);
    }

    private void loadBillData() {
        BillModel bill = dbHelper.getBillById(billId);

        if (bill != null) {
            selectedMonth = bill.getMonth();
            units = bill.getUnits();
            rebatePercent = bill.getRebate();
            totalCharges = bill.getTotalCharges();
            finalCost = bill.getFinalCost();

            etEditUnits.setText(String.valueOf(units));
            sbEditRebate.setProgress((int) rebatePercent);
            tvEditRebateValue.setText((int) rebatePercent + "%");
            tvEditTotalCharges.setText(String.format("RM %.2f", totalCharges));
            tvEditFinalCost.setText(String.format("RM %.2f", finalCost));
        } else {
            Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(adapter);

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(selectedMonth)) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }

        spinnerEditMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedMonth = months[position];
                if (view != null) {
                    ((TextView) view).setTextColor(getColor(android.R.color.white));
                }
                calculateAndDisplay();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupSeekBar() {
        sbEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebatePercent = progress;
                tvEditRebateValue.setText((int) rebatePercent + "%");
                calculateAndDisplay();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void calculateAndDisplay() {
        tvEditError.setText("");

        String unitsStr = etEditUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            return;
        }

        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            return;
        }

        if (units < 1 || units > 1000) {
            tvEditError.setText("⚠ Units must be between 1 and 1000 kWh");
            return;
        }

        totalCharges = ElectricityCalculator.calculateTotalCharges(units);
        finalCost = ElectricityCalculator.calculateFinalCost(totalCharges, rebatePercent);

        cardEditResults.setVisibility(View.VISIBLE);
        tvEditTotalCharges.setText(String.format("RM %.2f", totalCharges));
        tvEditFinalCost.setText(String.format("RM %.2f", finalCost));
    }

    private void updateBillAndGoToRecords() {
        String unitsStr = etEditUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            tvEditError.setText("⚠ Please enter electricity units");
            return;
        }

        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            tvEditError.setText("⚠ Please enter a valid number");
            return;
        }

        if (units < 1 || units > 1000) {
            tvEditError.setText("⚠ Units must be between 1 and 1000 kWh");
            return;
        }

        totalCharges = ElectricityCalculator.calculateTotalCharges(units);
        finalCost = ElectricityCalculator.calculateFinalCost(totalCharges, rebatePercent);

        boolean updated = dbHelper.updateBill(billId, selectedMonth, units, totalCharges, rebatePercent, finalCost);

        if (updated) {
            Toast.makeText(this, "✅ Bill updated successfully!", Toast.LENGTH_SHORT).show();

            // Go to RecordsActivity and clear back stack
            Intent intent = new Intent(EditBillActivity.this, RecordsActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "❌ Failed to update bill", Toast.LENGTH_SHORT).show();
        }
    }
}