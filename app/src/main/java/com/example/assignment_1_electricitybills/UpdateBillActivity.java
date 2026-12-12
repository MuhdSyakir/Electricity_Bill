package com.example.assignment_1_electricitybills;


import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UpdateBillActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbHelper;
    Spinner spinnerMonth;
    EditText editTextUnits;
    SeekBar seekBarRebate;
    TextView textRebateLabel;
    Button buttonUpdate, buttonBack;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_bill);

        dbHelper = new DataHelper(this);
        spinnerMonth = findViewById(R.id.spinnerUpdateMonth);
        editTextUnits = findViewById(R.id.editTextUpdateUnits);
        seekBarRebate = findViewById(R.id.seekBarUpdateRebate);
        textRebateLabel = findViewById(R.id.textViewUpdateRebateLabel);
        buttonUpdate = findViewById(R.id.buttonUpdateBill);
        buttonBack = findViewById(R.id.buttonBackUpdate);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.months_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textRebateLabel.setText("Rebate Percentage: " + progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        billId = getIntent().getIntExtra("bill_id", -1);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT month, units, rebate FROM bills WHERE id = " + billId, null);

        if (cursor.moveToFirst()) {
            String savedMonth = cursor.getString(0);
            double savedUnits = cursor.getDouble(1);
            int savedRebate = (int) cursor.getDouble(2);

            int spinnerPos = adapter.getPosition(savedMonth);
            if (spinnerPos >= 0) {
                spinnerMonth.setSelection(spinnerPos);
            }
            editTextUnits.setText(String.valueOf(savedUnits));
            seekBarRebate.setProgress(savedRebate);
            textRebateLabel.setText("Rebate Percentage: " + savedRebate + "%");
        }
        cursor.close();

        buttonUpdate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String rawUnits = editTextUnits.getText().toString().trim();
                if (TextUtils.isEmpty(rawUnits)) {
                    editTextUnits.setError("Enter units (1 - 1000 kWh)");
                    return;
                }

                double units;
                try {
                    units = Double.parseDouble(rawUnits);
                } catch (NumberFormatException e) {
                    editTextUnits.setError("Invalid number");
                    return;
                }

                if (units < 1.0 || units > 1000.0) {
                    editTextUnits.setError("Must be 1 - 1000 kWh");
                    return;
                }

                String month = spinnerMonth.getSelectedItem().toString();
                int rebate = seekBarRebate.getProgress();
                BillCalculator.Result result = BillCalculator.calculate(units, rebate);

                SQLiteDatabase writeDb = dbHelper.getWritableDatabase();
                String sql = "UPDATE bills SET " +
                        "month = '" + month + "', " +
                        "units = " + units + ", " +
                        "rebate = " + rebate + ", " +
                        "total_charges = " + result.totalCharges + ", " +
                        "final_cost = " + result.finalCost + " " +
                        "WHERE id = " + billId;
                writeDb.execSQL(sql);

                Toast.makeText(getApplicationContext(), "Data Successfully Updated", Toast.LENGTH_SHORT).show();
                if (BillListActivity.bla != null) {
                    BillListActivity.bla.RefreshList();
                }
                finish();
            }
        });

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}