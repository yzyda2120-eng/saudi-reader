package com.screenreader

import android.content.Intent
import android.provider.Settings
import android.util.Log
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition
import expo.modules.kotlin.Promise

/**
 * Expo Module - إعدادات الوصول
 * AccessibilitySettingsModuleModule
 *
 * هذا الملف يربط Native Code مع React Native
 * ويوفر واجهة TypeScript نظيفة لفتح إعدادات الوصول
 */
class AccessibilitySettingsModuleModule : Module() {
    override fun definition() = ModuleDefinition {
        Name("AccessibilitySettingsModule")

        /**
         * فتح صفحة إعدادات الوصول مباشرة
         *
         * الاستخدام من React:
         * ```typescript
         * import { openAccessibilitySettings } from '@/lib/native/AccessibilitySettingsModule';
         * await openAccessibilitySettings();
         * ```
         */
        AsyncFunction("openAccessibilitySettings") { promise: Promise ->
            try {
                Log.d("AccessibilityModule", "🔓 جاري فتح إعدادات الوصول...")

                val context = appContext.reactContext ?: run {
                    promise.reject("NO_CONTEXT", "لا يمكن الوصول إلى السياق")
                    return@AsyncFunction
                }

                // إنشاء Intent لفتح صفحة Accessibility Settings
                val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }

                // فتح الصفحة
                context.startActivity(intent)

                Log.d("AccessibilityModule", "✅ تم فتح إعدادات الوصول بنجاح")
                promise.resolve(true)

            } catch (e: Exception) {
                Log.e("AccessibilityModule", "❌ خطأ في فتح إعدادات الوصول: ${e.message}", e)

                // محاولة بديلة: فتح الإعدادات العامة
                try {
                    val context = appContext.reactContext ?: run {
                        promise.reject("NO_CONTEXT", "لا يمكن الوصول إلى السياق")
                        return@AsyncFunction
                    }

                    val fallbackIntent = Intent(Settings.ACTION_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }

                    context.startActivity(fallbackIntent)
                    Log.d("AccessibilityModule", "✅ تم فتح الإعدادات العامة كبديل")
                    promise.resolve(true)

                } catch (fallbackError: Exception) {
                    Log.e("AccessibilityModule", "❌ فشل فتح الإعدادات: ${fallbackError.message}")
                    promise.reject("OPEN_SETTINGS_FAILED", fallbackError.message ?: "فشل فتح الإعدادات")
                }
            }
        }

        /**
         * التحقق من تفعيل خدمة القارئ السعودي
         *
         * الاستخدام من React:
         * ```typescript
         * import { isReaderServiceEnabled } from '@/lib/native/AccessibilitySettingsModule';
         * const isEnabled = await isReaderServiceEnabled();
         * ```
         */
        AsyncFunction("isReaderServiceEnabled") { promise: Promise ->
            try {
                val context = appContext.reactContext ?: run {
                    promise.reject("NO_CONTEXT", "لا يمكن الوصول إلى السياق")
                    return@AsyncFunction
                }

                val enabledServices = Settings.Secure.getString(
                    context.contentResolver,
                    Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
                ) ?: ""

                // البحث عن اسم الخدمة في القائمة
                val isEnabled = enabledServices.contains("com.screenreader/.accessibility.MyAccessibilityService")

                Log.d("AccessibilityModule", "📋 حالة الخدمة: ${if (isEnabled) "مفعلة ✅" else "معطلة ❌"}")

                promise.resolve(isEnabled)

            } catch (e: Exception) {
                Log.e("AccessibilityModule", "❌ خطأ في التحقق من حالة الخدمة: ${e.message}")
                promise.reject("CHECK_STATUS_FAILED", e.message ?: "فشل التحقق من الحالة")
            }
        }

        /**
         * الحصول على معلومات الخدمة
         */
        Function("getServiceInfo") {
            mapOf(
                "name" to "القارئ السعودي",
                "description" to "قارئ شاشة ذكي للألعاب",
                "version" to "1.0.0",
                "isRunning" to isServiceRunning()
            )
        }
    }

    /**
     * التحقق من حالة الخدمة
     */
    private fun isServiceRunning(): Boolean {
        return try {
            val context = appContext.reactContext ?: return false
            val enabledServices = Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ) ?: ""

            enabledServices.contains("com.screenreader/.accessibility.MyAccessibilityService")
        } catch (e: Exception) {
            Log.e("AccessibilityModule", "❌ خطأ في التحقق: ${e.message}")
            false
        }
    }
}
