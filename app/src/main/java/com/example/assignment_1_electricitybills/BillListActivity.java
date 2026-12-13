package com.example.assignment_1_electricitybills;

import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class BillListActivity extends AppCompatActivity {

    protected Cursor cursor;
    DataHelper dbcenter;
    ListView listViewBills;
    String[] displayItems;
    int[] billIds;
    Button buttonBack;
    public static BillListActivity bla;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        bla = this;
        dbcenter = new DataHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        buttonBack = findViewById(R.id.buttonBackList);
        RefreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }

    public void RefreshList() {
        SQLiteDatabase db = dbcenter.getReadableDatabase();
        cursor = db.rawQuery("SELECT id, month, final_cost FROM bills ORDER BY id DESC", null);

        int count = cursor.getCount();
        displayItems = new String[count];
        billIds = new int[count];

        cursor.moveToFirst();
        for (int i = 0; i < count; i++) {
            cursor.moveToPosition(i);
            billIds[i] = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(2);
            displayItems[i] = month + " - RM " + String.format(Locale.ENGLISH, "%.2f", finalCost);
        }
        cursor.close();

        buttonBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        listViewBills.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayItems));
        listViewBills.setSelected(true);

        listViewBills.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                final int selectedId = billIds[position];
                final CharSequence[] dialogItem = {"View Bill", "Update Bill", "Delete Bill"};

                AlertDialog.Builder builder = new AlertDialog.Builder(BillListActivity.this);
                builder.setTitle("Selection");
                builder.setItems(dialogItem, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int item) {
                        switch (item) {
                            case 0:
                                Intent viewIntent = new Intent(getApplicationContext(), ViewBillActivity.class);
                                viewIntent.putExtra("bill_id", selectedId);
                                startActivity(viewIntent);
                                break;
                            case 1:
                                Intent updateIntent = new Intent(getApplicationContext(), UpdateBillActivity.class);
                                updateIntent.putExtra("bill_id", selectedId);
                                startActivity(updateIntent);
                                break;
                            case 2:
                                SQLiteDatabase writeDb = dbcenter.getWritableDatabase();
                                writeDb.execSQL("DELETE FROM bills WHERE id = " + selectedId);
                                Toast.makeText(getApplicationContext(), "Data Successfully Removed", Toast.LENGTH_SHORT).show();
                                RefreshList();
                                break;
                        }
                    }
                });
                builder.create().show();
            }
        });

        ((ArrayAdapter<?>) listViewBills.getAdapter()).notifyDataSetInvalidated();
    }
}