package com.example.vowmate;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.TimeUnit;

public class CountdownWorker extends Worker {

    public CountdownWorker(Context context, WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @Override
    public Result doWork() {
        // Get wedding date from SharedPreferences
        SharedPreferences prefs = getApplicationContext().getSharedPreferences("WeddingPrefs", Context.MODE_PRIVATE);
        String weddingDateStr = prefs.getString("wedding_date", null);

        if (weddingDateStr != null) {
            // Calculate the number of days left
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            try {
                Date weddingDate = sdf.parse(weddingDateStr);
                Date today = new Date();

                // Calculate the difference in milliseconds
                long diffInMillis = weddingDate.getTime() - today.getTime();
                long daysLeft = TimeUnit.MILLISECONDS.toDays(diffInMillis);

                // Save the updated days left into SharedPreferences
                SharedPreferences.Editor editor = prefs.edit();
                editor.putLong("days_left", daysLeft);
                editor.apply();

                Log.d("CountdownWorker", "Days left updated: " + daysLeft);

            } catch (ParseException e) {
                e.printStackTrace();
                return Result.failure();
            }
        } else {
            return Result.failure();
        }

        return Result.success();
    }
}
