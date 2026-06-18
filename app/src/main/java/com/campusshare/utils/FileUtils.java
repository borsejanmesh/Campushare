package com.campusshare.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.campusshare.models.DownloadedFile;

/**
 * Utility class for local file management (downloads directory).
 */
public class FileUtils {

    private static final String DOWNLOADS_DIR = "downloads";

    /**
     * Returns the app-specific downloads directory, creating it if needed.
     */
    public static File getDownloadsDir(Context context) {
        File dir = new File(context.getFilesDir(), DOWNLOADS_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        return dir;
    }

    /**
     * Returns a File object for a given filename in the downloads directory.
     */
    public static File getDownloadFile(Context context, String fileName) {
        return new File(getDownloadsDir(context), fileName);
    }

    /**
     * Returns true if a file with the given name already exists locally.
     */
    public static boolean isFileDownloaded(Context context, String fileName) {
        File f = getDownloadFile(context, fileName);
        return f.exists() && f.length() > 0;
    }

    /**
     * Saves a byte array to a file in the downloads directory.
     */
    public static boolean saveFile(Context context, String fileName, byte[] data) {
        File file = getDownloadFile(context, fileName);
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
            return true;
        } catch (IOException e) {
            Log.e("FileUtils", "Error saving file: " + e.getMessage());
            return false;
        }
    }

    /**
     * Returns a list of all downloaded PDF files with metadata parsed from filename.
     */
    public static List<DownloadedFile> getDownloadedFiles(Context context) {
        List<DownloadedFile> list = new ArrayList<>();
        File dir = getDownloadsDir(context);
        File[] files = dir.listFiles();
        if (files == null) return list;

        for (File f : files) {
            if (f.isFile() && f.getName().endsWith(".pdf")) {
                // Filename format: category__subject__title.pdf
                String name = f.getName().replace(".pdf", "");
                String[] parts = name.split("__");
                String category = parts.length > 0 ? parts[0] : "Unknown";
                String subject  = parts.length > 1 ? parts[1] : "Unknown";
                String title    = parts.length > 2 ? parts[2] : name;

                DownloadedFile df = new DownloadedFile(
                        title,
                        f.getAbsolutePath(),
                        category,
                        subject,
                        f.length()
                );
                df.setDownloadedAt(f.lastModified());
                list.add(df);
            }
        }

        // Sort by most recently downloaded first
        list.sort((a, b) -> Long.compare(b.getDownloadedAt(), a.getDownloadedAt()));
        return list;
    }

    /**
     * Deletes a downloaded file by its path.
     * Returns true if deletion was successful.
     */
    public static boolean deleteFile(String filePath) {
        File f = new File(filePath);
        return f.exists() && f.delete();
    }

    /**
     * Opens a PDF file using the system PDF viewer via FileProvider.
     */
    public static void openPdf(Context context, String filePath) {
        File pdfFile = new File(filePath);
        if (!pdfFile.exists()) {
            Log.e("FileUtils", "File does not exist: " + filePath);
            return;
        }

        Uri uri = FileProvider.getUriForFile(
                context,
                context.getPackageName() + ".provider",
                pdfFile
        );

        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/pdf");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        context.startActivity(Intent.createChooser(intent, "Open PDF with"));
    }

    /**
     * Generates a safe local filename from material metadata.
     * Format: category__subject__title.pdf
     */
    public static String generateFileName(String category, String subject, String title) {
        // Sanitize each component
        String cat  = sanitize(category);
        String sub  = sanitize(subject);
        String ttl  = sanitize(title);
        return cat + "__" + sub + "__" + ttl + ".pdf";
    }

    /**
     * Removes characters not safe for filenames.
     */
    private static String sanitize(String input) {
        if (input == null) return "unknown";
        return input.replaceAll("[^a-zA-Z0-9._\\-]", "_").trim();
    }
}