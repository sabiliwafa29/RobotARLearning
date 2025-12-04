package rosyad.robotar.learning;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.camera.core.AspectRatio;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.ImageProxy;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.LifecycleOwner;
import com.google.common.util.concurrent.ListenableFuture;
import rosyad.robotar.learning.utils.BitmapUtils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CameraManager {
    private static final String TAG = "CameraManager";

    private Context context;
    private ViewGroup container;
    private PreviewView previewView;
    private ProcessCameraProvider cameraProvider;
    private Camera camera;
    private FrameListener frameListener;
    private ExecutorService cameraExecutor;

    private boolean isRunning = false;

    public interface FrameListener {
        void onFrameReceived(Bitmap frame);
    }

    public CameraManager(Context context, ViewGroup container) {
        this.context = context;
        this.container = container;
        this.cameraExecutor = Executors.newSingleThreadExecutor();
        // Only initialize preview if container is provided
        if (container != null) {
            initializePreviewView();
        }
    }

    public void setPreviewView(PreviewView previewView) {
        this.previewView = previewView;
    }

    private void initializePreviewView() {
        previewView = new PreviewView(context);
        previewView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        container.addView(previewView);
    }

    public void setFrameListener(FrameListener listener) {
        this.frameListener = listener;
    }

    public void startCamera() {
        if (isRunning) {
            Log.w(TAG, "Camera already running");
            return;
        }

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(context);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
                isRunning = true;
                Log.i(TAG, "Camera started successfully");
            } catch (Exception e) {
                Log.e(TAG, "Failed to start camera", e);
            }
        }, ContextCompat.getMainExecutor(context));
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null) {
            Log.e(TAG, "Camera provider is null");
            return;
        }

        // Unbind all use cases before rebinding
        cameraProvider.unbindAll();

        // Camera selector (back camera)
        CameraSelector cameraSelector = new CameraSelector.Builder()
                .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                .build();

        // Preview use case
        Preview preview = new Preview.Builder()
                .setTargetAspectRatio(AspectRatio.RATIO_16_9)
                .build();

        preview.setSurfaceProvider(previewView.getSurfaceProvider());

        // Image analysis use case for YOLO detection
        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setTargetAspectRatio(AspectRatio.RATIO_16_9)
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(cameraExecutor, new ImageAnalysis.Analyzer() {
            @Override
            public void analyze(@NonNull ImageProxy image) {
                if (frameListener != null) {
                    // Convert ImageProxy to Bitmap
                    Bitmap bitmap = imageProxyToBitmap(image);
                    if (bitmap != null) {
                        frameListener.onFrameReceived(bitmap);
                    }
                }
                image.close();
            }
        });

        try {
            // Bind use cases to lifecycle
            camera = cameraProvider.bindToLifecycle(
                    (LifecycleOwner) context,
                    cameraSelector,
                    preview,
                    imageAnalysis
            );

            Log.i(TAG, "Camera use cases bound successfully");

        } catch (Exception e) {
            Log.e(TAG, "Failed to bind camera use cases", e);
        }
    }

    private Bitmap imageProxyToBitmap(ImageProxy image) {
        try {
            // Convert YUV image to Bitmap
            return BitmapUtils.yuv420ToBitmap(image.getImage());
        } catch (Exception e) {
            Log.e(TAG, "Error converting ImageProxy to Bitmap", e);
            return null;
        }
    }

    public void stopCamera() {
        if (cameraProvider != null) {
            cameraProvider.unbindAll();
            isRunning = false;
            Log.i(TAG, "Camera stopped");
        }
    }

    public void pauseCamera() {
        if (camera != null && isRunning) {
            // Camera will be paused when lifecycle is paused
            Log.i(TAG, "Camera paused");
        }
    }

    public void resumeCamera() {
        if (!isRunning) {
            startCamera();
        }
    }

    public boolean isRunning() {
        return isRunning;
    }

    public Camera getCamera() {
        return camera;
    }

    public void toggleTorch() {
        if (camera != null && camera.getCameraInfo().hasFlashUnit()) {
            boolean currentState = camera.getCameraInfo().getTorchState()
                    .getValue() == 1; // 1 = ON, 0 = OFF
            camera.getCameraControl().enableTorch(!currentState);
        }
    }

    public void setZoomLevel(float zoomLevel) {
        if (camera != null) {
            camera.getCameraControl().setLinearZoom(zoomLevel);
        }
    }

    public void focusOnPoint(float x, float y) {
        if (camera != null) {
            // Implement tap-to-focus if needed
            Log.d(TAG, "Focus requested at: " + x + ", " + y);
        }
    }

    public PreviewView getPreviewView() {
        return previewView;
    }

    public void release() {
        stopCamera();
        if (cameraExecutor != null && !cameraExecutor.isShutdown()) {
            cameraExecutor.shutdown();
        }
        Log.i(TAG, "Camera manager released");
    }
}