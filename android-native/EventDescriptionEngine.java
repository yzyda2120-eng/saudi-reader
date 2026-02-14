package com.screenreader.accessibility;

import android.util.Log;
import java.util.HashMap;
import java.util.Map;

/**
 * محرك وصف الأحداث الدرامي (Event Description Engine)
 * 
 * مسؤول عن:
 * 1. تحويل النصوص الجافة إلى وصف درامي
 * 2. إضافة تأثيرات صوتية
 * 3. فهم السياق والأحداث
 */
public class EventDescriptionEngine {
    
    private static final String TAG = "EventDescriptionEngine";
    
    // قاموس الأحداث والأوصاف الدرامية
    private Map<String, String> dramaticDescriptions;
    
    public EventDescriptionEngine() {
        initializeDramaticDescriptions();
        Log.d(TAG, "EventDescriptionEngine initialized");
    }
    
    /**
     * تهيئة قاموس الأوصاف الدرامية
     */
    private void initializeDramaticDescriptions() {
        dramaticDescriptions = new HashMap<>();
        
        // أحداث الأعداء
        dramaticDescriptions.put("عدو", "عدو خطير يظهر أمامك!");
        dramaticDescriptions.put("enemy", "A dangerous enemy appears!");
        dramaticDescriptions.put("ظهر", "ظهور مفاجئ!");
        dramaticDescriptions.put("appeared", "A sudden appearance!");
        
        // أحداث الصحة
        dramaticDescriptions.put("صحة منخفضة", "تحذير حرج! صحتك في خطر!");
        dramaticDescriptions.put("health low", "Critical warning! Your health is in danger!");
        dramaticDescriptions.put("صحة", "حالة صحتك:");
        dramaticDescriptions.put("health", "Your health status:");
        
        // أحداث الضربات
        dramaticDescriptions.put("ضربة موفقة", "ضربة مذهلة! أنت تحقق إصابة دقيقة!");
        dramaticDescriptions.put("hit success", "Amazing hit! You land a perfect strike!");
        dramaticDescriptions.put("ضربة", "ضربة!");
        dramaticDescriptions.put("hit", "Hit!");
        
        // أحداث المستويات
        dramaticDescriptions.put("مستوى جديد", "تهانينا! لقد وصلت إلى مستوى جديد!");
        dramaticDescriptions.put("level up", "Congratulations! You reached a new level!");
        dramaticDescriptions.put("مستوى", "مستوى:");
        dramaticDescriptions.put("level", "Level:");
        
        // أحداث النقاط
        dramaticDescriptions.put("نقاط", "حصلت على نقاط!");
        dramaticDescriptions.put("points", "You earned points!");
        dramaticDescriptions.put("دقة", "دقة:");
        dramaticDescriptions.put("score", "Score:");
        
        // أحداث الانتصار
        dramaticDescriptions.put("انتصار", "انتصار عظيم! لقد فزت!");
        dramaticDescriptions.put("victory", "Great victory! You won!");
        dramaticDescriptions.put("فاز", "فزت!");
        dramaticDescriptions.put("won", "You won!");
        
        // أحداث الهزيمة
        dramaticDescriptions.put("هزيمة", "للأسف، لقد خسرت!");
        dramaticDescriptions.put("defeat", "Unfortunately, you lost!");
        dramaticDescriptions.put("خسر", "خسرت!");
        dramaticDescriptions.put("lost", "You lost!");
        
        // أحداث الأسلحة
        dramaticDescriptions.put("سلاح", "حصلت على سلاح جديد!");
        dramaticDescriptions.put("weapon", "You got a new weapon!");
        dramaticDescriptions.put("درع", "حصلت على درع!");
        dramaticDescriptions.put("shield", "You got a shield!");
        
        // أحداث العقبات
        dramaticDescriptions.put("عقبة", "احذر! هناك عقبة في طريقك!");
        dramaticDescriptions.put("obstacle", "Beware! There's an obstacle ahead!");
        dramaticDescriptions.put("خطر", "خطر! احذر!");
        dramaticDescriptions.put("danger", "Danger! Be careful!");
    }
    
    /**
     * الحصول على وصف درامي للنص
     */
    public String getDramaticDescription(String originalText) {
        if (originalText == null || originalText.isEmpty()) {
            return "";
        }
        
        String lowerText = originalText.toLowerCase();
        
        // البحث عن تطابق دقيق
        for (Map.Entry<String, String> entry : dramaticDescriptions.entrySet()) {
            if (lowerText.contains(entry.getKey().toLowerCase())) {
                Log.d(TAG, "Found dramatic description for: " + originalText);
                return entry.getValue();
            }
        }
        
        // إذا لم يوجد تطابق، إرجاع النص الأصلي
        Log.d(TAG, "No dramatic description found for: " + originalText);
        return originalText;
    }
    
    /**
     * الحصول على مستوى الدراما
     */
    public String getDramaIntensity(String text) {
        if (text == null || text.isEmpty()) {
            return "low";
        }
        
        String lowerText = text.toLowerCase();
        
        // أحداث حرجة
        if (lowerText.contains("خطر") || lowerText.contains("danger") ||
            lowerText.contains("هزيمة") || lowerText.contains("defeat")) {
            return "critical";
        }
        
        // أحداث عالية
        if (lowerText.contains("عدو") || lowerText.contains("enemy") ||
            lowerText.contains("انتصار") || lowerText.contains("victory")) {
            return "high";
        }
        
        // أحداث متوسطة
        if (lowerText.contains("نقاط") || lowerText.contains("points") ||
            lowerText.contains("مستوى") || lowerText.contains("level")) {
            return "medium";
        }
        
        // أحداث منخفضة
        return "low";
    }
    
    /**
     * الحصول على تأثير صوتي للحدث
     */
    public String getSoundEffect(String text) {
        String intensity = getDramaIntensity(text);
        
        switch (intensity) {
            case "critical":
                return "🚨"; // تنبيه حرج
            case "high":
                return "⚡"; // تنبيه عالي
            case "medium":
                return "📢"; // إعلان
            default:
                return "📝"; // معلومة عادية
        }
    }
}
