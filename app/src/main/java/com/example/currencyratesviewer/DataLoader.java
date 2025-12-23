package com.example.currencyratesviewer;

import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class DataLoader {
    private static final String TAG = "DataLoader";
    private static final String ECB_URL = "https://www.ecb.europa.eu/stats/eurofxref/eurofxref-daily.xml";

    public interface DataCallback {
        void onDataLoaded(String result);
        void onError(String error);
    }

    public void loadCurrencyData(DataCallback callback) {
        Log.i(TAG, "loadCurrencyData called");

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            HttpURLConnection urlConnection = null;
            try {
                URL url = new URL(ECB_URL);
                urlConnection = (HttpURLConnection) url.openConnection();
                BufferedReader in = new BufferedReader(new InputStreamReader(urlConnection.getInputStream()));

                StringBuilder content = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    content.append(inputLine);
                }
                in.close();

                Log.i(TAG, "Data download successful");
                callback.onDataLoaded(content.toString());

            } catch (Exception e) {
                Log.e(TAG, "Error downloading data: " + e.getMessage());
                callback.onError(e.getMessage());
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        });
    }
}