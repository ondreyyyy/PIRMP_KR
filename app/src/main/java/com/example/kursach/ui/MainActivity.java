package com.example.kursach.ui;

import android.util.Log;
import android.os.Bundle;
import android.os.AsyncTask;
import com.example.kursach.data.AppDatabase;
import com.example.kursach.data.Medicine;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.kursach.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {
        private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Автозаполнение тестовыми лекарствами при первом запуске
        AsyncTask.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(getApplicationContext());
            if (db.medicineDao().getAll().isEmpty()) {
            db.medicineDao().insert(new Medicine(
                "Парацетамол", "Жаропонижающее", "Снижает температуру и боль", "Парацетамол 500мг", "Таблетки", "Лихорадка, боль", "Гиперчувствительность", "1 табл. 3 раза в день", "Редко: аллергия", "50", "В сухом месте", "paracetamol"
            ));
            db.medicineDao().insert(new Medicine(
                "Ибупрофен", "Противовоспалительное", "Снимает воспаление и боль", "Ибупрофен 200мг", "Таблетки", "Боль, воспаление", "Язва желудка", "1 табл. 2-3 раза в день", "ЖКТ-расстройства", "80", "В сухом месте", "ibuprofen"
            ));
            db.medicineDao().insert(new Medicine(
                "Цитрамон", "Анальгетик", "Обезболивающее средство", "Парацетамол, кофеин, аспирин", "Таблетки", "Головная боль", "Язва, беременность", "1 табл. при боли", "Тахикардия, аллергия", "60", "В сухом месте", "citramon"
            ));
            }
        });
        android.util.Log.d("MainActivity", "onCreate: VERY TOP");
        Log.d("MainActivity", "onCreate: called");
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (savedInstanceState == null) {
            Log.d("MY_DEBUG", "before fragment transaction: CatalogFragment");
            Log.d("MainActivity", "onCreate: loading CatalogFragment");
            getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new CatalogFragment())
                .commit();
        }
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment fragment = null;
            int id = item.getItemId();
            if (id == R.id.nav_catalog) {
                fragment = new CatalogFragment();
            } else if (id == R.id.nav_favorites) {
                fragment = new FavoritesFragment();
            } else if (id == R.id.nav_admin) {
                if (isAdmin) {
                    fragment = new AdminFragment();
                } else {
                    fragment = new LoginFragment();
                }
            }
            if (fragment != null) {
                Log.d("MY_DEBUG", "before fragment transaction: " + fragment.getClass().getSimpleName());
                Log.d("MainActivity", "onItemSelected: loading fragment " + fragment.getClass().getSimpleName());
                getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
                return true;
            }
            return false;
        });
    }

    // Методы для управления режимом администратора
    public void setAdminMode(boolean admin) {
        isAdmin = admin;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void openFragment(Fragment fragment) {
        Log.d("MY_DEBUG", "before fragment transaction (openFragment): " + fragment.getClass().getSimpleName());
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit();
    }
}
