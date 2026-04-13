package com.example.practicalwork4_2;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import org.json.JSONObject;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import javax.net.ssl.HttpsURLConnection;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        TextView tvStatus = findViewById(R.id.tvStatus);

        findViewById(R.id.btnSequential).setOnClickListener(v -> {
            OneTimeWorkRequest work1 = new OneTimeWorkRequest.Builder(MyWorker.class)
                    .setInputData(new Data.Builder().putString("task_name", "Задача 1").build())
                    .build();
            OneTimeWorkRequest work2 = new OneTimeWorkRequest.Builder(MyWorker.class)
                    .setInputData(new Data.Builder().putString("task_name", "Задача 2").build())
                    .build();
            OneTimeWorkRequest work3 = new OneTimeWorkRequest.Builder(MyWorker.class)
                    .setInputData(new Data.Builder().putString("task_name", "Задача 3").build())
                    .build();

            WorkManager.getInstance(getApplicationContext())
                    .beginWith(work1)
                    .then(work2)
                    .then(work3)
                    .enqueue();

            tvStatus.setText("Последовательные задачи запущены, смотри Logcat");
        });

        findViewById(R.id.btnParallel).setOnClickListener(v -> {
            OneTimeWorkRequest work1 = new OneTimeWorkRequest.Builder(MyWorker.class)
                    .setInputData(new Data.Builder().putString("task_name", "Параллельная задача 1").build())
                    .build();
            OneTimeWorkRequest work2 = new OneTimeWorkRequest.Builder(MyWorker.class)
                    .setInputData(new Data.Builder().putString("task_name", "Параллельная задача 2").build())
                    .build();

            List<OneTimeWorkRequest> list = new ArrayList<>();
            list.add(work1);
            list.add(work2);

            WorkManager.getInstance(getApplicationContext()).enqueue(list);

            tvStatus.setText("Параллельные задачи запущены, смотри Logcat");
        });

        findViewById(R.id.btnLoadImage).setOnClickListener(v -> {
            new Thread(() -> {
                try {
                    URL u = new URL("https://random.dog/woof.json");
                    HttpsURLConnection connection = (HttpsURLConnection) u.openConnection();
                    connection.connect();
                    Scanner scanner = new Scanner(connection.getInputStream());
                    String result = scanner.nextLine();
                    Log.d("RRR", "Result: " + result);

                    JSONObject json = new JSONObject(result);
                    String imageUrl = json.getString("url");
                    Log.d("RRR", "Image URL: " + imageUrl);

                    if (!imageUrl.endsWith(".jpg") && !imageUrl.endsWith(".png")) {
                        Log.d("RRR", "GIF пропущен");
                        runOnUiThread(() -> tvStatus.setText("GIF пропущен, нажми ещё раз"));
                        return;
                    }

                    URL imgUrl = new URL(imageUrl);
                    InputStream inputStream = imgUrl.openStream();
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                    runOnUiThread(() -> {
                        ImageView imageView = findViewById(R.id.imageView);
                        imageView.setImageBitmap(bitmap);
                        tvStatus.setText("Изображение загружено");
                    });

                } catch (Exception e) {
                    Log.d("RRR", "Ошибка: " + e.getMessage());
                    e.printStackTrace();
                    runOnUiThread(() -> tvStatus.setText("Ошибка: " + e.getMessage()));
                }
            }).start();
        });
    }
}