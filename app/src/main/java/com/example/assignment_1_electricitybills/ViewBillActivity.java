package com.example.assignment_1_electricitybills;


import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class ViewBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    TextView textMonth, textUnits, textRebate, textTotalCharges, textFinalCost;
    Button buttonBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bill);

        dbHelper = new DataHelper(this);
        textMonth = findViewById(R.id.textViewDetailMonth);
        textUnits = findViewById(R.id.textViewDetailUnits);
        textRebate = findViewById(R.id.textViewDetailRebate);
        textTotalCharges = findViewById(R.id.textViewDetailTotalCharges);
        textFinalCost = findViewById(R.id.textViewDetailFinalCost);
        buttonBack = findViewById(R.id.buttonBackView);

        int billId = getIntent().getIntExtra("bill_id", -1);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT id, month, units, rebate, total_charges, final_cost FROM bills WHERE id = " + billId, null);

        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            double units = cursor.getDouble(2);
            double rebate = cursor.getDouble(3);
            double totalCharges = cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            textMonth.setText("Month: " + month);
            textUnits.setText(String.format(Locale.ENGLISH, "Units Used: %.2f kWh", units));
            textRebate.setText(String.format(Locale.ENGLISH, "Rebate: %.0f%%", rebate));
            textTotalCharges.setText(String.format(Locale.ENGLISH, "Total Charges: RM %.2f", totalCharges));
            textFinalCost.setText(String.format(Locale.ENGLISH, "Final Cost: RM %.2f", finalCost));
        }
        cursor.close();

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}
