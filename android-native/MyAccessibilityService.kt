package com.screenreader.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.Locale
import java.util.HashSet

/**
 * خدمة الوصول الرئيسية - قارئ الشاشة السعودي
 * MyAccessibilityService - Saudi Screen Reader Accessibility Service
 *
 * هذه الخدمة تقوم بـ:
 * 1. التقاط جميع أحداث الوصول من الألعاب والتطبيقات
 * 2. استخراج النصوص من الشاشة
 * 3. تحويل النصوص إلى صوت مسموع (TTS)
 * 4. تصفية النصوص المتكررة
 * 5. تطبيق وصف درامي للأحداث
 */
class MyAccessibilityService : AccessibilityService(), TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "MyAccessibilityService"
        private var instance: MyAccessibilityService? = null

        fun getInstance(): MyAccessibilityService? = instance
    }

    private var tts: TextToSpeech? = null
    private val lastSpokenTexts = HashSet<String>()
    private var isServiceRunning = false
    private var lastEventTime = 0L

    /**
     * يتم استدعاء هذه الدالة عند بدء الخدمة
     */
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d(TAG, "✅ تم توصيل الخدمة بنجاح")

        instance = this
        isServiceRunning = true

        // تهيئة محرك النطق (TTS)
        tts = TextToSpeech(this, this)

        // إعداد معلومات الخدمة
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN
            notificationTimeout = 100
            flags = AccessibilityServiceInfo.FLAG_REPORT_NOTIFICATION_STATE or
                    AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }

        serviceInfo = info

        // تشغيل الخدمة
        startService()
    }

    /**
     * يتم استدعاء هذه الدالة عند حدوث حدث وصول
     * هذا هو القلب النابض للخدمة - حيث يتم التقاط كل شيء يحدث على الشاشة
     */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // منع الأحداث المتكررة بسرعة
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastEventTime < 100) return
        lastEventTime = currentTime

        try {
            when (event.eventType) {
                AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
                AccessibilityEvent.TYPE_VIEW_FOCUSED,
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
                AccessibilityEvent.TYPE_ANNOUNCEMENT -> {
                    handleTextEvent(event)
                }
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    Log.d(TAG, "🪟 تغيير حالة النافذة: ${event.className}")
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ خطأ في معالجة الحدث: ${e.message}", e)
        }
    }

    /**
     * معالجة أحداث النصوص والتقاطها
     */
    private fun handleTextEvent(event: AccessibilityEvent) {
        val texts = mutableListOf<String>()

        // استخراج النصوص من الحدث مباشرة
        for (text in event.text) {
            if (text != null && text.isNotEmpty()) {
                texts.add(text.toString())
            }
        }

        // استخراج النصوص من ContentDescription
        if (event.contentDescription != null && event.contentDescription.isNotEmpty()) {
            texts.add(event.contentDescription.toString())
        }

        // استخراج النصوص من شجرة الوصول (Accessibility Tree)
        val rootNode = rootInActiveWindow
        if (rootNode != null) {
            extractTextsFromNode(rootNode, texts)
        }

        // تصفية ونطق النصوص
        for (text in texts) {
            if (text.isNotEmpty() && !lastSpokenTexts.contains(text)) {
                speakText(text)
                lastSpokenTexts.add(text)

                // تنظيف الذاكرة من النصوص القديمة
                if (lastSpokenTexts.size > 100) {
                    lastSpokenTexts.clear()
                }
            }
        }
    }

    /**
     * استخراج النصوص من شجرة الوصول بشكل متكرر
     */
    private fun extractTextsFromNode(node: AccessibilityNodeInfo, texts: MutableList<String>) {
        try {
            // استخراج النص من العقدة الحالية
            if (node.text != null && node.text.isNotEmpty()) {
                texts.add(node.text.toString())
            }

            // استخراج ContentDescription
            if (node.contentDescription != null && node.contentDescription.isNotEmpty()) {
                texts.add(node.contentDescription.toString())
            }

            // المرور على الأطفال (Children)
            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    extractTextsFromNode(child, texts)
                    child.recycle()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ خطأ في استخراج النصوص: ${e.message}")
        }
    }

    /**
     * تحويل النص إلى صوت مسموع
     */
    private fun speakText(text: String) {
        if (tts == null || !tts!!.isSpeaking) {
            Log.d(TAG, "🔊 نطق: $text")

            // تطبيق وصف درامي إذا كان النص يحتوي على كلمات معينة
            val dramaticText = applyDramaticDescription(text)

            tts?.speak(
                dramaticText,
                TextToSpeech.QUEUE_ADD,
                null
            )
        }
    }

    /**
     * تطبيق وصف درامي على النص
     */
    private fun applyDramaticDescription(text: String): String {
        return when {
            text.contains("win", ignoreCase = true) || text.contains("فوز", ignoreCase = true) ->
                "🎉 رائع جداً! $text"
            text.contains("lose", ignoreCase = true) || text.contains("خسارة", ignoreCase = true) ->
                "⚠️ انتبه! $text"
            text.contains("enemy", ignoreCase = true) || text.contains("عدو", ignoreCase = true) ->
                "⚔️ حذر! $text"
            text.contains("health", ignoreCase = true) || text.contains("صحة", ignoreCase = true) ->
                "💚 الصحة: $text"
            else -> text
        }
    }

    /**
     * يتم استدعاء هذه الدالة عند تهيئة محرك النطق
     */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.d(TAG, "✅ تم تهيئة محرك النطق بنجاح")

            // تعيين اللغة العربية
            val result = tts?.setLanguage(Locale("ar", "SA"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "⚠️ اللغة العربية غير مدعومة، استخدام الإنجليزية")
                tts?.language = Locale.ENGLISH
            }

            // تعيين سرعة النطق
            tts?.setSpeechRate(1.2f)

            // تشغيل رسالة ترحيب
            tts?.speak(
                "مرحباً بك في القارئ السعودي للألعاب",
                TextToSpeech.QUEUE_FLUSH,
                null
            )
        } else {
            Log.e(TAG, "❌ فشل تهيئة محرك النطق")
        }
    }

    /**
     * يتم استدعاء هذه الدالة عند إيقاف الخدمة
     */
    override fun onInterrupt() {
        Log.d(TAG, "⏸️ تم إيقاف الخدمة")
        isServiceRunning = false

        // إيقاف النطق
        tts?.stop()
    }

    /**
     * يتم استدعاء هذه الدالة عند إغلاق الخدمة
     */
    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "🛑 تم إغلاق الخدمة")

        // تحرير موارد TTS
        tts?.shutdown()
        tts = null

        // تنظيف الذاكرة
        lastSpokenTexts.clear()

        instance = null
    }

    /**
     * بدء الخدمة
     */
    private fun startService() {
        Log.d(TAG, "🚀 بدء خدمة القارئ السعودي...")
        isServiceRunning = true
    }

    /**
     * التحقق من حالة الخدمة
     */
    fun isRunning(): Boolean = isServiceRunning
}
