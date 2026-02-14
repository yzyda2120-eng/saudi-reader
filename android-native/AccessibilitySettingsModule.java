package com.screenreader.accessibility;

import android.content.Intent;
import android.provider.Settings;
import android.content.Context;
import android.util.Log;

/**
 * وحدة فتح إعدادات الوصول (Accessibility Settings Module)
 * 
 * هذه الوحدة توفر دالة لفتح صفحة إعدادات الوصول مباشرة
 * بدلاً من استخدام روابط خارجية خاطئة
 */
public class AccessibilitySettingsModule {
    
    private static final String TAG = "AccessibilitySettingsModule";
    
    /**
     * فتح صفحة إعدادات الوصول (Accessibility Settings)
     * 
     * هذه الدالة تستخدم Intent الصحيح لفتح الصفحة
     * بدلاً من محاولة فتح روابط خارجية
     */
    public static void openAccessibilitySettings(Context context) {
        try {
            Log.d(TAG, "🔓 فتح إعدادات الوصول...");
            
            // إنشاء Intent لفتح صفحة Accessibility Settings
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            
            // التأكد من أن الـ Intent سيفتح الصفحة الصحيحة
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            // فتح الصفحة
            context.startActivity(intent);
            
            Log.d(TAG, "✅ تم فتح إعدادات الوصول بنجاح");
            
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في فتح إعدادات الوصول: " + e.getMessage(), e);
            
            // محاولة بديلة: فتح الإعدادات العامة
            try {
                Intent fallbackIntent = new Intent(Settings.ACTION_SETTINGS);
                fallbackIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(fallbackIntent);
                
                Log.d(TAG, "✅ تم فتح الإعدادات العامة كبديل");
                
            } catch (Exception fallbackError) {
                Log.e(TAG, "❌ فشل فتح الإعدادات: " + fallbackError.getMessage());
            }
        }
    }
    
    /**
     * التحقق من تفعيل خدمة القارئ السعودي
     */
    public static boolean isReaderServiceEnabled(Context context) {
        try {
            String enabledServices = Settings.Secure.getString(
                context.getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            );
            
            if (enabledServices == null) {
                return false;
            }
            
            // البحث عن اسم الخدمة في القائمة
            boolean isEnabled = enabledServices.contains("com.screenreader/.accessibility.MyReaderService");
            
            Log.d(TAG, "📋 حالة الخدمة: " + (isEnabled ? "مفعلة ✅" : "معطلة ❌"));
            
            return isEnabled;
            
        } catch (Exception e) {
            Log.e(TAG, "❌ خطأ في التحقق من حالة الخدمة: " + e.getMessage());
            return false;
        }
    }
}
