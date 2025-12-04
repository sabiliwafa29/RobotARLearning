package rosyad.robotar.learning.utils;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;

public class PermissionHelper {
    private static final String TAG = "PermissionHelper";

    // Permission request codes
    public static final int REQUEST_CAMERA = 100;
    public static final int REQUEST_ALL_PERMISSIONS = 101;

    // Required permissions
    public static final String[] REQUIRED_PERMISSIONS = {
            Manifest.permission.CAMERA,
            Manifest.permission.INTERNET,
            Manifest.permission.ACCESS_NETWORK_STATE
    };

    /**
     * Check if camera permission is granted
     */
    public static boolean hasCameraPermission(Context context) {
        return ContextCompat.checkSelfPermission(context,
                Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Check if all required permissions are granted
     */
    public static boolean hasAllPermissions(Context context) {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(context, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    /**
     * Get list of permissions that are not granted
     */
    public static String[] getMissingPermissions(Context context) {
        List<String> missingPermissions = new ArrayList<>();

        for (String permission : REQUIRED_PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(context, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add(permission);
            }
        }

        return missingPermissions.toArray(new String[0]);
    }

    /**
     * Request camera permission
     */
    public static void requestCameraPermission(Activity activity) {
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.CAMERA},
                REQUEST_CAMERA);
    }

    /**
     * Request all required permissions
     */
    public static void requestAllPermissions(Activity activity) {
        String[] missingPermissions = getMissingPermissions(activity);

        if (missingPermissions.length > 0) {
            ActivityCompat.requestPermissions(activity,
                    missingPermissions,
                    REQUEST_ALL_PERMISSIONS);
        }
    }

    /**
     * Check if permission should show rationale
     */
    public static boolean shouldShowRationale(Activity activity, String permission) {
        return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
    }

    /**
     * Check if any permission needs rationale
     */
    public static boolean shouldShowRationaleForAny(Activity activity) {
        for (String permission : REQUIRED_PERMISSIONS) {
            if (shouldShowRationale(activity, permission)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Handle permission request result
     */
    public static boolean handlePermissionResult(int requestCode,
                                                 String[] permissions,
                                                 int[] grantResults) {
        if (requestCode == REQUEST_CAMERA || requestCode == REQUEST_ALL_PERMISSIONS) {
            if (grantResults.length > 0) {
                for (int result : grantResults) {
                    if (result != PackageManager.PERMISSION_GRANTED) {
                        return false;
                    }
                }
                return true;
            }
        }
        return false;
    }

    /**
     * Check if specific permission is granted
     */
    public static boolean isPermissionGranted(Context context, String permission) {
        return ContextCompat.checkSelfPermission(context, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Get permission name in readable format
     */
    public static String getPermissionName(String permission) {
        switch (permission) {
            case Manifest.permission.CAMERA:
                return "Kamera";
            case Manifest.permission.INTERNET:
                return "Internet";
            case Manifest.permission.ACCESS_NETWORK_STATE:
                return "Status Jaringan";
            default:
                return "Unknown Permission";
        }
    }

    /**
     * Get rationale message for permissions
     */
    public static String getRationaleMessage(Context context) {
        List<String> missingPermissionNames = new ArrayList<>();

        for (String permission : getMissingPermissions(context)) {
            missingPermissionNames.add(getPermissionName(permission));
        }

        if (missingPermissionNames.isEmpty()) {
            return "";
        }

        StringBuilder message = new StringBuilder();
        message.append("Aplikasi ini membutuhkan izin:\n\n");

        for (String permName : missingPermissionNames) {
            message.append("• ").append(permName).append("\n");
        }

        message.append("\nUntuk menjalankan fitur AR dan deteksi robot.");

        return message.toString();
    }
}