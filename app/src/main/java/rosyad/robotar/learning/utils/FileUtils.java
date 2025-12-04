package rosyad.robotar.learning.utils;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;

public class FileUtils {
    private static final String TAG = "FileUtils";

    /**
     * Load file from assets as byte array
     */
    public static byte[] loadFileFromAssets(Context context, String fileName) {
        try {
            InputStream is = context.getAssets().open(fileName);
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            is.close();
            return buffer;
        } catch (IOException e) {
            Log.e(TAG, "Error loading file: " + fileName, e);
            return null;
        }
    }

    /**
     * Load file from assets as String
     */
    public static String loadFileAsString(Context context, String fileName) {
        try {
            InputStream is = context.getAssets().open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder builder = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                builder.append(line).append("\n");
            }

            reader.close();
            return builder.toString();
        } catch (IOException e) {
            Log.e(TAG, "Error loading file as string: " + fileName, e);
            return null;
        }
    }

    /**
     * Load TFLite model from assets
     */
    public static MappedByteBuffer loadModelFile(Context context, String modelPath) {
        try {
            AssetManager assetManager = context.getAssets();
            FileChannel fileChannel = assetManager.openFd(modelPath).createInputStream().getChannel();
            long startOffset = assetManager.openFd(modelPath).getStartOffset();
            long declaredLength = assetManager.openFd(modelPath).getDeclaredLength();
            return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        } catch (IOException e) {
            Log.e(TAG, "Error loading model file: " + modelPath, e);
            return null;
        }
    }

    /**
     * Check if file exists in assets
     */
    public static boolean assetExists(Context context, String fileName) {
        try {
            String[] files = context.getAssets().list("");
            if (files != null) {
                for (String file : files) {
                    if (file.equals(fileName)) {
                        return true;
                    }
                }
            }
        } catch (IOException e) {
            Log.e(TAG, "Error checking asset existence", e);
        }
        return false;
    }

    /**
     * Copy file from assets to internal storage
     */
    public static boolean copyAssetToInternal(Context context, String assetPath, String destPath) {
        try {
            InputStream in = context.getAssets().open(assetPath);
            File outFile = new File(context.getFilesDir(), destPath);

            // Create parent directories if needed
            File parent = outFile.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            OutputStream out = new FileOutputStream(outFile);

            byte[] buffer = new byte[1024];
            int read;
            while ((read = in.read(buffer)) != -1) {
                out.write(buffer, 0, read);
            }

            in.close();
            out.flush();
            out.close();

            return true;
        } catch (IOException e) {
            Log.e(TAG, "Error copying asset to internal storage", e);
            return false;
        }
    }

    /**
     * Save bitmap to internal storage
     */
    public static boolean saveBitmap(Context context, Bitmap bitmap, String fileName) {
        try {
            File file = new File(context.getFilesDir(), fileName);
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Error saving bitmap", e);
            return false;
        }
    }

    /**
     * Delete file from internal storage
     */
    public static boolean deleteFile(Context context, String fileName) {
        File file = new File(context.getFilesDir(), fileName);
        return file.delete();
    }

    /**
     * Get file size in bytes
     */
    public static long getFileSize(Context context, String fileName) {
        File file = new File(context.getFilesDir(), fileName);
        return file.exists() ? file.length() : 0;
    }

    /**
     * Format file size to readable format
     */
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        String pre = "KMGTPE".charAt(exp - 1) + "";
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    /**
     * Clear all files in internal storage
     */
    public static void clearInternalStorage(Context context) {
        File dir = context.getFilesDir();
        if (dir.isDirectory()) {
            String[] children = dir.list();
            if (children != null) {
                for (String child : children) {
                    new File(dir, child).delete();
                }
            }
        }
    }

    /**
     * Get internal storage path
     */
    public static String getInternalStoragePath(Context context) {
        return context.getFilesDir().getAbsolutePath();
    }

    /**
     * Create directory in internal storage
     */
    public static boolean createDirectory(Context context, String dirName) {
        File dir = new File(context.getFilesDir(), dirName);
        if (!dir.exists()) {
            return dir.mkdirs();
        }
        return true;
    }

    /**
     * List all files in a directory
     */
    public static String[] listFiles(Context context, String dirName) {
        File dir = new File(context.getFilesDir(), dirName);
        if (dir.exists() && dir.isDirectory()) {
            return dir.list();
        }
        return new String[0];
    }
}