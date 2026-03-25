package com.example.kursach.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.kursach.R;
import com.example.kursach.data.Medicine;
import java.util.List;

public class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.MedicineViewHolder> {
    private final List<Medicine> medicines;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Medicine medicine);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public MedicineAdapter(List<Medicine> medicines) {
        this.medicines = medicines;
        android.util.Log.d("MedicineAdapter", "Adapter created, medicines.size=" + (medicines == null ? "null" : medicines.size()));
    }

    @NonNull
    @Override
    public MedicineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        android.util.Log.d("MedicineAdapter", "onCreateViewHolder called");
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_medicine_tile, parent, false);
        return new MedicineViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicineViewHolder holder, int position) {
        Medicine medicine = medicines.get(position);
        android.util.Log.d("MedicineAdapter", "onBindViewHolder position=" + position + ", name=" + medicine.name);
        holder.nameTextView.setText(medicine.name);
        holder.categoryTextView.setText(medicine.category);

        // Картинка: если imageResName есть и ресурс существует — показываем, иначе заглушка
        if (medicine.imageResName != null && !medicine.imageResName.isEmpty()) {
            if (medicine.imageResName.startsWith("uri:")) {
                try {
                    android.net.Uri uri = android.net.Uri.parse(medicine.imageResName.substring(4));
                    holder.imageView.setImageURI(uri);
                } catch (Exception e) {
                    holder.imageView.setImageResource(R.drawable.ic_launcher_background);
                }
            } else {
                int resId = holder.imageView.getContext().getResources().getIdentifier(medicine.imageResName, "drawable", holder.imageView.getContext().getPackageName());
                if (resId != 0) holder.imageView.setImageResource(resId);
                else holder.imageView.setImageResource(R.drawable.ic_launcher_background);
            }
        } else {
            holder.imageView.setImageResource(R.drawable.ic_launcher_background);
        }
        holder.imageView.setScaleType(android.widget.ImageView.ScaleType.CENTER_CROP);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(medicine);
        });
    }

    @Override
    public int getItemCount() {
        int size = medicines == null ? 0 : medicines.size();
        android.util.Log.d("MedicineAdapter", "getItemCount: " + size);
        return size;
    }

    static class MedicineViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, categoryTextView;
        android.widget.ImageView imageView;
        MedicineViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.textName);
            categoryTextView = itemView.findViewById(R.id.textCategory);
            imageView = itemView.findViewById(R.id.imageMedicine);
        }
    }
}
