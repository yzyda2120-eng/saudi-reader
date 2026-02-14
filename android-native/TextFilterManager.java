package com.screenreader.accessibility;

import android.util.Log;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

/**
 * مدير تصفية النصوص (Text Filter Manager)
 * 
 * مسؤول عن:
 * 1. تصفية النصوص المتكررة
 * 2. تصفية الرموز والأحرف الخاصة
 * 3. تنظيف النصوص
 */
public class TextFilterManager {
    
    private static final String TAG = "TextFilterManager";
    private static final int MAX_HISTORY = 20;
    
    private Queue<String> textHistory;
    private Set<String> recentTexts;
    
    public TextFilterManager() {
        this.textHistory = new LinkedList<>();
        this.recentTexts = new HashSet<>();
        Log.d(TAG, "TextFilterManager initialized");
    }
    
    /**
     * التحقق من أن النص مكرر
     */
    public boolean isDuplicate(String text) {
        if (text == null || text.isEmpty()) {
            return true;
        }
        
        String normalizedText = normalizeText(text);
        
        // التحقق من وجود النص في السجل الأخير
        if (recentTexts.contains(normalizedText)) {
            Log.d(TAG, "Duplicate detected: " + text);
            return true;
        }
        
        // إضافة النص إلى السجل
        addToHistory(normalizedText);
        
        return false;
    }
    
    /**
     * إضافة النص إلى السجل
     */
    private void addToHistory(String text) {
        textHistory.offer(text);
        recentTexts.add(text);
        
        // الحفاظ على حجم السجل
        if (textHistory.size() > MAX_HISTORY) {
            String removed = textHistory.poll();
            recentTexts.remove(removed);
        }
    }
    
    /**
     * تطبيع النص (إزالة المسافات الزائدة، تحويل الحالة)
     */
    private String normalizeText(String text) {
        return text.trim().toLowerCase();
    }
    
    /**
     * تصفية الرموز والأحرف الخاصة
     */
    public String filterSymbols(String text) {
        if (text == null) {
            return "";
        }
        
        // إزالة الرموز والأحرف الخاصة
        String filtered = text.replaceAll("[^\\p{L}\\p{N}\\s]", "");
        
        Log.d(TAG, "Filtered symbols: " + text + " -> " + filtered);
        
        return filtered;
    }
    
    /**
     * تنظيف النص بشكل عام
     */
    public String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        // إزالة المسافات الزائدة
        String cleaned = text.trim().replaceAll("\\s+", " ");
        
        // إزالة الأحرف غير المرئية
        cleaned = cleaned.replaceAll("[\\p{C}]", "");
        
        return cleaned;
    }
    
    /**
     * مسح السجل
     */
    public void clearHistory() {
        textHistory.clear();
        recentTexts.clear();
        Log.d(TAG, "History cleared");
    }
    
    /**
     * الحصول على حجم السجل
     */
    public int getHistorySize() {
        return textHistory.size();
    }
}
