package com.example.assignment_1_electricitybills;

import android.content.Intent;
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
import com.example.assignment_1_electricitybills.R;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText editTextUnits;
    private SeekBar seekBarRebate;
    private TextView textViewRebateLabel, textViewNotice, textViewTotalCharges, textViewFinalCost;
    private Button buttonCalculate, buttonSave, buttonList, buttonAbout;

    private DataHelper dbHelper;
    private boolean hasCalculated = false;
    private double lastUnits = 0.0;
    private double lastRebate = 0.0;
    private double lastTotalCharges = 0.0;
    private double lastFinalCost = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebateLabel = findViewById(R.id.textViewRebateLabel);
        textViewNotice = findViewById(R.id.textViewNotice);
        textViewTotalCharges = findViewById(R.id.textViewTotalCharges);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonList = findViewById(R.id.buttonList);
        buttonAbout = findViewById(R.id.buttonAbout);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this, R.array.months_array, android.R.layout.simple_spinner_item);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                textViewRebateLabel.setText("Rebate Percentage: " + progress + "%");
                hasCalculated = false;
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        buttonCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performCalculation(false);
            }
        });

        buttonSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!performCalculation(true)) {
                    return;
                }
                String month = spinnerMonth.getSelectedItem().toString();
                SQLiteDatabase db = dbHelper.getWritableDatabase();
                String sql = "INSERT INTO bills (month, units, rebate, total_charges, final_cost) VALUES ('" +
                        month + "', " +
                        lastUnits + ", " +
                        lastRebate + ", " +
                        lastTotalCharges + ", " +
                        lastFinalCost + ");";
                db.execSQL(sql);

                textViewNotice.setTextColor(getResources().getColor(R.color.notice_blue));
                textViewNotice.setText("Notice: Saved " + month + " bill to local database.");
                Toast.makeText(getApplicationContext(), "Data Successfully Added", Toast.LENGTH_SHORT).show();

                if (BillListActivity.bla != null) {
                    BillListActivity.bla.RefreshList();
                }
            }
        });

        buttonList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, BillListActivity.class);
                startActivity(intent);
            }
        });

        buttonAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AboutActivity.class);
                startActivity(intent);
            }
        });
    }

    private boolean performCalculation(boolean fromSave) {
        String rawUnits = editTextUnits.getText().toString().trim();
        if (TextUtils.isEmpty(rawUnits)) {
            editTextUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            textViewNotice.setTextColor(getResources().getColor(R.color.error_red));
            textViewNotice.setText("Error: Electricity unit field cannot be empty.");
            return false;
        }

        double units;
        try {
            units = Double.parseDouble(rawUnits);
        } catch (NumberFormatException e) {
            editTextUnits.setError("Invalid number");
            textViewNotice.setTextColor(getResources().getColor(R.color.error_red));
            textViewNotice.setText("Error: Please enter a valid numeric kWh value.");
            return false;
        }

        if (units < 1.0 || units > 1000.0) {
            editTextUnits.setError("Must be between 1 and 1000 kWh");
            textViewNotice.setTextColor(getResources().getColor(R.color.error_red));
            textViewNotice.setText("Error: Units must be between 1 and 1000 kWh.");
            return false;
        }

        int rebate = seekBarRebate.getProgress();
        if (rebate < 0 || rebate > 5) {
            textViewNotice.setTextColor(getResources().getColor(R.color.error_red));
            textViewNotice.setText("Error: Rebate must be between 0% and 5%.");
            return false;
        }

        BillCalculator.Result result = BillCalculator.calculate(units, rebate);
        lastUnits = units;
        lastRebate = rebate;
        lastTotalCharges = result.totalCharges;
        lastFinalCost = result.finalCost;
        hasCalculated = true;

        textViewTotalCharges.setText(String.format(Locale.ENGLISH, "Total Charges: RM %.2f", lastTotalCharges));
        textViewFinalCost.setText(String.format(Locale.ENGLISH, "Final Cost After Rebate: RM %.2f", lastFinalCost));

        if (!fromSave) {
            textViewNotice.setTextColor(getResources().getColor(R.color.notice_blue));
            textViewNotice.setText("Notice: Calculation updated. Tap Save to store in database.");
        }
        return true;
    }
}