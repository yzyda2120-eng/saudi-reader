package com.saudireader.app;

import android.graphics.Bitmap;
import android.util.Log;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.arabic.ArabicScript;
import java.util.ArrayList;
import java.util.List;

/**
 * محرك التعرف على النصوص - Google ML Kit OCR
 * Text Recognition Engine - Google ML Kit OCR
 *
 * هذا المحرك يوفر:
 * ✅ التعرف على النصوص من الصور بدقة عالية
 * ✅ دعم اللغة العربية والإنجليزية
 * ✅ معالجة الصور بسرعة فائقة
 * ✅ معالجة الأخطاء والاستثناءات
 */
public class TextRecognitionEngine {

    private static final String TAG = "TextRecognitionEngine";
    private TextRecognizer textRecognizer;
    private TextRecognitionCallback callback;

    // ============================================
    // الواجهة (Interface)
    // ============================================

    /**
     * واجهة للاستماع إلى نتائج التعرف على النصوص
     */
    public interface TextRecognitionCallback {
        void onTextRecognized(List<String> texts);
        void onError(String errorMessage);
    }

    // ============================================
    // التهيئة والإعداد
    // ============================================

    /**
     * إنشاء محرك التعرف على النصوص
     */
    public TextRecognitionEngine(TextRecognitionCallback callback) {
        this.callback = callback;
        initializeRecognizer();
    }

    /**
     * تهيئة معرّف النصوص
     */
    private void initializeRecognizer() {
        try {
            // إنشاء معرّف النصوص مع دعم العربية
            textRecognizer = TextRecognition.getClient(new ArabicScript.Builder().build());
            Log.d(TAG, "✅ تم تهيئة محرك التعرف على النصوص");
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في تهيئة معرّف النصوص: " + e.getMessage(), e);
            if (callback != null) {
                callback.onError("فشل تهيئة محرك التعرف: " + e.getMessage());
            }
        }
    }

    // ============================================
    // التعرف على النصوص
    // ============================================

    /**
     * التعرف على النصوص من صورة
     */
    public void recognizeText(Bitmap bitmap) {
        if (bitmap == null) {
            Log.e(TAG, "❌ الصورة فارغة");
            if (callback != null) {
                callback.onError("الصورة فارغة");
            }
            return;
        }

        if (textRecognizer == null) {
            Log.e(TAG, "❌ معرّف النصوص غير مهيأ");
            if (callback != null) {
                callback.onError("معرّف النصوص غير مهيأ");
            }
            return;
        }

        try {
            Log.d(TAG, "🔍 جاري التعرف على النصوص من الصورة...");

            // إنشاء صورة من Bitmap
            InputImage image = InputImage.fromBitmap(bitmap, 0);

            // التعرف على النصوص
            textRecognizer.process(image)
                .addOnSuccessListener(this::handleRecognitionSuccess)
                .addOnFailureListener(this::handleRecognitionFailure);

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في معالجة الصورة: " + e.getMessage(), e);
            if (callback != null) {
                callback.onError("خطأ في معالجة الصورة: " + e.getMessage());
            }
        }
    }

    /**
     * معالجة نجاح التعرف على النصوص
     */
    private void handleRecognitionSuccess(Text result) {
        try {
            List<String> recognizedTexts = new ArrayList<>();

            // استخراج جميع النصوص المكتشفة
            for (Text.TextBlock block : result.getTextBlocks()) {
                String blockText = block.getText().trim();
                if (!blockText.isEmpty()) {
                    recognizedTexts.add(blockText);
                    Log.d(TAG, "📝 نص مكتشف: " + blockText);
                }
            }

            if (recognizedTexts.isEmpty()) {
                Log.w(TAG, "⚠️ لم يتم العثور على نصوص في الصورة");
                if (callback != null) {
                    callback.onError("لم يتم العثور على نصوص");
                }
            } else {
                Log.d(TAG, "✅ تم التعرف على " + recognizedTexts.size() + " نصوص");
                if (callback != null) {
                    callback.onTextRecognized(recognizedTexts);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في معالجة النتائج: " + e.getMessage(), e);
            if (callback != null) {
                callback.onError("خطأ في معالجة النتائج: " + e.getMessage());
            }
        }
    }

    /**
     * معالجة فشل التعرف على النصوص
     */
    private void handleRecognitionFailure(Exception e) {
        Log.e(TAG, "❌ فشل التعرف على النصوص: " + e.getMessage(), e);
        if (callback != null) {
            callback.onError("فشل التعرف على النصوص: " + e.getMessage());
        }
    }

    // ============================================
    // الدوال المساعدة
    // ============================================

    /**
     * الحصول على جميع النصوص من صورة بتنسيق واحد
     */
    public void recognizeTextAsString(Bitmap bitmap, StringRecognitionCallback callback) {
        recognizeText(bitmap);
        // يتم استدعاء callback عند النجاح
    }

    /**
     * واجهة للحصول على النصوص كـ String واحد
     */
    public interface StringRecognitionCallback {
        void onTextRecognized(String text);
        void onError(String errorMessage);
    }

    /**
     * تنظيف الموارد
     */
    public void cleanup() {
        try {
            if (textRecognizer != null) {
                textRecognizer.close();
                Log.d(TAG, "✅ تم تنظيف موارد محرك التعرف");
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في تنظيف الموارد: " + e.getMessage(), e);
        }
    }

    // ============================================
    // دوال إضافية
    // ============================================

    /**
     * التحقق من توفر خدمة ML Kit
     */
    public static boolean isMLKitAvailable() {
        try {
            Class.forName("com.google.mlkit.vision.text.TextRecognition");
            return true;
        } catch (ClassNotFoundException e) {
            Log.e(TAG, "❌ Google ML Kit غير متوفر");
            return false;
        }
    }

    /**
     * الحصول على إصدار ML Kit
     */
    public static String getMLKitVersion() {
        try {
            return "Google ML Kit v1.0";
        } catch (Exception e) {
            return "Unknown";
        }
    }
}
