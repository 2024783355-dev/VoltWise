package com.aliesa.voltwise;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class RecordsActivity extends AppCompatActivity {

    private ListView lvRecords;
    private Button btnBack;
    private TextView tvEmpty;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_records);

        // Initialize views
        lvRecords = findViewById(R.id.lvRecords);
        btnBack = findViewById(R.id.btnBack);
        tvEmpty = findViewById(R.id.tvEmpty);

        // Initialize database
        dbHelper = new DatabaseHelper(this);

        // Back button - Go to MainActivity
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Go to MainActivity
                Intent intent = new Intent(RecordsActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadRecords();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecords();
    }

    private void loadRecords() {
        List<BillModel> billList = dbHelper.getAllBills();

        if (billList != null && !billList.isEmpty()) {
            List<String> displayData = new ArrayList<>();
            for (BillModel bill : billList) {
                String displayText = bill.getMonth() + " - RM " + String.format("%.2f", bill.getFinalCost());
                displayData.add(displayText);
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                    this,
                    android.R.layout.simple_list_item_1,
                    displayData
            ) {
                @Override
                public View getView(int position, View convertView, ViewGroup parent) {
                    View view = super.getView(position, convertView, parent);
                    TextView textView = view.findViewById(android.R.id.text1);
                    textView.setTextColor(getResources().getColor(android.R.color.white));
                    textView.setTextSize(16);
                    return view;
                }
            };

            lvRecords.setAdapter(adapter);
            lvRecords.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);

            List<BillModel> finalBillList = billList;
            lvRecords.setOnItemClickListener((parent, view, position, id) -> {
                BillModel selectedBill = finalBillList.get(position);
                Intent intent = new Intent(RecordsActivity.this, DetailActivity.class);
                intent.putExtra("bill_id", selectedBill.getId());
                startActivity(intent);
            });

        } else {
            lvRecords.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onBackPressed() {
        // Go to MainActivity when back button is pressed
        Intent intent = new Intent(RecordsActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}