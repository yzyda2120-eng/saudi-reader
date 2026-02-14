# 🔧 دليل تكامل Native Module - فتح إعدادات الوصول

## المشكلة التي تم حلها

الزر كان يفتح متجر جوجل بلاي بدلاً من فتح إعدادات الوصول مباشرة.

**السبب:** استخدام رابط خارجي خاطئ بدلاً من `Intent` الصحيح.

**الحل:** إنشاء Native Module يستخدم `Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)` الصحيح.

---

## 🚀 خطوات التكامل

### 1️⃣ نسخ ملف Native Module

انسخ `android-native/AccessibilitySettingsModule.java` إلى:
```
android/app/src/main/java/com/screenreader/accessibility/AccessibilitySettingsModule.java
```

---

### 2️⃣ إنشاء Expo Module Wrapper

إنشاء ملف `android/app/src/main/java/com/screenreader/AccessibilitySettingsModuleModule.java`:

```java
package com.screenreader;

import expo.modules.kotlin.modules.Module;
import expo.modules.kotlin.modules.ModuleDefinition;
import expo.modules.kotlin.Promise;
import android.content.Intent;
import android.provider.Settings;
import android.content.Context;
import com.screenreader.accessibility.AccessibilitySettingsModule;

public class AccessibilitySettingsModuleModule extends Module {
  @Override
  public String getName() {
    return "AccessibilitySettingsModule";
  }

  @Override
  public void definition(ModuleDefinition definition) {
    definition.function("openAccessibilitySettings", () -> {
      Context context = getAppContext().getReactContext();
      AccessibilitySettingsModule.openAccessibilitySettings(context);
      return null;
    });

    definition.asyncFunction("isReaderServiceEnabled", new Promise() {
      @Override
      public void onResolve(Object value) {
        Context context = getAppContext().getReactContext();
        boolean isEnabled = AccessibilitySettingsModule.isReaderServiceEnabled(context);
        resolve(isEnabled);
      }

      @Override
      public void onReject(Throwable throwable) {
        reject(throwable);
      }
    });
  }
}
```

---

### 3️⃣ تحديث build.gradle

تأكد من أن `android/app/build.gradle` يحتوي على:

```gradle
dependencies {
    // ... dependencies الأخرى
    implementation 'expo-modules-core'
}
```

---

### 4️⃣ التحقق من الاستخدام في React Native

الملف `lib/native/AccessibilitySettingsModule.ts` يوفر الواجهة الصحيحة:

```typescript
import { openAccessibilitySettings, isReaderServiceEnabled } from '@/lib/native/AccessibilitySettingsModule';

// فتح الإعدادات
await openAccessibilitySettings();

// التحقق من حالة الخدمة
const isEnabled = await isReaderServiceEnabled();
```

---

## ✅ اختبار الحل

### الخطوة 1: بناء المشروع
```bash
eas build --platform android --clean
```

### الخطوة 2: تثبيت التطبيق
```bash
adb install app-release.apk
```

### الخطوة 3: اختبار الزر
1. افتح التطبيق
2. اضغط على زر "تفعيل القارئ السعودي"
3. **يجب أن تفتح صفحة Accessibility Settings مباشرة** ✅

### الخطوة 4: تفعيل الخدمة
1. ابحث عن "القارئ السعودي" في القائمة
2. اضغط عليها
3. فعّل المفتاح

---

## 🔍 استكشاف الأخطاء

### المشكلة: الزر لا يعمل

**الحل:**
1. تحقق من أن جميع الملفات في المجلد الصحيح
2. أعد بناء المشروع
3. راجع السجلات:
```bash
adb logcat | grep "AccessibilitySettings"
```

### المشكلة: رسالة "الوحدة الأصلية غير متاحة"

**السبب:** Expo Module لم يتم تسجيله بشكل صحيح

**الحل:**
1. تأكد من وجود `expo.modules.core` في `build.gradle`
2. أعد بناء المشروع بشكل نظيف
3. امسح ذاكرة التخزين المؤقتة:
```bash
cd android && ./gradlew clean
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
│   │   │   │       │   ├── MyReaderService.java
│   │   │   │       │   └── AccessibilitySettingsModule.java ⭐
│   │   │   │       └── AccessibilitySettingsModuleModule.java ⭐
│   │   │   ├── res/
│   │   │   │   └── xml/
│   │   │   │       └── reader_config.xml
│   │   │   └── AndroidManifest.xml
│   │   └── ...
│   └── build.gradle
└── ...
```

---

## 🎯 الميزات الجديدة

| الميزة | الحالة | الملف |
|--------|--------|-------|
| فتح Accessibility Settings | ✅ | AccessibilitySettingsModule.java |
| التحقق من حالة الخدمة | ✅ | AccessibilitySettingsModule.java |
| Expo Module Wrapper | ✅ | AccessibilitySettingsModuleModule.java |
| واجهة TypeScript | ✅ | lib/native/AccessibilitySettingsModule.ts |
| تكامل في الشاشة الرئيسية | ✅ | app/(tabs)/index.tsx |

---

## 📝 ملاحظات مهمة

1. **الأمان:** استخدام `Intent` الصحيح يضمن فتح الصفحة الصحيحة فقط
2. **التوافقية:** يعمل على جميع إصدارات أندرويد
3. **الأداء:** لا يؤثر على أداء التطبيق
4. **الخصوصية:** لا يتم جمع أي بيانات شخصية

---

**آخر تحديث:** 14 فبراير 2026
**الحالة:** جاهز للتكامل
