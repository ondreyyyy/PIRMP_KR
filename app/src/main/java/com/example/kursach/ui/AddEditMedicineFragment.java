package com.example.kursach.ui;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.widget.ImageView;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.kursach.R;
import com.example.kursach.data.AppDatabase;
import com.example.kursach.data.Medicine;

public class AddEditMedicineFragment extends Fragment {
    private static final int REQUEST_IMAGE_PICK = 102;
    private Uri selectedImageUri = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_edit_medicine, container, false);

        Button btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).openFragment(new AdminFragment());
            }
        });

        EditText editName = view.findViewById(R.id.editName);
        EditText editCategory = view.findViewById(R.id.editCategory);
        EditText editDescription = view.findViewById(R.id.editDescription);
        EditText editComposition = view.findViewById(R.id.editComposition);
        EditText editForm = view.findViewById(R.id.editForm);
        EditText editIndications = view.findViewById(R.id.editIndications);
        EditText editContraindications = view.findViewById(R.id.editContraindications);
        EditText editDosage = view.findViewById(R.id.editDosage);
        EditText editSideEffects = view.findViewById(R.id.editSideEffects);
        EditText editPrice = view.findViewById(R.id.editPrice);
        EditText editStorage = view.findViewById(R.id.editStorage);
        ImageView imagePreview = view.findViewById(R.id.imagePreview);
        Button btnSelectImage = view.findViewById(R.id.btnSelectImage);

        // По умолчанию — заглушка
        imagePreview.setImageResource(R.drawable.ic_launcher_foreground);

        Button btnSave = view.findViewById(R.id.btnSave);
        Button btnDelete = view.findViewById(R.id.btnDelete);

        Bundle args = getArguments();
        Integer medicineId = (args != null && args.containsKey("medicine_id")) ? args.getInt("medicine_id") : null;
        final Medicine[] loadedMedicine = {null};

        if (medicineId != null) {
            // Редактирование: загрузить данные
            btnDelete.setVisibility(View.VISIBLE);
            new Thread(() -> {
                Medicine med = AppDatabase.getInstance(requireContext()).medicineDao().getById(medicineId);
                loadedMedicine[0] = med;
                requireActivity().runOnUiThread(() -> {
                    if (med != null) {
                        editName.setText(med.name);
                        editCategory.setText(med.category);
                        editDescription.setText(med.description);
                        editComposition.setText(med.composition);
                        editForm.setText(med.form);
                        editIndications.setText(med.indications);
                        editContraindications.setText(med.contraindications);
                        editDosage.setText(med.dosage);
                        editSideEffects.setText(med.sideEffects);
                        editPrice.setText(med.price);
                        editStorage.setText(med.storage);
                        // Картинка: если imageResName начинается с uri:, то это URI, иначе — drawable
                        if (med.imageResName != null && !med.imageResName.isEmpty()) {
                            if (med.imageResName.startsWith("uri:")) {
                                try {
                                    selectedImageUri = Uri.parse(med.imageResName.substring(4));
                                    imagePreview.setImageURI(selectedImageUri);
                                } catch (Exception e) {
                                    imagePreview.setImageResource(R.drawable.ic_launcher_foreground);
                                }
                            } else {
                                int resId = getResources().getIdentifier(med.imageResName, "drawable", requireContext().getPackageName());
                                if (resId != 0) imagePreview.setImageResource(resId);
                                else imagePreview.setImageResource(R.drawable.ic_launcher_foreground);
                            }
                        } else {
                            imagePreview.setImageResource(R.drawable.ic_launcher_foreground);
                        }
                    }
                });
            }).start();
        } else {
            // Добавление
            btnDelete.setVisibility(View.GONE);
        }

        btnSelectImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, "Выберите изображение"), REQUEST_IMAGE_PICK);
        });

        btnSave.setOnClickListener(v -> {
            if (TextUtils.isEmpty(editName.getText())) {
                Toast.makeText(getContext(), "Введите название", Toast.LENGTH_SHORT).show();
                return;
            }
            String imageResName;
            if (selectedImageUri != null) {
                imageResName = "uri:" + selectedImageUri.toString();
            } else {
                imageResName = "";
            }
            Medicine medicine = new Medicine(
                    editName.getText().toString(),
                    editCategory.getText().toString(),
                    editDescription.getText().toString(),
                    editComposition.getText().toString(),
                    editForm.getText().toString(),
                    editIndications.getText().toString(),
                    editContraindications.getText().toString(),
                    editDosage.getText().toString(),
                    editSideEffects.getText().toString(),
                    editPrice.getText().toString(),
                    editStorage.getText().toString(),
                    imageResName
            );

            new Thread(() -> {
                if (medicineId != null) {
                    // update
                    medicine.id = medicineId;
                    AppDatabase.getInstance(requireContext()).medicineDao().update(medicine);
                } else {
                    // insert
                    AppDatabase.getInstance(requireContext()).medicineDao().insert(medicine);
                }
                requireActivity().runOnUiThread(() -> {
                    Toast.makeText(getContext(), medicineId != null ? "Изменения сохранены" : "Лекарство добавлено", Toast.LENGTH_SHORT).show();
                    requireActivity().onBackPressed();
                });
            }).start();
        });

        btnDelete.setOnClickListener(v -> {
            if (medicineId != null) {
                new Thread(() -> {
                    Medicine med = loadedMedicine[0];
                    if (med == null) med = AppDatabase.getInstance(requireContext()).medicineDao().getById(medicineId);
                    if (med != null) {
                        AppDatabase.getInstance(requireContext()).medicineDao().delete(med);
                        requireActivity().runOnUiThread(() -> {
                            Toast.makeText(getContext(), "Лекарство удалено", Toast.LENGTH_SHORT).show();
                            requireActivity().onBackPressed();
                        });
                    }
                }).start();
            }
        });

        return view;
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_PICK && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();
            try {
                if (getView() != null) {
                    ImageView imagePreview = getView().findViewById(R.id.imagePreview);
                    imagePreview.setImageURI(selectedImageUri);
                }
            } catch (Exception e) {
                Toast.makeText(getContext(), "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
            }
        }
    }
}