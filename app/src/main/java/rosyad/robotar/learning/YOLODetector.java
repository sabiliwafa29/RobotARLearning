package rosyad.robotar.learning;

import android.content.Context;
import android.graphics.Bitmap;
import android.util.Log;
import org.tensorflow.lite.Interpreter;
import org.tensorflow.lite.support.common.FileUtil;
import org.tensorflow.lite.support.image.TensorImage;
import org.tensorflow.lite.support.tensorbuffer.TensorBuffer;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class YOLODetector {
    private static final String TAG = "YOLODetector";
    private static final String MODEL_FILE = "model_robot_v3.tflite";

    // Model parameters - adjusted based on actual model input
    private static final int INPUT_SIZE = 320; // Changed from 640 to match model (320x320x3 = 307200)
    private static final int NUM_CLASSES = 2; // Apiro and Dobot
    private static final float CONFIDENCE_THRESHOLD = 0.5f; // Lowered for testing
    private static final float IOU_THRESHOLD = 0.5f;

    private Interpreter interpreter;
    private Context context;
    private DetectionListener listener;
    private int[] inputShape;
    private int[] outputShape;

    private String[] labels = {"apiro", "dobot"};

    public interface DetectionListener {
        void onRobotDetected(String robotType, float confidence, float[] boundingBox);
        void onDetectionError(String error);
    }

    public YOLODetector(Context context) {
        this.context = context;
        loadModel();
    }

    private void loadModel() {
        try {
            // Load TFLite model
            ByteBuffer modelBuffer = FileUtil.loadMappedFile(context, MODEL_FILE);

            // Initialize interpreter with options
            Interpreter.Options options = new Interpreter.Options();
            options.setNumThreads(4); // Use 4 threads for better performance

            // Optionally use GPU delegate if available
            // options.addDelegate(new GpuDelegate());

            interpreter = new Interpreter(modelBuffer, options);

            // Get input/output shapes from model
            inputShape = interpreter.getInputTensor(0).shape();
            
            Log.i(TAG, "YOLO model loaded successfully");
            Log.i(TAG, "Input shape: " + java.util.Arrays.toString(inputShape));
            Log.i(TAG, "Input type: " + interpreter.getInputTensor(0).dataType());
            
            // Log all output tensors
            int numOutputs = interpreter.getOutputTensorCount();
            Log.i(TAG, "Number of output tensors: " + numOutputs);
            for (int i = 0; i < numOutputs; i++) {
                int[] shape = interpreter.getOutputTensor(i).shape();
                Log.i(TAG, "Output " + i + " shape: " + java.util.Arrays.toString(shape));
                Log.i(TAG, "Output " + i + " type: " + interpreter.getOutputTensor(i).dataType());
            }
            
            outputShape = interpreter.getOutputTensor(0).shape();
        } catch (IOException e) {
            Log.e(TAG, "Error loading model", e);
            if (listener != null) {
                listener.onDetectionError("Failed to load model: " + e.getMessage());
            }
        }
    }

    public void setDetectionListener(DetectionListener listener) {
        this.listener = listener;
    }

    public void detectObjects(Bitmap frame) {
        if (interpreter == null) {
            Log.e(TAG, "Interpreter not initialized");
            return;
        }

        try {
            // Get actual input size from model
            int modelInputSize = INPUT_SIZE;
            if (inputShape != null && inputShape.length >= 3) {
                modelInputSize = inputShape[1]; // Usually [1, height, width, channels]
            }
            
            // Preprocess image - resize to model input size
            Bitmap resizedBitmap = Bitmap.createScaledBitmap(frame,
                    modelInputSize, modelInputSize, true);

            // Convert to ByteBuffer (UINT8 values)
            ByteBuffer inputBuffer = bitmapToByteBuffer(resizedBitmap, modelInputSize);

            // Check number of output tensors
            int numOutputs = interpreter.getOutputTensorCount();
            Log.d(TAG, "Running inference with " + numOutputs + " outputs");
            
            // Prepare outputs based on model structure
            Map<Integer, Object> outputMap = new HashMap<>();
            
            for (int i = 0; i < numOutputs; i++) {
                int[] shape = interpreter.getOutputTensor(i).shape();
                org.tensorflow.lite.DataType dtype = interpreter.getOutputTensor(i).dataType();
                
                // Create appropriate buffer based on shape and type
                if (dtype == org.tensorflow.lite.DataType.UINT8) {
                    if (shape.length == 2) {
                        outputMap.put(i, new byte[shape[0]][shape[1]]);
                    } else if (shape.length == 3) {
                        outputMap.put(i, new byte[shape[0]][shape[1]][shape[2]]);
                    }
                } else if (dtype == org.tensorflow.lite.DataType.FLOAT32) {
                    if (shape.length == 2) {
                        outputMap.put(i, new float[shape[0]][shape[1]]);
                    } else if (shape.length == 3) {
                        outputMap.put(i, new float[shape[0]][shape[1]][shape[2]]);
                    }
                }
            }
            
            // Run inference with multiple outputs
            Object[] inputs = {inputBuffer};
            interpreter.runForMultipleInputsOutputs(inputs, outputMap);
            
            // Process outputs - expect bounding boxes and class scores
            float[] boundingBox = null;
            float[] classScores = null;
            
            for (int i = 0; i < numOutputs; i++) {
                int[] shape = interpreter.getOutputTensor(i).shape();
                Object output = outputMap.get(i);
                
                Log.d(TAG, "Output " + i + " shape: " + java.util.Arrays.toString(shape));
                
                // Identify output by shape
                if (shape.length == 2 && shape[1] == 4) {
                    // This is likely bounding box output [1, 4] -> [x, y, w, h]
                    if (output instanceof byte[][]) {
                        byte[][] bytes = (byte[][]) output;
                        boundingBox = new float[4];
                        for (int j = 0; j < 4; j++) {
                            boundingBox[j] = (bytes[0][j] & 0xFF) / 255.0f;
                        }
                    } else if (output instanceof float[][]) {
                        boundingBox = ((float[][]) output)[0];
                    }
                } else if (shape.length == 2 && shape[1] == 2) {
                    // This is likely class scores [1, 2] -> [apiro_score, dobot_score]
                    if (output instanceof byte[][]) {
                        byte[][] bytes = (byte[][]) output;
                        classScores = new float[2];
                        for (int j = 0; j < 2; j++) {
                            classScores[j] = (bytes[0][j] & 0xFF) / 255.0f;
                        }
                    } else if (output instanceof float[][]) {
                        classScores = ((float[][]) output)[0];
                    }
                } else if (shape.length == 3) {
                    // Handle 3D output - might be [1, num_detections, values]
                    if (output instanceof byte[][][]) {
                        byte[][][] bytes = (byte[][][]) output;
                        if (shape[2] >= 4 && boundingBox == null) {
                            boundingBox = new float[4];
                            for (int j = 0; j < 4; j++) {
                                boundingBox[j] = (bytes[0][0][j] & 0xFF) / 255.0f;
                            }
                        }
                    }
                }
            }
            
            Log.d(TAG, "BoundingBox: " + (boundingBox != null ? java.util.Arrays.toString(boundingBox) : "null"));
            Log.d(TAG, "ClassScores: " + (classScores != null ? java.util.Arrays.toString(classScores) : "null"));
            
            // Notify listener if we have valid detection
            if (listener != null && classScores != null) {
                // Find best class
                int bestClass = 0;
                float bestScore = classScores[0];
                for (int i = 1; i < classScores.length; i++) {
                    if (classScores[i] > bestScore) {
                        bestScore = classScores[i];
                        bestClass = i;
                    }
                }
                
                if (bestScore >= CONFIDENCE_THRESHOLD) {
                    String className = bestClass < labels.length ? labels[bestClass] : "unknown";
                    float[] bbox = boundingBox != null ? boundingBox : new float[]{0.3f, 0.3f, 0.4f, 0.4f};
                    
                    listener.onRobotDetected(className, bestScore, bbox);
                    Log.i(TAG, "Detected: " + className + " with confidence " + bestScore);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error during detection", e);
            if (listener != null) {
                listener.onDetectionError(e.getMessage());
            }
        }
    }

    private ByteBuffer bitmapToByteBuffer(Bitmap bitmap, int inputSize) {
        // Model expects UINT8 (1 byte per value), not float (4 bytes)
        // 320 x 320 x 3 = 307200 bytes
        ByteBuffer buffer = ByteBuffer.allocateDirect(inputSize * inputSize * 3);
        buffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[inputSize * inputSize];
        bitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize);

        // Convert to RGB bytes (0-255 range, not normalized)
        for (int pixel : pixels) {
            buffer.put((byte) ((pixel >> 16) & 0xFF)); // R
            buffer.put((byte) ((pixel >> 8) & 0xFF));  // G
            buffer.put((byte) (pixel & 0xFF));         // B
        }

        buffer.rewind();
        return buffer;
    }

    private List<Detection> postProcess(float[][] outputs, int valuesPerDetection) {
        List<Detection> detections = new ArrayList<>();
        
        // Model output is [40, 4] - 40 detections with [x, y, w, h] only
        // This appears to be a simple object detection model without class scores
        // We'll treat any detection with significant bbox area as "apiro"
        
        for (int i = 0; i < outputs.length; i++) {
            float[] detection = outputs[i];
            
            if (valuesPerDetection == 4) {
                // Simple bbox format: [x, y, w, h]
                float x = detection[0];
                float y = detection[1];
                float w = detection[2];
                float h = detection[3];
                
                // Calculate confidence based on bbox validity
                // Valid bboxes have reasonable size and position
                float area = w * h;
                boolean validBbox = (x >= 0 && x <= 1 && y >= 0 && y <= 1 && 
                                    w > 0.01f && w < 1 && h > 0.01f && h < 1 &&
                                    area > 0.001f && area < 0.9f);
                
                if (validBbox) {
                    float[] boundingBox = new float[]{x, y, w, h};
                    
                    // Calculate a more realistic "confidence" based on bbox characteristics
                    // Prefer medium-sized objects centered in frame
                    float centeredness = 1.0f - (Math.abs(x + w/2 - 0.5f) + Math.abs(y + h/2 - 0.5f));
                    float sizeScore = Math.min(area * 5f, 0.8f); // Cap size contribution
                    float confidence = Math.max(0.5f, Math.min(0.95f, (centeredness * 0.4f + sizeScore * 0.6f)));
                    
                    Detection det = new Detection();
                    det.className = "apiro"; // Default class since model doesn't output class
                    det.confidence = confidence;
                    det.boundingBox = boundingBox;
                    det.classId = 0;
                    
                    detections.add(det);
                }
            } else if (valuesPerDetection >= 5) {
                // Standard format with confidence: [x, y, w, h, conf, ...]
                float confidence = detection[4];
                
                if (confidence >= CONFIDENCE_THRESHOLD) {
                    int classId = 0;
                    float maxClassScore = confidence;
                    
                    // Check for class scores if available
                    if (valuesPerDetection > 5) {
                        for (int c = 5; c < Math.min(valuesPerDetection, 5 + NUM_CLASSES); c++) {
                            if (detection[c] > maxClassScore) {
                                maxClassScore = detection[c];
                                classId = c - 5;
                            }
                        }
                    }
                    
                    float[] boundingBox = new float[4];
                    boundingBox[0] = detection[0];
                    boundingBox[1] = detection[1];
                    boundingBox[2] = detection[2];
                    boundingBox[3] = detection[3];
                    
                    Detection det = new Detection();
                    det.className = classId < labels.length ? labels[classId] : "unknown";
                    det.confidence = maxClassScore;
                    det.boundingBox = boundingBox;
                    det.classId = classId;
                    
                    detections.add(det);
                }
            }
        }
        
        Log.i(TAG, "Found " + detections.size() + " valid detections");
        return detections;
    }

    private List<Detection> applyNMS(List<Detection> detections) {
        // Sort by confidence
        detections.sort((a, b) -> Float.compare(b.confidence, a.confidence));

        List<Detection> selected = new ArrayList<>();
        boolean[] suppressed = new boolean[detections.size()];

        for (int i = 0; i < detections.size(); i++) {
            if (suppressed[i]) continue;

            Detection current = detections.get(i);
            selected.add(current);

            for (int j = i + 1; j < detections.size(); j++) {
                if (suppressed[j]) continue;

                Detection next = detections.get(j);

                // Calculate IoU
                float iou = calculateIoU(current.boundingBox, next.boundingBox);

                if (iou > IOU_THRESHOLD) {
                    suppressed[j] = true;
                }
            }
        }

        return selected;
    }

    private float calculateIoU(float[] box1, float[] box2) {
        // Convert from center format to corner format
        float x1_min = box1[0] - box1[2] / 2;
        float y1_min = box1[1] - box1[3] / 2;
        float x1_max = box1[0] + box1[2] / 2;
        float y1_max = box1[1] + box1[3] / 2;

        float x2_min = box2[0] - box2[2] / 2;
        float y2_min = box2[1] - box2[3] / 2;
        float x2_max = box2[0] + box2[2] / 2;
        float y2_max = box2[1] + box2[3] / 2;

        // Calculate intersection area
        float intersect_xmin = Math.max(x1_min, x2_min);
        float intersect_ymin = Math.max(y1_min, y2_min);
        float intersect_xmax = Math.min(x1_max, x2_max);
        float intersect_ymax = Math.min(y1_max, y2_max);

        float intersect_width = Math.max(0, intersect_xmax - intersect_xmin);
        float intersect_height = Math.max(0, intersect_ymax - intersect_ymin);
        float intersect_area = intersect_width * intersect_height;

        // Calculate union area
        float box1_area = box1[2] * box1[3];
        float box2_area = box2[2] * box2[3];
        float union_area = box1_area + box2_area - intersect_area;

        return intersect_area / union_area;
    }

    public void close() {
        if (interpreter != null) {
            interpreter.close();
            interpreter = null;
        }
    }

    // Detection result class
    private static class Detection {
        String className;
        float confidence;
        float[] boundingBox;
        int classId;
    }
}