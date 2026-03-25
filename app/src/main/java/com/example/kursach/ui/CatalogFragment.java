package com.example.kursach.ui;

import android.util.Log;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kursach.R;
import com.example.kursach.data.AppDatabase;
import com.example.kursach.data.Medicine;
import java.util.List;

public class CatalogFragment extends Fragment {
    private RecyclerView recyclerView;
    private MedicineAdapter adapter;
    private android.widget.EditText editTextSearch;
    private android.widget.ImageButton btnShowFilters;
    private List<Medicine> allMedicines;
    private java.util.Set<String> selectedCategories = new java.util.HashSet<>();
    private Double priceFrom = null, priceTo = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d("CatalogFragment", "onCreateView: called");
        View view = inflater.inflate(R.layout.fragment_catalog, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        android.util.Log.d("CatalogFragment", "setLayoutManager: GridLayoutManager(2)");
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(getContext(), 2));
        editTextSearch = view.findViewById(R.id.editTextSearch);
        btnShowFilters = view.findViewById(R.id.btnShowFilters);
        android.util.Log.d("CatalogFragment", "onCreateView: call loadMedicines");
        loadMedicines(view);
        setupSearchAndFilters();
        setupFilterButton();
        return view;
    }

    private void loadMedicines(View view) {
        android.util.Log.d("CatalogFragment", "loadMedicines: start");
		Log.d("CatalogFragment", "loadMedicines: start");
        new Thread(() -> {
            android.util.Log.d("CatalogFragment", "loadMedicines: DB thread start");
            List<Medicine> medicines = AppDatabase.getInstance(requireContext()).medicineDao().getAll();
            android.util.Log.d("CatalogFragment", "loadMedicines: medicines.size=" + (medicines == null ? "null" : medicines.size()));
			Log.d("CatalogFragment", "loadMedicines: medicines.size=" + medicines.size());
            requireActivity().runOnUiThread(() -> {
                android.util.Log.d("CatalogFragment", "loadMedicines: runOnUiThread, medicines.size=" + (medicines == null ? "null" : medicines.size()));
				allMedicines = medicines;
				if (medicines.isEmpty()) {
					Log.d("CatalogFragment", "loadMedicines: medicines is empty, show stub");
					recyclerView.setVisibility(View.GONE);
					if (view.getTag() == null) {
						android.widget.TextView empty = new android.widget.TextView(getContext());
						empty.setId(View.generateViewId());
						empty.setText("Каталог пуст");
						empty.setTextSize(18);
						empty.setPadding(32, 32, 32, 32);
						empty.setGravity(android.view.Gravity.CENTER);
						((ViewGroup) view).addView(empty);
						view.setTag(empty);
					}
				} else {
					Log.d("CatalogFragment", "loadMedicines: medicines not empty, show list");
					recyclerView.setVisibility(View.VISIBLE);
					if (view.getTag() instanceof android.widget.TextView) {
						((ViewGroup) view).removeView((android.widget.TextView) view.getTag());
						view.setTag(null);
					}
                    adapter = new MedicineAdapter(medicines);
                    recyclerView.setAdapter(adapter);
                    android.util.Log.d("CatalogFragment", "adapter set, medicines.size=" + (medicines == null ? "null" : medicines.size()));
					adapter.setOnItemClickListener(medicine -> {
						if (getActivity() instanceof MainActivity) {
							((MainActivity) getActivity()).openFragment(DetailsFragment.newInstance(medicine.id));
						}
					});
				}
			});
		}).start();
    }

    private void setupSearchAndFilters() {
        if (editTextSearch != null) {
            editTextSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    filterAndSearch();
                }
                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }
    }

    private void setupFilterButton() {
        if (btnShowFilters != null) {
            btnShowFilters.setOnClickListener(v -> showFilterBottomSheet());
        }
    }

    private void showFilterBottomSheet() {
        android.view.LayoutInflater inflater = android.view.LayoutInflater.from(getContext());
        View sheetView = inflater.inflate(R.layout.filter_bottom_sheet, null);
        com.google.android.material.bottomsheet.BottomSheetDialog dialog = new com.google.android.material.bottomsheet.BottomSheetDialog(requireContext());
        dialog.setContentView(sheetView);

        com.google.android.material.chip.ChipGroup chipGroup = sheetView.findViewById(R.id.chipGroupCategories);
        android.widget.EditText editFrom = sheetView.findViewById(R.id.editPriceFrom);
        android.widget.EditText editTo = sheetView.findViewById(R.id.editPriceTo);
        android.widget.Button btnApply = sheetView.findViewById(R.id.btnApplyFilters);

        // Категории
        chipGroup.removeAllViews();
        java.util.Set<String> categories = new java.util.HashSet<>();
        if (allMedicines != null) {
            for (Medicine m : allMedicines) {
                if (m.category != null && !m.category.isEmpty()) categories.add(m.category);
            }
        }
        for (String cat : categories) {
            com.google.android.material.chip.Chip chip = new com.google.android.material.chip.Chip(getContext());
            chip.setText(cat);
            chip.setCheckable(true);
            chip.setChecked(selectedCategories.contains(cat));
            chip.setId(View.generateViewId());
            chipGroup.addView(chip);
        }

        // Цена
        editFrom.setText(priceFrom != null ? String.valueOf(priceFrom.intValue()) : "");
        editTo.setText(priceTo != null ? String.valueOf(priceTo.intValue()) : "");

        btnApply.setOnClickListener(v -> {
            // Считать выбранные категории
            selectedCategories.clear();
            for (int i = 0; i < chipGroup.getChildCount(); i++) {
                com.google.android.material.chip.Chip chip = (com.google.android.material.chip.Chip) chipGroup.getChildAt(i);
                if (chip.isChecked()) selectedCategories.add(chip.getText().toString());
            }
            // Считать цену
            try {
                priceFrom = editFrom.getText().toString().isEmpty() ? null : Double.valueOf(editFrom.getText().toString());
            } catch (Exception e) { priceFrom = null; }
            try {
                priceTo = editTo.getText().toString().isEmpty() ? null : Double.valueOf(editTo.getText().toString());
            } catch (Exception e) { priceTo = null; }
            dialog.dismiss();
            filterAndSearch();
        });

        dialog.show();
    }


    private void filterAndSearch() {
        if (allMedicines == null || recyclerView == null) return;
        String query = editTextSearch != null ? editTextSearch.getText().toString().trim().toLowerCase() : "";
        java.util.List<Medicine> filtered = new java.util.ArrayList<>();
        for (Medicine m : allMedicines) {
            boolean matchesQuery = m.name.toLowerCase().contains(query);
            boolean matchesCategory = selectedCategories.isEmpty() || (m.category != null && selectedCategories.contains(m.category));
            boolean matchesPrice = true;
            try {
                double price = m.price != null && !m.price.isEmpty() ? Double.parseDouble(m.price.replaceAll("[^0-9.]", "")) : 0;
                if (priceFrom != null && price < priceFrom) matchesPrice = false;
                if (priceTo != null && price > priceTo) matchesPrice = false;
            } catch (Exception e) {}
            if (matchesQuery && matchesCategory && matchesPrice) filtered.add(m);
        }
        adapter = new MedicineAdapter(filtered);
        recyclerView.setAdapter(adapter);
        adapter.setOnItemClickListener(medicine -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openFragment(DetailsFragment.newInstance(medicine.id));
            }
        });
    }
}
