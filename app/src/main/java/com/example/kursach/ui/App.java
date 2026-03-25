package com.example.kursach;

import android.app.Application;
import android.content.res.Resources;
import androidx.room.Room;
import com.example.kursach.data.AppDatabase;
import com.example.kursach.data.Medicine;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        AppDatabase db = AppDatabase.getInstance(this);
        new Thread(() -> {
            if (db.medicineDao().getAll().isEmpty()) {
                try {
                    InputStream is = getResources().openRawResource(R.raw.medicines);
                    byte[] buffer = new byte[is.available()];
                    is.read(buffer);
                    is.close();
                    String json = new String(buffer, StandardCharsets.UTF_8);
                    JSONArray arr = new JSONArray(json);
                    for (int i = 0; i < arr.length(); i++) {
                        JSONObject obj = arr.getJSONObject(i);
                        String imageResName = obj.optString("imageResName", "");
                        Medicine med = new Medicine(
                            obj.getString("name"),
                            obj.optString("category"),
                            obj.optString("description"),
                            obj.optString("composition"),
                            obj.optString("form"),
                            obj.optString("indications"),
                            obj.optString("contraindications"),
                            obj.optString("dosage"),
                            obj.optString("sideEffects"),
                            obj.optString("price"),
                            obj.optString("storage"),
                            imageResName
                        );
                        db.medicineDao().insert(med);
                    }
                } catch (Exception ignored) {}
            }
        }).start();
    }
}
