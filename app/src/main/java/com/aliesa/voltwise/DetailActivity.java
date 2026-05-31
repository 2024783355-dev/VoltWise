package com.aliesa.voltwise;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailMonth, tvDetailUnits, tvDetailTotalCharges, tvDetailRebate, tvDetailFinalCost;
    private Button btnBackDetail, btnEdit, btnDeleteDetail;
    private DatabaseHelper dbHelper;
    private int billId;
    private BillModel currentBill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnits = findViewById(R.id.tvDetailUnits);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnBackDetail = findViewById(R.id.btnBackDetail);
        btnEdit = findViewById(R.id.btnEdit);
        btnDeleteDetail = findViewById(R.id.btnDeleteDetail);

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("bill_id", -1);

        if (billId == -1) {
            Toast.makeText(this, "Error loading bill", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        btnBackDetail.setOnClickListener(v -> finish());

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(DetailActivity.this, EditBillActivity.class);
            intent.putExtra("bill_id", billId);
            startActivity(intent);
        });

        btnDeleteDetail.setOnClickListener(v -> confirmDelete());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBillDetails();
    }

    private void loadBillDetails() {
        currentBill = dbHelper.getBillById(billId);

        if (currentBill != null) {
            tvDetailMonth.setText(currentBill.getMonth());
            tvDetailUnits.setText(currentBill.getUnits() + " kWh");
            tvDetailTotalCharges.setText(String.format("RM %.2f", currentBill.getTotalCharges()));
            tvDetailRebate.setText(String.format("%.0f%%", currentBill.getRebate()));
            tvDetailFinalCost.setText(String.format("RM %.2f", currentBill.getFinalCost()));
        } else {
            Toast.makeText(this, "Bill not found", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Record")
                .setMessage("Are you sure you want to delete this bill record for " + currentBill.getMonth() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteRecord())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteRecord() {
        boolean deleted = dbHelper.deleteBill(billId);

        if (deleted) {
            Toast.makeText(this, "Record deleted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to delete record", Toast.LENGTH_SHORT).show();
        }
    }
}