package com.screenreader.accessibility;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Locale;
import java.util.HashSet;
import java.util.Set;

/**
 * خدمة الوصول الرئيسية - القارئ السعودي (الإصدار 8 المستقر)
 * Saudi Screen Reader V8 - Stable Version
 */
public class MyAccessibilityService extends AccessibilityService implements TextToSpeech.OnInitListener {

    private static final String TAG = "SaudiReaderV8";
    private TextToSpeech tts;
    private final Set<String> lastSpokenTexts = new HashSet<>();
    private boolean isTtsReady = false;
    private long lastEventTime = 0;

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        Log.d(TAG, "✅ تم توصيل القارئ السعودي الإصدار 8 بنجاح");

        // تهيئة محرك النطق
        tts = new TextToSpeech(this, this);

        // إعدادات الخدمة المتقدمة لدعم الإيماءات والوصول الكامل
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN;
        info.notificationTimeout = 100;
        info.flags = AccessibilityServiceInfo.FLAG_REPORT_NOTIFICATION_STATE |
                     AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS |
                     AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS |
                     AccessibilityServiceInfo.FLAG_REQUEST_ENHANCED_WEB_ACCESSIBILITY |
                     AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS;

        setServiceInfo(info);
        speakText("القارئ السعودي الإصدار الثامن مفعل الآن.");
    }

    @Override
    protected boolean onGesture(int gestureId) {
        Log.d(TAG, "👋 إيماءة ملتقطة: " + gestureId);
        
        switch (gestureId) {
            case GESTURE_SWIPE_RIGHT:
                speakText("التالي");
                return true;
            case GESTURE_SWIPE_LEFT:
                speakText("السابق");
                return true;
            case GESTURE_SWIPE_UP:
                speakText("أعلى");
                return true;
            case GESTURE_SWIPE_DOWN:
                speakText("أسفل");
                return true;
            case GESTURE_SWIPE_LEFT_AND_RIGHT:
                speakText("قائمة السياق");
                return true;
            case GESTURE_SWIPE_RIGHT_AND_LEFT:
                speakText("رجوع");
                performGlobalAction(GLOBAL_ACTION_BACK);
                return true;
        }
        return super.onGesture(gestureId);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null) return;

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastEventTime < 50) return;
        lastEventTime = currentTime;

        try {
            int eventType = event.getEventType();
            if (eventType == AccessibilityEvent.TYPE_VIEW_FOCUSED || 
                eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED ||
                eventType == AccessibilityEvent.TYPE_ANNOUNCEMENT) {
                
                handleEvent(event);
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ: " + e.getMessage());
        }
    }

    private void handleEvent(AccessibilityEvent event) {
        StringBuilder sb = new StringBuilder();
        
        if (event.getText() != null && !event.getText().isEmpty()) {
            for (CharSequence text : event.getText()) {
                sb.append(text).append(" ");
            }
        }

        if (event.getContentDescription() != null) {
            sb.append(event.getContentDescription());
        }

        String text = sb.toString().trim();
        if (!text.isEmpty() && !lastSpokenTexts.contains(text)) {
            speakText(text);
            lastSpokenTexts.add(text);
            if (lastSpokenTexts.size() > 50) lastSpokenTexts.clear();
        }
    }

    private void speakText(String text) {
        if (isTtsReady && tts != null) {
            String dramaticText = applyDrama(text);
            tts.speak(dramaticText, TextToSpeech.QUEUE_ADD, null, String.valueOf(System.currentTimeMillis()));
        }
    }

    private String applyDrama(String text) {
        String t = text.toLowerCase();
        if (t.contains("win") || t.contains("فوز")) return "🎉 " + text;
        if (t.contains("lose") || t.contains("خسارة")) return "⚠️ " + text;
        if (t.contains("enemy") || t.contains("عدو")) return "⚔️ " + text;
        return text;
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            tts.setLanguage(new Locale("ar", "SA"));
            isTtsReady = true;
        }
    }

    @Override
    public void onInterrupt() {
        if (tts != null) tts.stop();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
