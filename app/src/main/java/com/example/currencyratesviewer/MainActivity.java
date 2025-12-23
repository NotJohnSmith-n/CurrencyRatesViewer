package com.example.currencyratesviewer;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    private ListView listViewCurrencies;
    private EditText etFilter;
    private Button btnFilter;

    private List<Currency> allCurrencies = new ArrayList<>();
    private ArrayAdapter<String> listAdapter;
    private ArrayList<String> displayList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.i(TAG, "onCreate called");

        initializeViews();
        setupListeners();
        loadData();
    }

    private void initializeViews() {
        Log.i(TAG, "initializeViews called");
        listViewCurrencies = findViewById(R.id.listViewCurrencies);
        etFilter = findViewById(R.id.etFilter);
        btnFilter = findViewById(R.id.btnFilter);

        listAdapter = new ArrayAdapter<>(this, R.layout.list_item_currency, displayList);
        listViewCurrencies.setAdapter(listAdapter);
    }

    private void setupListeners() {
        Log.i(TAG, "setupListeners called");

        btnFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.i(TAG, "Filter button clicked");
                String query = etFilter.getText().toString().trim().toUpperCase();
                filterData(query);
            }
        });

        etFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.i(TAG, "Text changed, auto-filtering for: " + s);
                filterData(s.toString().toUpperCase());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadData() {
        Log.i(TAG, "loadData called");
        DataLoader dataLoader = new DataLoader();

        dataLoader.loadCurrencyData(new DataLoader.DataCallback() {
            @Override
            public void onDataLoaded(String result) {
                Log.i(TAG, "Data loaded from network");

                List<Currency> parsedList = Parser.parseXmlData(result);

                new Handler(Looper.getMainLooper()).post(() -> {
                    allCurrencies.clear();
                    allCurrencies.addAll(parsedList);
                    updateDisplayList(allCurrencies);
                    Log.i(TAG, "UI updated with new data");
                });
            }

            @Override
            public void onError(String error) {
                Log.e(TAG, "Error occurred: " + error);
                new Handler(Looper.getMainLooper()).post(() ->
                        Toast.makeText(MainActivity.this, "Error: " + error, Toast.LENGTH_SHORT).show()
                );
            }
        });
    }

    private void filterData(String query) {
        Log.i(TAG, "filterData called with query: " + query);
        if (query.isEmpty()) {
            updateDisplayList(allCurrencies);
            return;
        }

        List<Currency> filteredList = new ArrayList<>();
        for (Currency currency : allCurrencies) {
            if (currency.getCode().contains(query)) {
                filteredList.add(currency);
            }
        }
        updateDisplayList(filteredList);
    }

    private void updateDisplayList(List<Currency> currencies) {
        Log.i(TAG, "updateDisplayList called. Size: " + currencies.size());
        displayList.clear();
        for (Currency c : currencies) {
            displayList.add(c.toString());
        }
        listAdapter.notifyDataSetChanged();
    }
}