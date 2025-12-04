package rosyad.robotar.learning.utils;

import android.util.Log;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Logger {
    private static final String TAG_PREFIX = "RobotAR_";
    private static boolean DEBUG_MODE = true; // Set to false for production

    /**
     * Enable or disable debug logging
     */
    public static void setDebugMode(boolean enabled) {
        DEBUG_MODE = enabled;
    }

    /**
     * Log debug message
     */
    public static void d(String tag, String message) {
        if (DEBUG_MODE) {
            Log.d(TAG_PREFIX + tag, formatMessage(message));
        }
    }

    /**
     * Log info message
     */
    public static void i(String tag, String message) {
        Log.i(TAG_PREFIX + tag, formatMessage(message));
    }

    /**
     * Log warning message
     */
    public static void w(String tag, String message) {
        Log.w(TAG_PREFIX + tag, formatMessage(message));
    }

    /**
     * Log error message
     */
    public static void e(String tag, String message) {
        Log.e(TAG_PREFIX + tag, formatMessage(message));
    }

    /**
     * Log error with exception
     */
    public static void e(String tag, String message, Throwable throwable) {
        Log.e(TAG_PREFIX + tag, formatMessage(message), throwable);
    }

    /**
     * Log verbose message (only in debug mode)
     */
    public static void v(String tag, String message) {
        if (DEBUG_MODE) {
            Log.v(TAG_PREFIX + tag, formatMessage(message));
        }
    }

    /**
     * Format message with timestamp
     */
    private static String formatMessage(String message) {
        if (!DEBUG_MODE) {
            return message;
        }

        String timestamp = new SimpleDateFormat("HH:mm:ss.SSS",
                Locale.getDefault()).format(new Date());
        return String.format("[%s] %s", timestamp, message);
    }

    /**
     * Log performance metric
     */
    public static void logPerformance(String tag, String operation, long durationMs) {
        if (DEBUG_MODE) {
            i(tag, String.format("Performance: %s took %d ms", operation, durationMs));
        }
    }

    /**
     * Log method entry (for debugging)
     */
    public static void logMethodEntry(String tag, String methodName) {
        if (DEBUG_MODE) {
            v(tag, "→ Entering: " + methodName);
        }
    }

    /**
     * Log method exit (for debugging)
     */
    public static void logMethodExit(String tag, String methodName) {
        if (DEBUG_MODE) {
            v(tag, "← Exiting: " + methodName);
        }
    }
}