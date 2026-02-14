package com.screenreader.accessibility;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.util.Log;
import java.util.Locale;

/**
 * معالج النطق (TTS Processor)
 * 
 * مسؤول عن:
 * 1. تحويل النصوص إلى كلام
 * 2. دعم اللغة العربية والإنجليزية
 * 3. التحكم في سرعة النطق والصوت
 */
public class TTSProcessor implements TextToSpeech.OnInitListener {
    
    private static final String TAG = "TTSProcessor";
    private Context context;
    private TextToSpeech tts;
    private boolean isReady = false;
    
    private float speechRate = 1.0f;
    private int volume = 80;
    private String language = "ar"; // العربية بشكل افتراضي
    
    public TTSProcessor(Context context) {
        this.context = context;
        initializeTTS();
        Log.d(TAG, "TTSProcessor initialized");
    }
    
    /**
     * تهيئة محرك النطق
     */
    private void initializeTTS() {
        tts = new TextToSpeech(context, this);
    }
    
    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            isReady = true;
            
            // تعيين اللغة
            setLanguage(language);
            
            // تعيين سرعة النطق
            tts.setSpeechRate(speechRate);
            
            Log.d(TAG, "TTS initialized successfully");
        } else {
            Log.e(TAG, "TTS initialization failed");
        }
    }
    
    /**
     * النطق بالنص
     */
    public void speak(String text) {
        if (!isReady || text == null || text.isEmpty()) {
            Log.w(TAG, "TTS not ready or text is empty");
            return;
        }
        
        try {
            // تطبيق مستوى الصوت
            float volumeLevel = volume / 100.0f;
            
            // النطق بالنص
            tts.speak(text, TextToSpeech.QUEUE_ADD, null);
            
            Log.d(TAG, "Speaking: " + text);
            
        } catch (Exception e) {
            Log.e(TAG, "Error speaking: " + e.getMessage(), e);
        }
    }
    
    /**
     * إيقاف النطق الحالي
     */
    public void stop() {
        if (tts != null && isReady) {
            tts.stop();
            Log.d(TAG, "TTS stopped");
        }
    }
    
    /**
     * تعيين اللغة
     */
    public void setLanguage(String lang) {
        if (!isReady || tts == null) {
            return;
        }
        
        try {
            Locale locale;
            
            if ("ar".equals(lang)) {
                locale = new Locale("ar", "SA"); // العربية - السعودية
            } else if ("en".equals(lang)) {
                locale = Locale.ENGLISH;
            } else {
                locale = Locale.getDefault();
            }
            
            int result = tts.setLanguage(locale);
            
            if (result == TextToSpeech.LANG_MISSING_DATA || 
                result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Language not supported: " + lang);
            } else {
                this.language = lang;
                Log.d(TAG, "Language set to: " + lang);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting language: " + e.getMessage(), e);
        }
    }
    
    /**
     * تعيين سرعة النطق
     */
    public void setSpeechRate(float rate) {
        if (tts != null && isReady) {
            this.speechRate = rate;
            tts.setSpeechRate(rate);
            Log.d(TAG, "Speech rate set to: " + rate);
        }
    }
    
    /**
     * تعيين مستوى الصوت
     */
    public void setVolume(int volumePercent) {
        this.volume = Math.max(0, Math.min(100, volumePercent));
        Log.d(TAG, "Volume set to: " + volume + "%");
    }
    
    /**
     * تحرير الموارد
     */
    public void shutdown() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
            isReady = false;
            Log.d(TAG, "TTS shutdown");
        }
    }
}
