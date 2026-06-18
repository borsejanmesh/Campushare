package com.campusshare.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.campusshare.R;
import com.campusshare.models.MaterialItem;
import com.campusshare.utils.AcademicData;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.ViewHolder> {

    private final Context context;
    private List<MaterialItem> materialList;
    private final OnMaterialClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public interface OnMaterialClickListener {
        void onDownloadClicked(MaterialItem material);
    }

    public MaterialAdapter(Context context, List<MaterialItem> materialList, OnMaterialClickListener listener) {
        this.context = context;
        this.materialList = materialList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_material, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MaterialItem item = materialList.get(position);
        
        holder.tvTitle.setText(item.getTitle());
        holder.tvUploader.setText("By: " + item.getUploadedBy());
        holder.tvDate.setText(dateFormat.format(new Date(item.getTimestamp())));
        
        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            holder.tvDescription.setText(item.getDescription());
            holder.tvDescription.setVisibility(View.VISIBLE);
        } else {
            holder.tvDescription.setVisibility(View.GONE);
        }

        // Category Chip
        holder.chipCategory.setText(item.getCategory());
        holder.chipCategory.setChipBackgroundColorResource(android.R.color.transparent); // Reset if needed
        holder.chipCategory.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(AcademicData.getCategoryColor(item.getCategory())));

        holder.btnDownload.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDownloadClicked(item);
            }
        });
    }

    @Override
    public int getItemCount() {
        return materialList.size();
    }

    public void updateList(List<MaterialItem> newList) {
        this.materialList = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDescription, tvUploader, tvDate;
        Chip chipCategory;
        MaterialButton btnDownload;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvUploader = itemView.findViewById(R.id.tvUploader);
            tvDate = itemView.findViewById(R.id.tvDate);
            chipCategory = itemView.findViewById(R.id.chipCategory);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}