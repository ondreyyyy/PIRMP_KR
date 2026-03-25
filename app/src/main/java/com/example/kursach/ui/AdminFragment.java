package com.example.kursach.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.kursach.R;

public class AdminFragment extends Fragment {
    private androidx.recyclerview.widget.RecyclerView recyclerView;
    private MedicineAdapter adapter;
    private java.util.List<com.example.kursach.data.Medicine> medicines = new java.util.ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin, container, false);
        Button btnAdd = view.findViewById(R.id.btnAddMedicine);
        Button btnImport = view.findViewById(R.id.btnImportMedicines);
        Button btnBack = view.findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            // Сбросить статус администратора и вернуться на экран авторизации
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).setAdminMode(false);
                ((MainActivity) getActivity()).openFragment(new LoginFragment());
            }
        });
        recyclerView = view.findViewById(R.id.recyclerViewAdmin);
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        adapter = new MedicineAdapter(medicines);
        recyclerView.setAdapter(adapter);
        adapter.setOnItemClickListener(medicine -> {
            if (getActivity() instanceof MainActivity) {
                AddEditMedicineFragment fragment = new AddEditMedicineFragment();
                Bundle args = new Bundle();
                args.putInt("medicine_id", medicine.id);
                fragment.setArguments(args);
                ((MainActivity) getActivity()).openFragment(fragment);
            }
        });
        btnAdd.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openFragment(new AddEditMedicineFragment());
            }
        });

        btnImport.setOnClickListener(v -> {
            // Запуск выбора файла для импорта
            importMedicinesFromFile();
        });
        loadMedicines();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadMedicines();
    }

    private void loadMedicines() {
        new Thread(() -> {
            java.util.List<com.example.kursach.data.Medicine> list = com.example.kursach.data.AppDatabase.getInstance(requireContext()).medicineDao().getAll();
            requireActivity().runOnUiThread(() -> {
                medicines.clear();
                medicines.addAll(list);
                adapter.notifyDataSetChanged();
            });
        }).start();
    }
    // Запуск выбора файла для импорта лекарств
    private void importMedicinesFromFile() {
        android.content.Intent intent = new android.content.Intent(android.content.Intent.ACTION_GET_CONTENT);
        intent.setType("application/json");
        intent.addCategory(android.content.Intent.CATEGORY_OPENABLE);
        startActivityForResult(android.content.Intent.createChooser(intent, "Выберите JSON-файл"), 101);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 101 && resultCode == android.app.Activity.RESULT_OK && data != null && data.getData() != null) {
            android.net.Uri uri = data.getData();
            importMedicinesFromUri(uri);
        }
    }

    // Чтение и импорт лекарств из выбранного файла
    private void importMedicinesFromUri(android.net.Uri uri) {
        new Thread(() -> {
            try {
                java.io.InputStream is = requireContext().getContentResolver().openInputStream(uri);
                java.util.Scanner s = new java.util.Scanner(is).useDelimiter("\\A");
                String json = s.hasNext() ? s.next() : "";
                is.close();
                // Парсим JSON-массив
                org.json.JSONArray arr = new org.json.JSONArray(json);
                java.util.List<com.example.kursach.data.Medicine> imported = new java.util.ArrayList<>();
                int skipped = 0;
                com.example.kursach.data.AppDatabase db = com.example.kursach.data.AppDatabase.getInstance(requireContext());
                java.util.List<String> existingNames = new java.util.ArrayList<>();
                for (com.example.kursach.data.Medicine m : db.medicineDao().getAll()) {
                    existingNames.add(m.name.trim().toLowerCase());
                }
                for (int i = 0; i < arr.length(); i++) {
                    org.json.JSONObject obj = arr.getJSONObject(i);
                    String name = obj.optString("name", "").trim();
                    if (name.isEmpty() || existingNames.contains(name.toLowerCase())) {
                        skipped++;
                        continue;
                    }
                    String category = obj.optString("category", "");
                    String description = obj.optString("description", "");
                    String composition = obj.optString("composition", "");
                    String form = obj.optString("form", "");
                    String indications = obj.optString("indications", "");
                    String contraindications = obj.optString("contraindications", "");
                    String dosage = obj.optString("dosage", "");
                    String sideEffects = obj.optString("sideEffects", "");
                    String price = obj.optString("price", "");
                    String storage = obj.optString("storage", "");
                    String imageResName = obj.optString("imageResName", "");
                    com.example.kursach.data.Medicine med = new com.example.kursach.data.Medicine(
                        name, category, description, composition, form, indications, contraindications, dosage, sideEffects, price, storage, imageResName
                    );
                    imported.add(med);
                }
                db.medicineDao().insertAll(imported);
                final int skippedCount = skipped;
                requireActivity().runOnUiThread(() -> {
                    loadMedicines();
                    android.widget.Toast.makeText(requireContext(), "Импортировано: " + imported.size() + ", пропущено: " + skippedCount, android.widget.Toast.LENGTH_LONG).show();
                });
            } catch (Exception e) {
                requireActivity().runOnUiThread(() -> android.widget.Toast.makeText(requireContext(), "Ошибка импорта: " + e.getMessage(), android.widget.Toast.LENGTH_LONG).show());
            }
        }).start();
    }
}
