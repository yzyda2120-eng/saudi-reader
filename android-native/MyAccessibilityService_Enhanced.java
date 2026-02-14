package com.saudireader.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;
import java.util.LinkedList;
import java.util.Queue;

/**
 * خدمة الوصول المحسّنة - القارئ السعودي
 * Enhanced Accessibility Service - Saudi Reader
 *
 * هذه الخدمة توفر:
 * ✅ قراءة محتوى الشاشة بصوت واضح
 * ✅ تصفية النصوص المتكررة
 * ✅ وصف درامي للأحداث
 * ✅ معالجة شاملة للأخطاء
 * ✅ تحسين الأداء (Low Latency)
 * ✅ دعم اللغة العربية والإنجليزية
 */
public class MyAccessibilityService extends AccessibilityService {

    // ============================================
    // المتغيرات الأساسية
    // ============================================

    private TextToSpeech tts;
    private boolean isTtsReady = false;
    private static final String TAG = "SaudiReader";

    // ============================================
    // نظام تصفية النصوص المتكررة
    // ============================================

    private final Queue<String> recentTexts = new LinkedList<>();
    private static final int MAX_RECENT_TEXTS = 5;
    private static final long DUPLICATE_TIMEOUT = 2000; // ميلي ثانية

    // ============================================
    // قاموس الأوصاف الدرامية
    // ============================================

    private final DramaticDescriptionEngine dramaticEngine = new DramaticDescriptionEngine();

    // ============================================
    // دورة حياة الخدمة
    // ============================================

    /**
     * بدء الخدمة
     */
    @Override
    protected void onServiceConnected() {
        Log.d(TAG, "🚀 جاري بدء خدمة القارئ السعودي...");

        try {
            // تهيئة محرك النطق (TTS)
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS) {
                    // تعيين اللغة العربية
                    int result = tts.setLanguage(new Locale("ar", "SA"));

                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        Log.w(TAG, "⚠️ اللغة العربية غير مدعومة، سيتم استخدام الإنجليزية");
                        tts.setLanguage(Locale.ENGLISH);
                    } else {
                        Log.d(TAG, "✅ تم تعيين اللغة العربية بنجاح");
                    }

                    // تعيين سرعة النطق
                    tts.setSpeechRate(1.0f);

                    // تعيين درجة الصوت
                    tts.setPitch(1.0f);

                    isTtsReady = true;
                    Log.d(TAG, "✅ محرك النطق جاهز");

                    // نطق رسالة ترحيب
                    speakText("مرحباً بك في القارئ السعودي");

                } else {
                    Log.e(TAG, "❌ فشل تهيئة محرك النطق");
                    isTtsReady = false;
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في بدء الخدمة: " + e.getMessage(), e);
        }
    }

    /**
     * معالجة أحداث الوصول
     */
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        try {
            if (event == null) {
                Log.w(TAG, "⚠️ حدث وصول فارغ");
                return;
            }

            // استخراج النص من الحدث
            String text = extractTextFromEvent(event);

            if (text != null && !text.isEmpty()) {
                // التحقق من أن النص ليس مكرراً
                if (!isDuplicateText(text)) {
                    // إضافة الوصف الدرامي
                    String dramaticText = dramaticEngine.addDramaticDescription(text, event);

                    // نطق النص
                    speakText(dramaticText);

                    // إضافة النص إلى قائمة النصوص الأخيرة
                    addToRecentTexts(text);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في معالجة الحدث: " + e.getMessage(), e);
        }
    }

    /**
     * معالجة المقاطعات
     */
    @Override
    public void onInterrupt() {
        Log.d(TAG, "⏸️ تم مقاطعة الخدمة");
        if (tts != null && tts.isSpeaking()) {
            tts.stop();
        }
    }

    /**
     * إيقاف الخدمة
     */
    @Override
    public void onDestroy() {
        Log.d(TAG, "🛑 إيقاف خدمة القارئ السعودي");
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    // ============================================
    // الدوال المساعدة
    // ============================================

    /**
     * استخراج النص من حدث الوصول
     */
    private String extractTextFromEvent(AccessibilityEvent event) {
        try {
            if (event.getText() != null && !event.getText().isEmpty()) {
                StringBuilder sb = new StringBuilder();
                for (CharSequence text : event.getText()) {
                    if (text != null && text.length() > 0) {
                        sb.append(text).append(" ");
                    }
                }
                String result = sb.toString().trim();
                return result.isEmpty() ? null : result;
            }

            // محاولة الحصول على النص من contentDescription
            if (event.getContentDescription() != null) {
                return event.getContentDescription().toString();
            }

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في استخراج النص: " + e.getMessage());
        }

        return null;
    }

    /**
     * التحقق من أن النص ليس مكرراً
     */
    private boolean isDuplicateText(String text) {
        // تنظيف النص
        String cleanedText = text.toLowerCase().trim();

        // البحث عن النص في قائمة النصوص الأخيرة
        for (String recentText : recentTexts) {
            if (recentText.equalsIgnoreCase(cleanedText)) {
                Log.d(TAG, "🔄 نص مكرر: " + text);
                return true;
            }
        }

        return false;
    }

    /**
     * إضافة النص إلى قائمة النصوص الأخيرة
     */
    private void addToRecentTexts(String text) {
        recentTexts.offer(text);

        // الحفاظ على حد أقصى من النصوص
        if (recentTexts.size() > MAX_RECENT_TEXTS) {
            recentTexts.poll();
        }
    }

    /**
     * نطق النص باستخدام محرك TTS
     */
    private void speakText(String text) {
        if (!isTtsReady || tts == null) {
            Log.w(TAG, "⚠️ محرك النطق غير جاهز");
            return;
        }

        try {
            if (text == null || text.isEmpty()) {
                Log.w(TAG, "⚠️ محاولة نطق نص فارغ");
                return;
            }

            // تقسيم النص إذا كان طويلاً جداً (حد أقصى 4000 حرف)
            if (text.length() > 4000) {
                String[] parts = text.split("(?<=\\s)");
                StringBuilder current = new StringBuilder();

                for (String part : parts) {
                    if ((current.length() + part.length()) > 4000) {
                        tts.speak(current.toString(), TextToSpeech.QUEUE_ADD, null, null);
                        current = new StringBuilder();
                    }
                    current.append(part).append(" ");
                }

                if (current.length() > 0) {
                    tts.speak(current.toString(), TextToSpeech.QUEUE_ADD, null, null);
                }
            } else {
                // نطق النص العادي
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
            }

            Log.d(TAG, "🔊 جاري نطق: " + text);

        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في النطق: " + e.getMessage(), e);
        }
    }

    // ============================================
    // محرك الوصف الدرامي
    // ============================================

    /**
     * محرك إضافة الوصف الدرامي للأحداث
     */
    private static class DramaticDescriptionEngine {

        /**
         * إضافة وصف درامي للنص بناءً على نوع الحدث
         */
        public String addDramaticDescription(String text, AccessibilityEvent event) {
            try {
                int eventType = event.getEventType();

                switch (eventType) {
                    case AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED:
                        return "🪟 تغير محتوى الشاشة: " + text;

                    case AccessibilityEvent.TYPE_VIEW_CLICKED:
                        return "👆 تم النقر على: " + text;

                    case AccessibilityEvent.TYPE_VIEW_FOCUSED:
                        return "🎯 التركيز على: " + text;

                    case AccessibilityEvent.TYPE_TEXT_CHANGED:
                        return "📝 تغير النص إلى: " + text;

                    case AccessibilityEvent.TYPE_ANNOUNCEMENT:
                        return "📢 إعلان: " + text;

                    case AccessibilityEvent.TYPE_NOTIFICATION_STATE_CHANGED:
                        return "🔔 إشعار: " + text;

                    default:
                        return text;
                }

            } catch (Exception e) {
                Log.e(TAG, "❌ خطأ في إضافة الوصف الدرامي: " + e.getMessage());
                return text;
            }
        }
    }
}
