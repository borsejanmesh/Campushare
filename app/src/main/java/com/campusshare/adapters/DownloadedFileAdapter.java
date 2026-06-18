package com.campusshare.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.campusshare.R;
import com.campusshare.models.DownloadedFile;
import com.campusshare.utils.AcademicData;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for the My Downloads screen.
 * Shows locally saved PDFs with Open/Delete actions.
 */
public class DownloadedFileAdapter extends RecyclerView.Adapter<DownloadedFileAdapter.ViewHolder> {

    public interface OnOpenListener  { void onOpen(DownloadedFile file); }
    public interface OnDeleteListener { void onDelete(DownloadedFile file, int position); }

    private final Context context;
    private final List<DownloadedFile> files;
    private final OnOpenListener  openListener;
    private final OnDeleteListener deleteListener;

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    public DownloadedFileAdapter(Context context, List<DownloadedFile> files,
                                  OnOpenListener openListener,
                                  OnDeleteListener deleteListener) {
        this.context        = context;
        this.files          = files;
        this.openListener   = openListener;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_downloaded_file, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DownloadedFile file = files.get(position);

        holder.tvFileName.setText(file.getFileName());
        holder.tvSubject.setText(file.getSubject());
        holder.tvSize.setText(file.getFormattedSize());

        // Category chip
        holder.chipCategory.setText(file.getCategory());
        holder.chipCategory.setChipBackgroundColor(
                android.content.res.ColorStateList.valueOf(
                        AcademicData.getCategoryColor(file.getCategory())));

        // Downloaded date
        String date = DATE_FORMAT.format(new Date(file.getDownloadedAt()));
        holder.tvDate.setText("Downloaded: " + date);

        // Open button
        holder.btnOpen.setOnClickListener(v -> openListener.onOpen(file));

        // Delete with confirmation dialog
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle(context.getString(R.string.delete))
                    .setMessage(context.getString(R.string.delete_confirm))
                    .setPositiveButton(context.getString(R.string.yes), (dialog, which) -> {
                        int pos = holder.getAdapterPosition();
                        if (pos != RecyclerView.NO_ID) {
                            deleteListener.onDelete(file, pos);
                        }
                    })
                    .setNegativeButton(context.getString(R.string.cancel), null)
                    .show();
        });
    }

    /**
     * Removes an item at the given position and notifies the adapter.
     */
    public void removeItem(int position) {
        if (position >= 0 && position < files.size()) {
            files.remove(position);
            notifyItemRemoved(position);
        }
    }

    @Override
    public int getItemCount() { return files.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvFileName, tvSubject, tvSize, tvDate;
        Chip chipCategory;
        MaterialButton btnOpen, btnDelete;

        ViewHolder(View view) {
            super(view);
            tvFileName   = view.findViewById(R.id.tvFileName);
            tvSubject    = view.findViewById(R.id.tvSubject);
            tvSize       = view.findViewById(R.id.tvSize);
            tvDate       = view.findViewById(R.id.tvDate);
            chipCategory = view.findViewById(R.id.chipCategory);
            btnOpen      = view.findViewById(R.id.btnOpen);
            btnDelete    = view.findViewById(R.id.btnDelete);
        }
    }
}
