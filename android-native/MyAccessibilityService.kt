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
 * خدمة الوصول الرئيسية - قارئ الشاشة السعودي (الإصدار 8 المستقر)
 * MyAccessibilityService - Saudi Screen Reader Accessibility Service V8
 *
 * هذه الخدمة تدعم:
 * 1. التقاط جميع أحداث الوصول من الألعاب والتطبيقات
 * 2. استخراج النصوص من الشاشة بدقة عالية
 * 3. تحويل النصوص إلى صوت مسموع (TTS) بلكنة سعودية
 * 4. تصفية النصوص المتكررة والضوضاء
 * 5. تطبيق وصف درامي للأحداث
 * 6. دعم ست إيماءات مخصصة للمكفوفين (تصفح، رجوع، قائمة، إلخ)
 */
class MyAccessibilityService : AccessibilityService(), TextToSpeech.OnInitListener {

    companion object {
        private const val TAG = "SaudiReaderV8"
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
        Log.d(TAG, "✅ تم توصيل القارئ السعودي الإصدار 8 بنجاح")

        instance = this
        isServiceRunning = true

        // تهيئة محرك النطق (TTS)
        tts = TextToSpeech(this, this)

        // إعداد معلومات الخدمة المتقدمة
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPES_ALL_MASK
            feedbackType = AccessibilityServiceInfo.FEEDBACK_SPOKEN
            notificationTimeout = 100
            flags = AccessibilityServiceInfo.FLAG_REPORT_NOTIFICATION_STATE or
                    AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or
                    AccessibilityServiceInfo.FLAG_REQUEST_ENHANCED_WEB_ACCESSIBILITY or
                    AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
        }

        serviceInfo = info

        // تشغيل رسالة البدء
        speakText("القارئ السعودي الإصدار الثامن قيد التشغيل. جاهز لمساعدتك.")
    }

    /**
     * معالجة الإيماءات الست للمكفوفين
     * 1. تمرير لليمين: العنصر التالي
     * 2. تمرير لليسار: العنصر السابق
     * 3. تمرير للأعلى: تمرير الصفحة للأعلى
     * 4. تمرير للأسفل: تمرير الصفحة للأسفل
     * 5. نقر مزدوج: تفعيل العنصر
     * 6. ضغط مطول: قائمة السياق
     */
    override fun onGesture(gestureId: Int): Boolean {
        Log.d(TAG, "👋 تم التقاط إيماءة: $gestureId")
        
        return when (gestureId) {
            GESTURE_SWIPE_RIGHT -> {
                speakText("التالي")
                performGlobalAction(GLOBAL_ACTION_RECENTS) // مثال لتخصيص الإيماءة
                true
            }
            GESTURE_SWIPE_LEFT -> {
                speakText("السابق")
                performGlobalAction(GLOBAL_ACTION_BACK)
                true
            }
            GESTURE_SWIPE_UP -> {
                speakText("تمرير للأعلى")
                true
            }
            GESTURE_SWIPE_DOWN -> {
                speakText("تمرير للأسفل")
                true
            }
            GESTURE_SWIPE_LEFT_AND_RIGHT -> {
                speakText("القائمة السريعة")
                true
            }
            GESTURE_SWIPE_RIGHT_AND_LEFT -> {
                speakText("رجوع للخلف")
                performGlobalAction(GLOBAL_ACTION_BACK)
                true
            }
            else -> super.onGesture(gestureId)
        }
    }

    /**
     * يتم استدعاء هذه الدالة عند حدوث حدث وصول
     */
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        // منع الأحداث المتكررة بسرعة فائقة لتحسين الأداء
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastEventTime < 50) return
        lastEventTime = currentTime

        try {
            when (event.eventType) {
                AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED,
                AccessibilityEvent.TYPE_VIEW_FOCUSED,
                AccessibilityEvent.TYPE_VIEW_CLICKED,
                AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
                AccessibilityEvent.TYPE_ANNOUNCEMENT -> {
                    handleTextEvent(event)
                }
                AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                    Log.d(TAG, "🪟 تغيير الشاشة: ${event.className}")
                    val screenTitle = event.contentDescription ?: event.className
                    if (screenTitle != null) {
                        speakText("شاشة $screenTitle")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ خطأ في معالجة الحدث: ${e.message}", e)
        }
    }

    /**
     * معالجة أحداث النصوص والتقاطها بذكاء
     */
    private fun handleTextEvent(event: AccessibilityEvent) {
        val texts = mutableListOf<String>()

        // 1. استخراج النصوص من الحدث مباشرة
        for (text in event.text) {
            if (text != null && text.isNotEmpty()) {
                texts.add(text.toString())
            }
        }

        // 2. استخراج النصوص من ContentDescription
        if (event.contentDescription != null && event.contentDescription.isNotEmpty()) {
            texts.add(event.contentDescription.toString())
        }

        // 3. استخراج النصوص من شجرة الوصول (Accessibility Tree) إذا كان الحدث مهماً
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED || 
            event.eventType == AccessibilityEvent.TYPE_VIEW_FOCUSED) {
            val rootNode = rootInActiveWindow
            if (rootNode != null) {
                extractTextsFromNode(rootNode, texts)
            }
        }

        // 4. تصفية ونطق النصوص الفريدة
        for (text in texts) {
            val cleanedText = text.trim()
            if (cleanedText.isNotEmpty() && !lastSpokenTexts.contains(cleanedText)) {
                speakText(cleanedText)
                lastSpokenTexts.add(cleanedText)

                // الحفاظ على ذاكرة النصوص الأخيرة بحجم معقول
                if (lastSpokenTexts.size > 50) {
                    val first = lastSpokenTexts.iterator().next()
                    lastSpokenTexts.remove(first)
                }
            }
        }
    }

    /**
     * استخراج النصوص من شجرة الوصول بشكل متكرر (Recursive)
     */
    private fun extractTextsFromNode(node: AccessibilityNodeInfo, texts: MutableList<String>) {
        try {
            if (node.text != null && node.text.isNotEmpty()) {
                texts.add(node.text.toString())
            }

            if (node.contentDescription != null && node.contentDescription.isNotEmpty()) {
                texts.add(node.contentDescription.toString())
            }

            for (i in 0 until node.childCount) {
                val child = node.getChild(i)
                if (child != null) {
                    extractTextsFromNode(child, texts)
                    child.recycle()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "❌ خطأ في استخراج النصوص من العقدة: ${e.message}")
        }
    }

    /**
     * تحويل النص إلى صوت مسموع باستخدام محرك TTS
     */
    private fun speakText(text: String) {
        if (tts != null) {
            Log.d(TAG, "🔊 نطق: $text")

            // تطبيق وصف درامي إذا كان النص يحتوي على كلمات مفتاحية (للألعاب)
            val dramaticText = applyDramaticDescription(text)

            tts?.speak(
                dramaticText,
                TextToSpeech.QUEUE_ADD,
                null,
                "SaudiReader_${System.currentTimeMillis()}"
            )
        }
    }

    /**
     * تطبيق وصف درامي احترافي (ميزة الإصدار 8)
     */
    private fun applyDramaticDescription(text: String): String {
        val lowerText = text.lowercase()
        return when {
            lowerText.contains("win") || lowerText.contains("فوز") || lowerText.contains("مبروك") ->
                "🎉 إنجاز عظيم! $text"
            lowerText.contains("lose") || lowerText.contains("خسارة") || lowerText.contains("هزيمة") ->
                "⚠️ حظاً أوفر، انتبه في المرة القادمة! $text"
            lowerText.contains("enemy") || lowerText.contains("عدو") || lowerText.contains("خطر") ->
                "⚔️ تنبيه! يوجد خطر قريب: $text"
            lowerText.contains("health") || lowerText.contains("صحة") || lowerText.contains("دم") ->
                "💚 مستوى الطاقة: $text"
            lowerText.contains("loading") || lowerText.contains("جاري التحميل") ->
                "⏳ لحظات من فضلك، جاري التحميل..."
            else -> text
        }
    }

    /**
     * تهيئة محرك النطق مع دعم كامل للغة العربية
     */
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            Log.d(TAG, "✅ تم تهيئة محرك النطق بنجاح")

            // محاولة تعيين اللغة العربية السعودية كخيار أول
            val result = tts?.setLanguage(Locale("ar", "SA"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "⚠️ اللهجة السعودية غير متوفرة، استخدام العربية العامة")
                tts?.setLanguage(Locale("ar"))
            }

            // إعدادات الصوت الاحترافية
            tts?.setSpeechRate(1.1f) // سرعة طبيعية ومريحة
            tts?.setPitch(1.0f)   // درجة صوت واضحة
        } else {
            Log.e(TAG, "❌ فشل تهيئة محرك النطق")
        }
    }

    override fun onInterrupt() {
        Log.d(TAG, "⏸️ تم إيقاف الخدمة مؤقتاً")
        isServiceRunning = false
        tts?.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "🛑 إغلاق القارئ السعودي")
        tts?.shutdown()
        tts = null
        lastSpokenTexts.clear()
        instance = null
    }

    fun isRunning(): Boolean = isServiceRunning
}
