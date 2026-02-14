package com.saudireader.app;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.media.Image;
import android.media.ImageReader;
import android.os.Build;
import android.os.IBinder;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;
import androidx.annotation.Nullable;
import java.nio.ByteBuffer;

/**
 * خدمة التقاط محتوى الشاشة
 * Screen Capture Service
 *
 * هذه الخدمة توفر:
 * ✅ التقاط محتوى الشاشة بسرعة فائقة (Low Latency)
 * ✅ تحويل الشاشة إلى صور Bitmap
 * ✅ معالجة الصور للتعرف على النصوص
 * ✅ دعم أندرويد 5.0+
 */
public class ScreenCaptureService extends Service {

    private static final String TAG = "ScreenCaptureService";

    private ImageReader imageReader;
    private DisplayManager displayManager;
    private ScreenCaptureCallback callback;
    private int screenWidth;
    private int screenHeight;
    private int screenDensity;

    // ============================================
    // الواجهة (Interface)
    // ============================================

    /**
     * واجهة للاستماع إلى التقاط الشاشة
     */
    public interface ScreenCaptureCallback {
        void onScreenCaptured(Bitmap bitmap);
        void onError(String errorMessage);
    }

    // ============================================
    // دورة حياة الخدمة
    // ============================================

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "🚀 بدء خدمة التقاط الشاشة");
        initializeScreenCapture();
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "🛑 إيقاف خدمة التقاط الشاشة");
        cleanup();
        super.onDestroy();
    }

    // ============================================
    // التهيئة والإعداد
    // ============================================

    /**
     * تهيئة خدمة التقاط الشاشة
     */
    private void initializeScreenCapture() {
        try {
            // الحصول على معلومات الشاشة
            WindowManager windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
            Display display = windowManager.getDefaultDisplay();
            DisplayMetrics metrics = new DisplayMetrics();
            display.getRealMetrics(metrics);

            screenWidth = metrics.widthPixels;
            screenHeight = metrics.heightPixels;
            screenDensity = metrics.densityDpi;

            Log.d(TAG, "📱 دقة الشاشة: " + screenWidth + "x" + screenHeight + " (" + screenDensity + " dpi)");

            // إنشاء ImageReader
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                imageReader = ImageReader.newInstance(
                    screenWidth,
                    screenHeight,
                    PixelFormat.RGBA_8888,
                    2 // عدد الصور المخزنة مؤقتاً
                );

                imageReader.setOnImageAvailableListener(
                    reader -> captureScreen(reader),
                    null
                );

                Log.d(TAG, "✅ تم تهيئة خدمة التقاط الشاشة بنجاح");
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في تهيئة التقاط الشاشة: " + e.getMessage(), e);
            if (callback != null) {
                callback.onError("فشل تهيئة التقاط الشاشة: " + e.getMessage());
            }
        }
    }

    // ============================================
    // التقاط الشاشة
    // ============================================

    /**
     * التقاط محتوى الشاشة
     */
    private void captureScreen(ImageReader reader) {
        try {
            Image image = reader.acquireLatestImage();

            if (image == null) {
                Log.w(TAG, "⚠️ الصورة المقتقطة فارغة");
                return;
            }

            // تحويل الصورة إلى Bitmap
            Bitmap bitmap = imageToBitmap(image);
            image.close();

            if (bitmap != null && callback != null) {
                callback.onScreenCaptured(bitmap);
                Log.d(TAG, "✅ تم التقاط الشاشة بنجاح");
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في التقاط الشاشة: " + e.getMessage(), e);
            if (callback != null) {
                callback.onError("فشل التقاط الشاشة: " + e.getMessage());
            }
        }
    }

    /**
     * تحويل صورة Android إلى Bitmap
     */
    private Bitmap imageToBitmap(Image image) {
        try {
            int width = image.getWidth();
            int height = image.getHeight();
            int[] pixels = new int[width * height];

            Image.Plane[] planes = image.getPlanes();
            ByteBuffer buffer = planes[0].getBuffer();
            int pixelStride = planes[0].getPixelStride();

            for (int i = 0; i < height; i++) {
                for (int j = 0; j < width; j++) {
                    int pixel = buffer.getInt((i * width + j) * pixelStride);
                    pixels[i * width + j] = pixel;
                }
            }

            Bitmap bitmap = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888);
            Log.d(TAG, "✅ تم تحويل الصورة إلى Bitmap");
            return bitmap;

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في تحويل الصورة: " + e.getMessage(), e);
            return null;
        }
    }

    // ============================================
    // الدوال العامة
    // ============================================

    /**
     * تعيين callback للاستماع إلى التقاط الشاشة
     */
    public void setScreenCaptureCallback(ScreenCaptureCallback callback) {
        this.callback = callback;
        Log.d(TAG, "✅ تم تعيين callback");
    }

    /**
     * الحصول على دقة الشاشة
     */
    public int getScreenWidth() {
        return screenWidth;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    public int getScreenDensity() {
        return screenDensity;
    }

    /**
     * تنظيف الموارد
     */
    private void cleanup() {
        try {
            if (imageReader != null) {
                imageReader.close();
                Log.d(TAG, "✅ تم تنظيف موارد ImageReader");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في تنظيف الموارد: " + e.getMessage(), e);
        }
    }

    // ============================================
    // دوال إضافية
    // ============================================

    /**
     * التحقق من دعم التقاط الشاشة
     */
    public static boolean isScreenCaptureSupported() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP;
    }

    /**
     * الحصول على إصدار أندرويد
     */
    public static String getAndroidVersion() {
        return "Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
    }
}
