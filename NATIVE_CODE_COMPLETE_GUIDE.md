# 🔧 دليل تكامل Native Code الكامل

## 📋 الملفات المطلوبة

تم إنشاء جميع الملفات الأصلية المطلوبة في مجلد `android-native/`:

| الملف | الوصف | الموقع النهائي |
|------|-------|---------------|
| `MyAccessibilityService.kt` | الخدمة الأصلية الفعلية | `android/app/src/main/java/com/screenreader/accessibility/MyAccessibilityService.kt` |
| `AccessibilitySettingsModuleModule.kt` | Expo Module Wrapper | `android/app/src/main/java/com/screenreader/AccessibilitySettingsModuleModule.kt` |
| `accessibility_service_config.xml` | ملف إعدادات الخدمة | `android/app/src/main/res/xml/accessibility_service_config.xml` |
| `AndroidManifest_COMPLETE.xml` | ملف البيان الكامل | `android/app/src/main/AndroidManifest.xml` |

---

## 🚀 خطوات التكامل الفورية

### 1️⃣ نسخ ملفات Kotlin

```bash
# إنشاء المجلدات المطلوبة
mkdir -p android/app/src/main/java/com/screenreader/accessibility

# نسخ ملف الخدمة الأصلية
cp android-native/MyAccessibilityService.kt \
   android/app/src/main/java/com/screenreader/accessibility/MyAccessibilityService.kt

# نسخ ملف Expo Module
cp android-native/AccessibilitySettingsModuleModule.kt \
   android/app/src/main/java/com/screenreader/AccessibilitySettingsModuleModule.kt
```

### 2️⃣ إنشاء ملف XML الإعدادات

```bash
# إنشاء مجلد res/xml
mkdir -p android/app/src/main/res/xml

# نسخ ملف الإعدادات
cp android-native/accessibility_service_config.xml \
   android/app/src/main/res/xml/accessibility_service_config.xml
```

### 3️⃣ تحديث AndroidManifest.xml

افتح `android/app/src/main/AndroidManifest.xml` وأضف:

#### أ) التصريحات (Permissions)

```xml
<uses-permission android:name="android.permission.BIND_ACCESSIBILITY_SERVICE" />
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
<uses-permission android:name="android.permission.ACCESS_NOTIFICATION_POLICY" />
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
<uses-permission android:name="android.permission.READ_EXTERNAL_STORAGE" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE" />
```

#### ب) تسجيل الخدمة (داخل `<application>`)

```xml
<service
    android:name=".accessibility.MyAccessibilityService"
    android:enabled="true"
    android:exported="true"
    android:label="@string/accessibility_service_name"
    android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE">
    
    <intent-filter>
        <action android:name="android.accessibilityservice.AccessibilityService" />
    </intent-filter>
    
    <meta-data
        android:name="android.accessibilityservice"
        android:resource="@xml/accessibility_service_config" />
</service>
```

### 4️⃣ إنشاء ملف strings.xml

أضف إلى `android/app/src/main/res/values/strings.xml`:

```xml
<string name="accessibility_service_name">القارئ السعودي</string>
<string name="accessibility_service_description">قارئ شاشة ذكي للألعاب - يقرأ محتوى الشاشة بصوت واضح</string>
```

### 5️⃣ تحديث build.gradle

تأكد من أن `android/app/build.gradle` يحتوي على:

```gradle
dependencies {
    // ... dependencies الأخرى
    
    // Expo Modules
    implementation 'expo-modules-core'
    
    // Kotlin
    implementation "org.jetbrains.kotlin:kotlin-stdlib:1.8.0"
    
    // Android Core
    implementation 'androidx.core:core:1.10.1'
    implementation 'androidx.appcompat:appcompat:1.6.1'
}
```

---

## 🔍 ماذا يفعل كل ملف؟

### MyAccessibilityService.kt

**الدور:** الخدمة الأصلية الفعلية التي تقوم بـ:

1. **التقاط الأحداث** - استقبال جميع أحداث الوصول من الألعاب
2. **استخراج النصوص** - الحصول على النصوص من الشاشة
3. **تحويل إلى صوت** - استخدام TTS لنطق النصوص
4. **تصفية النصوص** - تجنب نطق نفس النص مرتين
5. **وصف درامي** - إضافة أوصاف مثيرة للأحداث

**الدوال الرئيسية:**
- `onServiceConnected()` - بدء الخدمة
- `onAccessibilityEvent()` - معالجة الأحداث
- `handleTextEvent()` - استخراج ونطق النصوص
- `speakText()` - تحويل النص إلى صوت
- `applyDramaticDescription()` - إضافة وصف درامي

### AccessibilitySettingsModuleModule.kt

**الدور:** ربط Native Code مع React Native

1. **فتح الإعدادات** - فتح صفحة Accessibility Settings
2. **التحقق من الحالة** - معرفة ما إذا كانت الخدمة مفعلة
3. **توفير معلومات** - إرسال بيانات الخدمة إلى React

**الدوال الرئيسية:**
- `openAccessibilitySettings()` - فتح الإعدادات
- `isReaderServiceEnabled()` - التحقق من التفعيل
- `getServiceInfo()` - الحصول على معلومات الخدمة

### accessibility_service_config.xml

**الدور:** إخبار نظام أندرويد عن قدرات الخدمة

**الخصائص المهمة:**
- `canRetrieveWindowContent="true"` - السماح بقراءة محتوى الشاشة
- `accessibilityEventTypes="typeAllMask"` - استقبال جميع الأحداث
- `accessibilityFeedbackType="feedbackSpoken"` - نطق صوتي

---

## ✅ اختبار التكامل

### الخطوة 1: بناء المشروع

```bash
cd android
./gradlew clean build
```

### الخطوة 2: تثبيت التطبيق

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### الخطوة 3: التحقق من ظهور الخدمة

1. افتح **الإعدادات** → **إمكانية الوصول** (Accessibility)
2. ابحث عن **"القارئ السعودي"**
3. يجب أن تظهر الخدمة في القائمة ✅

### الخطوة 4: تفعيل الخدمة

1. اضغط على **"القارئ السعودي"**
2. فعّل المفتاح
3. اضغط **"السماح"** في رسالة التأكيد

### الخطوة 5: اختبار الخدمة

1. افتح لعبة أو تطبيق
2. يجب أن تسمع صوتاً يقرأ محتوى الشاشة ✅

---

## 🐛 استكشاف الأخطاء

### المشكلة: الخدمة لا تظهر في قائمة الوصول

**الأسباب المحتملة:**
1. ملف `accessibility_service_config.xml` غير موجود
2. الخدمة غير مسجلة في `AndroidManifest.xml`
3. `android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"` غير موجود

**الحل:**
```bash
# تحقق من وجود الملف
ls -la android/app/src/main/res/xml/accessibility_service_config.xml

# تحقق من وجود الخدمة في Manifest
grep -n "MyAccessibilityService" android/app/src/main/AndroidManifest.xml

# أعد بناء المشروع
./gradlew clean build
```

### المشكلة: الزر لا يفتح الإعدادات

**السبب:** `AccessibilitySettingsModuleModule.kt` غير مسجل

**الحل:**
1. تأكد من وجود الملف في المجلد الصحيح
2. تأكد من أن `expo.modules.core` موجود في `build.gradle`
3. أعد بناء المشروع

### المشكلة: لا يوجد صوت عند فتح اللعبة

**الأسباب المحتملة:**
1. TTS غير مفعل
2. الخدمة معطلة
3. صوت الهاتف مكتوم

**الحل:**
```bash
# تحقق من السجلات
adb logcat | grep "MyAccessibilityService"

# تأكد من تفعيل الخدمة
adb shell settings get secure enabled_accessibility_services
```

---

## 📊 هيكل الملفات النهائي

```
android/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/screenreader/
│   │   │   │       ├── accessibility/
│   │   │   │       │   └── MyAccessibilityService.kt ⭐
│   │   │   │       └── AccessibilitySettingsModuleModule.kt ⭐
│   │   │   ├── res/
│   │   │   │   ├── xml/
│   │   │   │   │   └── accessibility_service_config.xml ⭐
│   │   │   │   ├── values/
│   │   │   │   │   └── strings.xml (تحديث)
│   │   │   │   └── ...
│   │   │   └── AndroidManifest.xml (تحديث) ⭐
│   │   └── ...
│   ├── build.gradle (تحديث)
│   └── ...
└── ...
```

---

## 🎯 الميزات المطبقة

| الميزة | الحالة | الملف |
|--------|--------|-------|
| التقاط أحداث الوصول | ✅ | MyAccessibilityService.kt |
| استخراج النصوص | ✅ | MyAccessibilityService.kt |
| تحويل إلى صوت (TTS) | ✅ | MyAccessibilityService.kt |
| تصفية النصوص المتكررة | ✅ | MyAccessibilityService.kt |
| وصف درامي للأحداث | ✅ | MyAccessibilityService.kt |
| فتح إعدادات الوصول | ✅ | AccessibilitySettingsModuleModule.kt |
| التحقق من حالة الخدمة | ✅ | AccessibilitySettingsModuleModule.kt |
| ربط مع React Native | ✅ | AccessibilitySettingsModuleModule.kt |

---

## 📝 ملاحظات مهمة

1. **Package Name:** تأكد من استبدال `com.screenreader` بـ package name الفعلي
2. **Kotlin Version:** تأكد من توافق إصدار Kotlin مع مشروعك
3. **API Level:** الحد الأدنى API Level هو 21
4. **Permissions:** جميع التصريحات مطلوبة لتشغيل الخدمة بشكل صحيح
5. **TTS:** تأكد من تثبيت محرك TTS على الجهاز

---

## 🔗 الموارد المفيدة

- [Android Accessibility Documentation](https://developer.android.com/guide/topics/ui/accessibility)
- [Expo Modules Documentation](https://docs.expo.dev/modules/overview/)
- [Android TextToSpeech API](https://developer.android.com/reference/android/speech/tts/TextToSpeech)

---

**آخر تحديث:** 14 فبراير 2026
**الحالة:** جاهز للتكامل الفوري
