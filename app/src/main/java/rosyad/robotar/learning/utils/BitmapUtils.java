package rosyad.robotar.learning.utils;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.media.Image;
import android.util.Log;
import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;

public class BitmapUtils {
    private static final String TAG = "BitmapUtils";

    /**
     * Resize bitmap to specified dimensions
     */
    public static Bitmap resizeBitmap(Bitmap bitmap, int targetWidth, int targetHeight) {
        if (bitmap == null) return null;

        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true);
    }

    /**
     * Rotate bitmap by specified degrees
     */
    public static Bitmap rotateBitmap(Bitmap bitmap, float degrees) {
        if (bitmap == null) return null;

        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);

        return Bitmap.createBitmap(bitmap, 0, 0,
                bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    /**
     * Crop bitmap to specified rectangle
     */
    public static Bitmap cropBitmap(Bitmap bitmap, Rect rect) {
        if (bitmap == null || rect == null) return null;

        try {
            return Bitmap.createBitmap(bitmap,
                    rect.left, rect.top, rect.width(), rect.height());
        } catch (IllegalArgumentException e) {
            Log.e(TAG, "Error cropping bitmap", e);
            return bitmap;
        }
    }

    /**
     * Convert Image (from CameraX) to Bitmap
     */
    public static Bitmap imageToBitmap(Image image) {
        if (image == null) return null;

        ByteBuffer buffer = image.getPlanes()[0].getBuffer();
        byte[] bytes = new byte[buffer.remaining()];
        buffer.get(bytes);

        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    /**
     * Convert YUV Image to RGB Bitmap (for CameraX)
     */
    public static Bitmap yuv420ToBitmap(Image image) {
        if (image == null) return null;

        Image.Plane[] planes = image.getPlanes();
        ByteBuffer yBuffer = planes[0].getBuffer();
        ByteBuffer uBuffer = planes[1].getBuffer();
        ByteBuffer vBuffer = planes[2].getBuffer();

        int ySize = yBuffer.remaining();
        int uSize = uBuffer.remaining();
        int vSize = vBuffer.remaining();

        byte[] nv21 = new byte[ySize + uSize + vSize];

        yBuffer.get(nv21, 0, ySize);
        vBuffer.get(nv21, ySize, vSize);
        uBuffer.get(nv21, ySize + vSize, uSize);

        return nv21ToBitmap(nv21, image.getWidth(), image.getHeight());
    }

    /**
     * Convert NV21 byte array to Bitmap
     */
    private static Bitmap nv21ToBitmap(byte[] nv21, int width, int height) {
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);

        int[] argb = new int[width * height];
        decodeYUV420SP(argb, nv21, width, height);

        bitmap.setPixels(argb, 0, width, 0, 0, width, height);
        return bitmap;
    }

    /**
     * Decode YUV420SP format to RGB
     */
    private static void decodeYUV420SP(int[] rgb, byte[] yuv420sp, int width, int height) {
        final int frameSize = width * height;

        for (int j = 0, yp = 0; j < height; j++) {
            int uvp = frameSize + (j >> 1) * width, u = 0, v = 0;

            for (int i = 0; i < width; i++, yp++) {
                int y = (0xff & yuv420sp[yp]) - 16;
                if (y < 0) y = 0;

                if ((i & 1) == 0) {
                    v = (0xff & yuv420sp[uvp++]) - 128;
                    u = (0xff & yuv420sp[uvp++]) - 128;
                }

                int y1192 = 1192 * y;
                int r = (y1192 + 1634 * v);
                int g = (y1192 - 833 * v - 400 * u);
                int b = (y1192 + 2066 * u);

                r = Math.max(0, Math.min(r, 262143));
                g = Math.max(0, Math.min(g, 262143));
                b = Math.max(0, Math.min(b, 262143));

                rgb[yp] = 0xff000000 | ((r << 6) & 0xff0000) |
                        ((g >> 2) & 0xff00) | ((b >> 10) & 0xff);
            }
        }
    }

    /**
     * Draw bounding box on bitmap
     */
    public static Bitmap drawBoundingBox(Bitmap bitmap, float[] box,
                                         String label, float confidence) {
        if (bitmap == null || box == null || box.length < 4) return bitmap;

        Bitmap mutableBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(mutableBitmap);

        // Setup paint for box
        Paint boxPaint = new Paint();
        boxPaint.setColor(Color.GREEN);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(5f);

        // Setup paint for text
        Paint textPaint = new Paint();
        textPaint.setColor(Color.GREEN);
        textPaint.setTextSize(40f);
        textPaint.setStyle(Paint.Style.FILL);

        // Setup paint for text background
        Paint bgPaint = new Paint();
        bgPaint.setColor(Color.BLACK);
        bgPaint.setAlpha(180);
        bgPaint.setStyle(Paint.Style.FILL);

        // Convert center format to corner format
        float centerX = box[0];
        float centerY = box[1];
        float width = box[2];
        float height = box[3];

        float left = (centerX - width / 2) * bitmap.getWidth();
        float top = (centerY - height / 2) * bitmap.getHeight();
        float right = (centerX + width / 2) * bitmap.getWidth();
        float bottom = (centerY + height / 2) * bitmap.getHeight();

        // Draw bounding box
        canvas.drawRect(left, top, right, bottom, boxPaint);

        // Draw label with confidence
        String text = label + " " + String.format("%.2f", confidence);
        Rect textBounds = new Rect();
        textPaint.getTextBounds(text, 0, text.length(), textBounds);

        // Draw text background
        canvas.drawRect(left, top - textBounds.height() - 10,
                left + textBounds.width() + 10, top, bgPaint);

        // Draw text
        canvas.drawText(text, left + 5, top - 5, textPaint);

        return mutableBitmap;
    }

    /**
     * Compress bitmap to JPEG byte array
     */
    public static byte[] bitmapToJpeg(Bitmap bitmap, int quality) {
        if (bitmap == null) return null;

        ByteArrayOutputStream stream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream);
        return stream.toByteArray();
    }

    /**
     * Get bitmap size in bytes
     */
    public static int getBitmapSize(Bitmap bitmap) {
        if (bitmap == null) return 0;
        return bitmap.getByteCount();
    }

    /**
     * Check if bitmap is valid
     */
    public static boolean isValidBitmap(Bitmap bitmap) {
        return bitmap != null && !bitmap.isRecycled() &&
                bitmap.getWidth() > 0 && bitmap.getHeight() > 0;
    }

    /**
     * Safely recycle bitmap
     */
    public static void recycleBitmap(Bitmap bitmap) {
        if (bitmap != null && !bitmap.isRecycled()) {
            bitmap.recycle();
        }
    }

    /**
     * Create thumbnail from bitmap
     */
    public static Bitmap createThumbnail(Bitmap bitmap, int maxSize) {
        if (bitmap == null) return null;

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();

        float ratio = Math.min(
                (float) maxSize / width,
                (float) maxSize / height
        );

        int newWidth = Math.round(width * ratio);
        int newHeight = Math.round(height * ratio);

        return resizeBitmap(bitmap, newWidth, newHeight);
    }

    /**
     * Flip bitmap horizontally
     */
    public static Bitmap flipHorizontal(Bitmap bitmap) {
        if (bitmap == null) return null;

        Matrix matrix = new Matrix();
        matrix.preScale(-1.0f, 1.0f);

        return Bitmap.createBitmap(bitmap, 0, 0,
                bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    /**
     * Flip bitmap vertically
     */
    public static Bitmap flipVertical(Bitmap bitmap) {
        if (bitmap == null) return null;

        Matrix matrix = new Matrix();
        matrix.preScale(1.0f, -1.0f);

        return Bitmap.createBitmap(bitmap, 0, 0,
                bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    /**
     * Normalize bitmap for ML model input
     */
    public static float[] normalizeBitmap(Bitmap bitmap) {
        if (bitmap == null) return null;

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        float[] output = new float[width * height * 3];

        int[] pixels = new int[width * height];
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height);

        for (int i = 0; i < pixels.length; i++) {
            int pixel = pixels[i];

            // Extract RGB and normalize to [0, 1]
            output[i * 3] = ((pixel >> 16) & 0xFF) / 255.0f;     // R
            output[i * 3 + 1] = ((pixel >> 8) & 0xFF) / 255.0f;  // G
            output[i * 3 + 2] = (pixel & 0xFF) / 255.0f;         // B
        }

        return output;
    }
}