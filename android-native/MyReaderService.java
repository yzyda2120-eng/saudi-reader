package com.screenreader.accessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

/**
 * خدمة القارئ السعودي (Saudi Screen Reader Service)
 * 
 * الخدمة الرئيسية التي تقرأ محتوى الشاشة من أي تطبيق/لعبة
 * وتحولها إلى نطق درامي مثير
 */
public class MyReaderService extends AccessibilityService {
    
    private static final String TAG = "MyReaderService";
    private static final String PREFS_NAME = "saudi_reader_prefs";
    private static final String PREF_SERVICE_ENABLED = "service_enabled";
    
    private SharedPreferences preferences;
    private TTSProcessor ttsProcessor;
    private EventDescriptionEngine eventEngine;
    private TextFilterManager filterManager;
    private StringBuilder currentScreenText;
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "🚀 القارئ السعودي - تم البدء");
        
        // تهيئة المكونات
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        ttsProcessor = new TTSProcessor(this);
        eventEngine = new EventDescriptionEngine();
        filterManager = new TextFilterManager();
        currentScreenText = new StringBuilder();
        
        // تسجيل أن الخدمة مفعلة
        preferences.edit().putBoolean(PREF_SERVICE_ENABLED, true).apply();
        
        Log.d(TAG, "✅ تم تهيئة جميع المكونات بنجاح");
    }
    
    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "🔗 تم الاتصال بالخدمة");
        
        // تكوين الخدمة
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN;
        info.flags = AccessibilityServiceInfo.DEFAULT;
        
        // السماح بالوصول إلى محتوى النافذة (مهم جداً!)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        }
        
        setServiceInfo(info);
        
        // إظهار رسالة تأكيد
        Toast.makeText(
            this,
            "✅ القارئ السعودي مفعل الآن",
            Toast.LENGTH_LONG
        ).show();
        
        Log.d(TAG, "✅ الخدمة متصلة وجاهزة للعمل");
    }
    
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) {
            return;
        }
        
        try {
            // معالجة الأحداث المختلفة
            switch (event.getEventType()) {
                case AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED:
                    handleTextChanged(event);
                    break;
                    
                case AccessibilityEvent.TYPE_VIEW_FOCUSED:
                    handleViewFocused(event);
                    break;
                    
                case AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED:
                    handleWindowContentChanged(event);
                    break;
                    
                case AccessibilityEvent.TYPE_ANNOUNCEMENT:
                    handleAnnouncement(event);
                    break;
                    
                default:
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في معالجة الحدث: " + e.getMessage(), e);
        }
    }
    
    /**
     * معالجة حدث تغيير النص
     */
    private void handleTextChanged(AccessibilityEvent event) {
        if (event.getText() == null || event.getText().isEmpty()) {
            return;
        }
        
        String text = event.getText().get(0).toString();
        
        if (!text.isEmpty() && !filterManager.isDuplicate(text)) {
            Log.d(TAG, "📝 نص جديد: " + text);
            processAndSpeakText(text);
        }
    }
    
    /**
     * معالجة حدث تركيز العرض
     */
    private void handleViewFocused(AccessibilityEvent event) {
        CharSequence contentDescription = event.getContentDescription();
        
        if (contentDescription != null && !contentDescription.toString().isEmpty()) {
            String text = contentDescription.toString();
            
            if (!filterManager.isDuplicate(text)) {
                Log.d(TAG, "👁️ عرض مركز: " + text);
                processAndSpeakText(text);
            }
        }
    }
    
    /**
     * معالجة حدث تغيير محتوى النافذة
     */
    private void handleWindowContentChanged(AccessibilityEvent event) {
        // استخراج جميع النصوص من النافذة
        AccessibilityNodeInfo source = event.getSource();
        
        if (source != null) {
            extractAndSpeakText(source);
            source.recycle();
        }
    }
    
    /**
     * معالجة حدث الإعلان
     */
    private void handleAnnouncement(AccessibilityEvent event) {
        if (event.getText() == null || event.getText().isEmpty()) {
            return;
        }
        
        String text = event.getText().get(0).toString();
        
        if (!text.isEmpty() && !filterManager.isDuplicate(text)) {
            Log.d(TAG, "📢 إعلان: " + text);
            processAndSpeakText(text);
        }
    }
    
    /**
     * استخراج جميع النصوص من عقدة وقراءتها
     */
    private void extractAndSpeakText(AccessibilityNodeInfo node) {
        if (node == null) {
            return;
        }
        
        try {
            // الحصول على النص من العقدة الحالية
            CharSequence text = node.getText();
            
            if (text != null && !text.toString().isEmpty()) {
                String nodeText = text.toString();
                
                if (!filterManager.isDuplicate(nodeText)) {
                    processAndSpeakText(nodeText);
                }
            }
            
            // الحصول على وصف المحتوى
            CharSequence contentDesc = node.getContentDescription();
            
            if (contentDesc != null && !contentDesc.toString().isEmpty()) {
                String descText = contentDesc.toString();
                
                if (!filterManager.isDuplicate(descText)) {
                    processAndSpeakText(descText);
                }
            }
            
            // البحث في العقد الفرعية
            int childCount = node.getChildCount();
            
            for (int i = 0; i < childCount && i < 5; i++) { // تحديد 5 عقد فقط لتجنب الإفراط
                AccessibilityNodeInfo child = node.getChild(i);
                
                if (child != null) {
                    extractAndSpeakText(child);
                    child.recycle();
                }
            }
            
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في استخراج النص: " + e.getMessage());
        }
    }
    
    /**
     * معالجة النص الرئيسية وقراءته
     */
    private void processAndSpeakText(String originalText) {
        try {
            // تنظيف النص
            String cleanedText = filterManager.cleanText(originalText);
            
            if (cleanedText.isEmpty()) {
                return;
            }
            
            // تحويل النص إلى وصف درامي
            String dramaticText = eventEngine.getDramaticDescription(cleanedText);
            
            Log.d(TAG, "🎬 النص الدرامي: " + dramaticText);
            
            // قراءة النص
            if (ttsProcessor != null) {
                ttsProcessor.speak(dramaticText);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في معالجة النص: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void onInterrupt() {
        Log.d(TAG, "⏸️ تم مقاطعة الخدمة");
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "🛑 تم إيقاف القارئ السعودي");
        
        // تنظيف الموارد
        if (ttsProcessor != null) {
            ttsProcessor.shutdown();
        }
        
        // تسجيل أن الخدمة معطلة
        preferences.edit().putBoolean(PREF_SERVICE_ENABLED, false).apply();
    }
    
    /**
     * التحقق من حالة تفعيل الخدمة
     */
    public static boolean isServiceEnabled(android.content.Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        return prefs.getBoolean(PREF_SERVICE_ENABLED, false);
    }
}
