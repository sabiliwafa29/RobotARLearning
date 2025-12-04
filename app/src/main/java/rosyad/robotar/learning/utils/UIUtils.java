package rosyad.robotar.learning.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;
import com.google.android.material.snackbar.Snackbar;

public class UIUtils {

    /**
     * Show short toast message
     */
    public static void showToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    /**
     * Show long toast message
     */
    public static void showLongToast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_LONG).show();
    }

    /**
     * Show snackbar with action
     */
    public static void showSnackbar(View view, String message,
                                    String actionText, View.OnClickListener action) {
        Snackbar snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG);
        if (actionText != null && action != null) {
            snackbar.setAction(actionText, action);
        }
        snackbar.show();
    }

    /**
     * Show simple snackbar
     */
    public static void showSnackbar(View view, String message) {
        showSnackbar(view, message, null, null);
    }

    /**
     * Show simple alert dialog
     */
    public static void showAlertDialog(Context context, String title,
                                       String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    /**
     * Show confirmation dialog
     */
    public static void showConfirmDialog(Context context, String title,
                                         String message,
                                         DialogInterface.OnClickListener onConfirm) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Ya", onConfirm)
                .setNegativeButton("Tidak", null)
                .show();
    }

    /**
     * Show permission rationale dialog
     */
    public static void showPermissionRationaleDialog(Context context,
                                                     String message,
                                                     DialogInterface.OnClickListener onAllow) {
        new AlertDialog.Builder(context)
                .setTitle("Izin Diperlukan")
                .setMessage(message)
                .setPositiveButton("Izinkan", onAllow)
                .setNegativeButton("Tidak", null)
                .setCancelable(false)
                .show();
    }

    /**
     * Hide soft keyboard
     */
    public static void hideKeyboard(Activity activity) {
        View view = activity.getCurrentFocus();
        if (view != null) {
            InputMethodManager imm = (InputMethodManager)
                    activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
    }

    /**
     * Show soft keyboard
     */
    public static void showKeyboard(Context context, View view) {
        view.requestFocus();
        InputMethodManager imm = (InputMethodManager)
                context.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
        }
    }

    /**
     * Convert dp to pixels
     */
    public static int dpToPx(Context context, int dp) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    /**
     * Convert pixels to dp
     */
    public static int pxToDp(Context context, int px) {
        float density = context.getResources().getDisplayMetrics().density;
        return Math.round(px / density);
    }

    /**
     * Get screen width in pixels
     */
    public static int getScreenWidth(Context context) {
        return context.getResources().getDisplayMetrics().widthPixels;
    }

    /**
     * Get screen height in pixels
     */
    public static int getScreenHeight(Context context) {
        return context.getResources().getDisplayMetrics().heightPixels;
    }

    /**
     * Set view visibility
     */
    public static void setVisible(View view, boolean visible) {
        if (view != null) {
            view.setVisibility(visible ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Toggle view visibility
     */
    public static void toggleVisibility(View view) {
        if (view != null) {
            view.setVisibility(view.getVisibility() == View.VISIBLE ?
                    View.GONE : View.VISIBLE);
        }
    }

    /**
     * Enable/disable view and all children
     */
    public static void setEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        if (view instanceof android.view.ViewGroup) {
            android.view.ViewGroup group = (android.view.ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                setEnabled(group.getChildAt(i), enabled);
            }
        }
    }

    /**
     * Show loading dialog
     */
    public static AlertDialog showLoadingDialog(Context context, String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setMessage(message);
        builder.setCancelable(false);
        AlertDialog dialog = builder.create();
        dialog.show();
        return dialog;
    }

    /**
     * Show error dialog with retry option
     */
    public static void showErrorDialog(Context context, String message,
                                       DialogInterface.OnClickListener onRetry) {
        new AlertDialog.Builder(context)
                .setTitle("Error")
                .setMessage(message)
                .setPositiveButton("Coba Lagi", onRetry)
                .setNegativeButton("Tutup", null)
                .show();
    }

    /**
     * Show info dialog for educational content
     */
    public static void showInfoDialog(Context context, String title,
                                      String content) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(content)
                .setPositiveButton("Mengerti", null)
                .show();
    }
}