package com.example.kursach.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Button;
import com.example.kursach.data.Favorite;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.kursach.R;
import com.example.kursach.data.AppDatabase;
import com.example.kursach.data.Medicine;

public class DetailsFragment extends Fragment {
    private static final String ARG_MEDICINE_ID = "medicine_id";
    private int medicineId;

    public static DetailsFragment newInstance(int medicineId) {
        DetailsFragment fragment = new DetailsFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_MEDICINE_ID, medicineId);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_details_new, container, false);
        Button btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openFragment(new CatalogFragment());
            }
        });
        if (getArguments() != null) {
            medicineId = getArguments().getInt(ARG_MEDICINE_ID);
            loadMedicine(view);
        }
        return view;
    }

    private void loadMedicine(View view) {
        new Thread(() -> {
            Medicine medicine = AppDatabase.getInstance(requireContext()).medicineDao().getById(medicineId);
            boolean isFavorite = AppDatabase.getInstance(requireContext()).favoriteDao().getByMedicineId(medicineId) != null;
            requireActivity().runOnUiThread(() -> {
                ((TextView) view.findViewById(R.id.textName)).setText(medicine.name);
                ((TextView) view.findViewById(R.id.textCategory)).setText(medicine.category);
                ((TextView) view.findViewById(R.id.textComposition)).setText(medicine.composition);
                ((TextView) view.findViewById(R.id.textForm)).setText(medicine.form);
                ((TextView) view.findViewById(R.id.textDescription)).setText(medicine.description);
                ((TextView) view.findViewById(R.id.textIndications)).setText(medicine.indications);
                ((TextView) view.findViewById(R.id.textContraindications)).setText(medicine.contraindications);
                ((TextView) view.findViewById(R.id.textDosage)).setText(medicine.dosage);
                ((TextView) view.findViewById(R.id.textSideEffects)).setText(medicine.sideEffects);
                ((TextView) view.findViewById(R.id.textPrice)).setText(medicine.price);
                ((TextView) view.findViewById(R.id.textStorage)).setText(medicine.storage);

                // Картинка препарата
                android.widget.ImageView imageView = view.findViewById(R.id.imageMedicine);
                if (medicine.imageResName != null && !medicine.imageResName.isEmpty()) {
                    if (medicine.imageResName.startsWith("uri:")) {
                        try {
                            android.net.Uri uri = android.net.Uri.parse(medicine.imageResName.substring(4));
                            imageView.setImageURI(uri);
                        } catch (Exception e) {
                            imageView.setImageResource(R.drawable.ic_launcher_background);
                        }
                    } else {
                        int resId = imageView.getContext().getResources().getIdentifier(medicine.imageResName, "drawable", imageView.getContext().getPackageName());
                        if (resId != 0) imageView.setImageResource(resId);
                        else imageView.setImageResource(R.drawable.ic_launcher_background);
                    }
                } else {
                    imageView.setImageResource(R.drawable.ic_launcher_background);
                }
                imageView.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);

                Button btnFavorite = view.findViewById(R.id.btnFavorite);
                btnFavorite.setText(isFavorite ? "Убрать из избранного" : "Добавить в избранное");
                btnFavorite.setOnClickListener(v -> {
                    new Thread(() -> {
                        if (AppDatabase.getInstance(requireContext()).favoriteDao().getByMedicineId(medicineId) == null) {
                            AppDatabase.getInstance(requireContext()).favoriteDao().insert(new Favorite(medicineId));
                        } else {
                            Favorite fav = AppDatabase.getInstance(requireContext()).favoriteDao().getByMedicineId(medicineId);
                            AppDatabase.getInstance(requireContext()).favoriteDao().delete(fav);
                        }
                        requireActivity().runOnUiThread(() -> loadMedicine(view));
                    }).start();
                });
            });
        }).start();
    }
}
