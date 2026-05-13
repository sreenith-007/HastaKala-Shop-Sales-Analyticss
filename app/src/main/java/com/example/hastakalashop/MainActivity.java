package com.example.hastakalashop;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.PercentFormatter;

import org.json.JSONObject;

import java.util.*;

public class MainActivity extends AppCompatActivity {

    Spinner productSpinner, colorSpinner;
    Button saveBtn;
    TextView totalSalesTxt, totalRevenueTxt, topItemTxt;
    PieChart pieChart;
    ListView salesListView;

    ArrayList<String> salesList;
    ArrayAdapter<String> adapter;

    Map<String, Integer> salesMap = new LinkedHashMap<>();

    int totalSales = 0;
    int totalRevenue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ✅ TITLE FIX
        setTitle("HastaKala Shop");

        productSpinner = findViewById(R.id.productSpinner);
        colorSpinner = findViewById(R.id.colorSpinner);
        saveBtn = findViewById(R.id.saveBtn);
        totalSalesTxt = findViewById(R.id.totalSalesTxt);
        totalRevenueTxt = findViewById(R.id.totalRevenueTxt);
        topItemTxt = findViewById(R.id.topItemTxt);
        pieChart = findViewById(R.id.salesPieChart);
        salesListView = findViewById(R.id.salesListView);

        // Data
        String[] products = {
                "Handbag", "Necklace", "Earrings",
                "Bracelet", "Wooden Toy", "Painting"
        };

        String[] colors = {
                "Red", "Blue", "Green",
                "Yellow", "Black", "White"
        };

        productSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, products));

        colorSpinner.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, colors));

        // List
        salesList = new ArrayList<>();
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, salesList);
        salesListView.setAdapter(adapter);

        salesListView.setLongClickable(true);

        // Pie Chart
        pieChart.setUsePercentValues(true);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleRadius(60f);
        pieChart.setTransparentCircleRadius(65f);
        pieChart.setCenterText("Sales Analytics");
        pieChart.setCenterTextSize(18f);
        pieChart.getDescription().setEnabled(false);
        pieChart.animateY(1000);

        // Save Button
        saveBtn.setOnClickListener(v -> {

            String product = productSpinner.getSelectedItem().toString();
            String color = colorSpinner.getSelectedItem().toString();

            String key = product + " (" + color + ")";

            salesList.add(key);
            adapter.notifyDataSetChanged();

            totalSales++;
            totalRevenue += 100;

            salesMap.put(key, salesMap.getOrDefault(key, 0) + 1);

            totalSalesTxt.setText("Total Sales: " + totalSales);
            totalRevenueTxt.setText("Revenue: ₹" + totalRevenue);

            updateTopItem();
            updatePieChart();
            saveData();

            Toast.makeText(this, "Sale Added", Toast.LENGTH_SHORT).show();
        });

        // DELETE FEATURE
        salesListView.setOnItemLongClickListener((parent, view, position, id) -> {

            new AlertDialog.Builder(this)
                    .setTitle("Delete Item")
                    .setMessage("Are you sure you want to delete this entry?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        String item = salesList.get(position);

                        salesList.remove(position);

                        if (salesMap.containsKey(item)) {
                            int count = salesMap.get(item);
                            if (count <= 1) salesMap.remove(item);
                            else salesMap.put(item, count - 1);
                        }

                        totalSales--;
                        totalRevenue -= 100;

                        if (totalSales < 0) totalSales = 0;
                        if (totalRevenue < 0) totalRevenue = 0;

                        totalSalesTxt.setText("Total Sales: " + totalSales);
                        totalRevenueTxt.setText("Revenue: ₹" + totalRevenue);

                        adapter.notifyDataSetChanged();
                        updatePieChart();
                        updateTopItem();
                        saveData();

                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true;
        });

        loadData();
    }

    private void updateTopItem() {
        String topItem = "";
        int max = 0;

        for (Map.Entry<String, Integer> entry : salesMap.entrySet()) {
            if (entry.getValue() > max) {
                max = entry.getValue();
                topItem = entry.getKey();
            }
        }

        topItemTxt.setText("Top Item: " + topItem);
    }

    private void updatePieChart() {
        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();

        for (Map.Entry<String, Integer> entry : salesMap.entrySet()) {
            String label = entry.getKey();
            int count = entry.getValue();

            entries.add(new PieEntry(count, label));

            if (label.contains("Red")) colors.add(Color.RED);
            else if (label.contains("Blue")) colors.add(Color.BLUE);
            else if (label.contains("Green")) colors.add(Color.GREEN);
            else if (label.contains("Yellow")) colors.add(Color.YELLOW);
            else if (label.contains("Black")) colors.add(Color.BLACK);
            else if (label.contains("White")) colors.add(Color.LTGRAY);
            else colors.add(Color.GRAY);
        }

        PieDataSet dataSet = new PieDataSet(entries, "Sales");
        dataSet.setColors(colors);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(pieChart));
        data.setValueTextColor(Color.WHITE);
        data.setValueTextSize(12f);

        pieChart.setData(data);
        pieChart.invalidate();
    }

    private void saveData() {
        SharedPreferences prefs = getSharedPreferences("salesData", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putInt("totalSales", totalSales);
        editor.putInt("totalRevenue", totalRevenue);
        editor.putString("salesList", String.join(",", salesList));

        JSONObject json = new JSONObject(salesMap);
        editor.putString("salesMap", json.toString());

        editor.apply();
    }

    private void loadData() {
        SharedPreferences prefs = getSharedPreferences("salesData", MODE_PRIVATE);

        totalSales = prefs.getInt("totalSales", 0);
        totalRevenue = prefs.getInt("totalRevenue", 0);

        totalSalesTxt.setText("Total Sales: " + totalSales);
        totalRevenueTxt.setText("Revenue: ₹" + totalRevenue);

        String listData = prefs.getString("salesList", "");
        if (!listData.isEmpty()) {
            salesList.addAll(Arrays.asList(listData.split(",")));
        }

        String mapData = prefs.getString("salesMap", "");
        if (!mapData.isEmpty()) {
            try {
                JSONObject json = new JSONObject(mapData);
                Iterator<String> keys = json.keys();

                while (keys.hasNext()) {
                    String key = keys.next();
                    salesMap.put(key, json.getInt(key));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        adapter.notifyDataSetChanged();
        updatePieChart();
        updateTopItem();
    }
}