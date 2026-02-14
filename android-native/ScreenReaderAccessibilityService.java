package com.screenreader.accessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

import androidx.annotation.RequiresApi;

/**
 * خدمة قارئ الشاشة المتقدمة (Advanced Screen Reader Accessibility Service)
 * 
 * هذه الخدمة تعمل كـ Accessibility Service في نظام أندرويد، مما يسمح لها بـ:
 * 1. الوصول إلى محتوى الشاشة من أي تطبيق
 * 2. التقاط النصوص المعروضة
 * 3. إرسالها لمحرك OCR والنطق
 * 4. العمل في الخلفية بشكل مستمر
 */
public class ScreenReaderAccessibilityService extends AccessibilityService {
    
    private static final String TAG = "ScreenReaderA11y";
    private static final String PREFS_NAME = "screen_reader_prefs";
    private static final String PREF_SERVICE_ENABLED = "service_enabled";
    
    private SharedPreferences preferences;
    private ScreenCaptureManager captureManager;
    private OCRProcessor ocrProcessor;
    private TTSProcessor ttsProcessor;
    private EventDescriptionEngine eventEngine;
    private TextFilterManager filterManager;
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "ScreenReaderAccessibilityService created");
        
        // تهيئة المكونات الأساسية
        preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        captureManager = new ScreenCaptureManager(this);
        ocrProcessor = new OCRProcessor(this);
        ttsProcessor = new TTSProcessor(this);
        eventEngine = new EventDescriptionEngine();
        filterManager = new TextFilterManager();
        
        // تسجيل أن الخدمة مفعلة
        preferences.edit().putBoolean(PREF_SERVICE_ENABLED, true).apply();
        
        Log.d(TAG, "All components initialized successfully");
    }
    
    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) {
            return;
        }
        
        // معالجة أحداث الوصول المختلفة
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
    }
    
    /**
     * معالجة حدث تغيير النص
     */
    private void handleTextChanged(AccessibilityEvent event) {
        CharSequence text = event.getText().isEmpty() ? null : event.getText().get(0);
        
        if (text != null && !text.toString().isEmpty()) {
            String originalText = text.toString();
            
            // تصفية النصوص المتكررة
            if (filterManager.isDuplicate(originalText)) {
                Log.d(TAG, "Duplicate text filtered: " + originalText);
                return;
            }
            
            // معالجة النص
            processText(originalText);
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
                processText(text);
            }
        }
    }
    
    /**
     * معالجة حدث تغيير محتوى النافذة
     */
    private void handleWindowContentChanged(AccessibilityEvent event) {
        // هذا الحدث يحدث بشكل متكرر جداً، لذا نتعامل معه بحذر
        Log.d(TAG, "Window content changed");
    }
    
    /**
     * معالجة حدث الإعلان
     */
    private void handleAnnouncement(AccessibilityEvent event) {
        CharSequence text = event.getText().isEmpty() ? null : event.getText().get(0);
        
        if (text != null && !text.toString().isEmpty()) {
            processText(text.toString());
        }
    }
    
    /**
     * معالجة النص الرئيسية
     * 1. تحويل النص إلى وصف درامي
     * 2. النطق بالنص
     */
    private void processText(String originalText) {
        Log.d(TAG, "Processing text: " + originalText);
        
        try {
            // تحويل النص إلى وصف درامي
            String dramaticText = eventEngine.getDramaticDescription(originalText);
            
            Log.d(TAG, "Dramatic text: " + dramaticText);
            
            // النطق بالنص الدرامي
            ttsProcessor.speak(dramaticText);
            
            // حفظ النص في السجل
            saveToLog(originalText, dramaticText);
            
        } catch (Exception e) {
            Log.e(TAG, "Error processing text: " + e.getMessage(), e);
        }
    }
    
    /**
     * حفظ النص في السجل للمراجعة لاحقاً
     */
    private void saveToLog(String original, String dramatic) {
        try {
            // يمكن حفظ في قاعدة البيانات أو ملف
            Log.d(TAG, "Original: " + original + " | Dramatic: " + dramatic);
        } catch (Exception e) {
            Log.e(TAG, "Error saving to log: " + e.getMessage());
        }
    }
    
    @Override
    public void onInterrupt() {
        Log.d(TAG, "Accessibility service interrupted");
    }
    
    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "Accessibility service connected");
        
        // تكوين الخدمة
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN;
        info.flags = AccessibilityServiceInfo.DEFAULT;
        
        // السماح بالوصول إلى محتوى النافذة
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            info.flags |= AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;
        }
        
        setServiceInfo(info);
        
        // إظهار إشعار للمستخدم
        showServiceConnectedNotification();
    }
    
    /**
     * إظهار إشعار بأن الخدمة متصلة
     */
    private void showServiceConnectedNotification() {
        Toast.makeText(this, "خدمة قارئ الشاشة مفعلة", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Service connected notification shown");
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "ScreenReaderAccessibilityService destroyed");
        
        // تنظيف الموارد
        if (ttsProcessor != null) {
            ttsProcessor.shutdown();
        }
        
        if (captureManager != null) {
            captureManager.release();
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
