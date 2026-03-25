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
import com.example.kursach.data.Medicine;
import java.util.List;

public class FavoritesFragment extends Fragment {
    private RecyclerView recyclerView;
    private MedicineAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Log.d("FavoritesFragment", "onCreateView: called");
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);
        recyclerView = view.findViewById(R.id.recyclerViewFavorites);
        android.util.Log.d("FavoritesFragment", "setLayoutManager: GridLayoutManager(2)");
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(getContext(), 2));
        android.util.Log.d("FavoritesFragment", "onCreateView: call loadFavorites");
        loadFavorites(view);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getView() != null) {
            loadFavorites(getView());
        }
    }

    private void loadFavorites(View view) {
        android.util.Log.d("FavoritesFragment", "loadFavorites: start");
        new Thread(() -> {
            android.util.Log.d("FavoritesFragment", "loadFavorites: DB thread start");
            List<com.example.kursach.data.Favorite> favoriteEntities = com.example.kursach.data.AppDatabase.getInstance(requireContext()).favoriteDao().getAll();
            android.util.Log.d("FavoritesFragment", "loadFavorites: favoriteEntities.size=" + (favoriteEntities == null ? "null" : favoriteEntities.size()));
            List<Medicine> favorites = new java.util.ArrayList<>();
            com.example.kursach.data.MedicineDao medicineDao = com.example.kursach.data.AppDatabase.getInstance(requireContext()).medicineDao();
            for (com.example.kursach.data.Favorite fav : favoriteEntities) {
                Medicine med = medicineDao.getById(fav.medicineId);
                if (med != null) favorites.add(med);
            }
            android.util.Log.d("FavoritesFragment", "loadFavorites: favorites.size=" + favorites.size());
            requireActivity().runOnUiThread(() -> {
                android.util.Log.d("FavoritesFragment", "loadFavorites: runOnUiThread, favorites.size=" + favorites.size());
                Log.d("FavoritesFragment", "loadFavorites: favorites.size=" + favorites.size());
                if (favorites.isEmpty()) {
                    Log.d("FavoritesFragment", "loadFavorites: empty, show stub");
                    recyclerView.setVisibility(View.GONE);
                    if (view.getTag() == null) {
                        android.widget.TextView empty = new android.widget.TextView(getContext());
                        empty.setId(View.generateViewId());
                        empty.setText("Избранное пусто");
                        empty.setTextSize(18);
                        empty.setPadding(32, 32, 32, 32);
                        empty.setGravity(android.view.Gravity.CENTER);
                        ((ViewGroup) view).addView(empty);
                        view.setTag(empty);
                    }
                } else {
                    Log.d("FavoritesFragment", "loadFavorites: not empty, show list");
                    recyclerView.setVisibility(View.VISIBLE);
                    if (view.getTag() instanceof android.widget.TextView) {
                        ((ViewGroup) view).removeView((android.widget.TextView) view.getTag());
                        view.setTag(null);
                    }
                    adapter = new MedicineAdapter(favorites);
                    adapter.setOnItemClickListener(medicine -> {
                        if (getActivity() instanceof MainActivity) {
                            ((MainActivity) getActivity()).openFragment(DetailsFragment.newInstance(medicine.id));
                        }
                    });
                    recyclerView.setAdapter(adapter);
                    android.util.Log.d("FavoritesFragment", "adapter set, favorites.size=" + favorites.size());
                }
            });
        }).start();
    }
}
