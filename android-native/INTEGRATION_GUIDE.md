# دليل تكامل Accessibility Service

## 📋 نظرة عامة

هذا الدليل يشرح كيفية دمج خدمة الوصول (Accessibility Service) في مشروع Expo React Native.

## 🔧 الخطوات المطلوبة

### 1. إضافة الملفات إلى المشروع

انسخ الملفات التالية إلى مجلد `android/app/src/main/java/com/screenreader/accessibility/`:

```
ScreenReaderAccessibilityService.java
ScreenCaptureManager.java
OCRProcessor.java
TTSProcessor.java
TextFilterManager.java
EventDescriptionEngine.java
```

### 2. إنشاء ملف الإعدادات XML

أنشئ ملف `android/app/src/main/res/xml/accessibility_service_config.xml`:

```xml
<?xml version="1.0" encoding="utf-8"?>
<accessibility-service
    xmlns:android="http://schemas.android.com/apk/res/android"
    android:description="@string/accessibility_service_description"
    android:accessibilityEventTypes="typeAllMask"
    android:accessibilityFeedbackType="feedbackSpoken"
    android:accessibilityFlags="flagDefault|flagRetrieveInteractiveWindows"
    android:canRetrieveWindowContent="true"
    android:notificationTimeout="100"
    android:settingsActivity="com.screenreader.MainActivity" />
```

### 3. تحديث AndroidManifest.xml

أضف الأذونات والخدمة إلى `android/app/src/main/AndroidManifest.xml`:

```xml
<!-- الأذونات المطلوبة -->
<uses-permission android:name="android.permission.BIND_ACCESSIBILITY_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.SYSTEM_ALERT_WINDOW" />
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.CAPTURE_AUDIO_OUTPUT" />

<!-- تسجيل الخدمة -->
<service
    android:name="com.screenreader.accessibility.ScreenReaderAccessibilityService"
    android:permission="android.permission.BIND_ACCESSIBILITY_SERVICE"
    android:exported="true">
    <intent-filter>
        <action android:name="android.accessibilityservice.AccessibilityService" />
    </intent-filter>
    <meta-data
        android:name="android.accessibilityservice"
        android:resource="@xml/accessibility_service_config" />
</service>
```

### 4. إضافة السلاسل النصية

أضف إلى `android/app/src/main/res/values/strings.xml`:

```xml
<string name="accessibility_service_description">خدمة قارئ الشاشة المتقدمة للألعاب</string>
```

### 5. ربط الخدمة من React Native

أنشئ ملف `lib/services/accessibilityServiceBridge.ts`:

```typescript
import { NativeModules } from "react-native";

const AccessibilityServiceModule = NativeModules.AccessibilityService || {};

export const accessibilityService = {
  /**
   * التحقق من حالة تفعيل الخدمة
   */
  isEnabled: async (): Promise<boolean> => {
    try {
      return await AccessibilityServiceModule.isServiceEnabled?.();
    } catch (error) {
      console.error("Error checking accessibility service:", error);
      return false;
    }
  },

  /**
   * فتح صفحة إعدادات الوصول
   */
  openAccessibilitySettings: async (): Promise<void> => {
    try {
      await AccessibilityServiceModule.openAccessibilitySettings?.();
    } catch (error) {
      console.error("Error opening accessibility settings:", error);
    }
  },

  /**
   * طلب تفعيل الخدمة
   */
  requestEnable: async (): Promise<void> => {
    try {
      await AccessibilityServiceModule.requestEnable?.();
    } catch (error) {
      console.error("Error requesting service enable:", error);
    }
  },
};
```

### 6. إنشاء شاشة طلب التفعيل

أنشئ ملف `app/accessibility-request.tsx`:

```typescript
import { ScrollView, Text, View, Pressable } from "react-native";
import { ScreenContainer } from "@/components/screen-container";
import { useColors } from "@/hooks/use-colors";
import { useRouter } from "expo-router";
import { accessibilityService } from "@/lib/services/accessibilityServiceBridge";
import * as Haptics from "expo-haptics";

export default function AccessibilityRequestScreen() {
  const colors = useColors();
  const router = useRouter();

  const handleEnableService = async () => {
    await Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
    await accessibilityService.openAccessibilitySettings();
  };

  return (
    <ScreenContainer className="p-6">
      <ScrollView showsVerticalScrollIndicator={false}>
        <View className="gap-6">
          {/* رأس الصفحة */}
          <View className="items-center gap-4">
            <Text className="text-5xl">🔓</Text>
            <Text className="text-3xl font-bold text-foreground text-center">
              تفعيل الخدمة مطلوب
            </Text>
          </View>

          {/* الوصف */}
          <View className="bg-surface rounded-2xl p-6 gap-4 border border-border">
            <Text className="text-base text-foreground leading-relaxed">
              لكي يعمل تطبيق قارئ الشاشة بشكل صحيح، يجب تفعيل خدمة الوصول من إعدادات النظام.
            </Text>
            <Text className="text-sm text-muted">
              هذا يسمح للتطبيق بقراءة محتوى أي لعبة أو تطبيق على جهازك.
            </Text>
          </View>

          {/* الخطوات */}
          <View className="bg-surface rounded-2xl p-6 gap-4 border border-border">
            <Text className="text-lg font-bold text-foreground">
              خطوات التفعيل:
            </Text>
            <View className="gap-3">
              <View className="flex-row gap-3">
                <Text className="text-lg font-bold text-primary">1</Text>
                <Text className="flex-1 text-foreground">
                  اضغط على الزر أدناه لفتح إعدادات الوصول
                </Text>
              </View>
              <View className="flex-row gap-3">
                <Text className="text-lg font-bold text-primary">2</Text>
                <Text className="flex-1 text-foreground">
                  ابحث عن "قارئ الشاشة" أو "Screen Reader"
                </Text>
              </View>
              <View className="flex-row gap-3">
                <Text className="text-lg font-bold text-primary">3</Text>
                <Text className="flex-1 text-foreground">
                  فعّل الخدمة بالضغط على المفتاح
                </Text>
              </View>
              <View className="flex-row gap-3">
                <Text className="text-lg font-bold text-primary">4</Text>
                <Text className="flex-1 text-foreground">
                  عد إلى التطبيق واستمتع بقراءة الشاشة!
                </Text>
              </View>
            </View>
          </View>

          {/* الزر الرئيسي */}
          <Pressable
            onPress={handleEnableService}
            style={({ pressed }) => [
              {
                backgroundColor: colors.primary,
                paddingVertical: 16,
                borderRadius: 12,
                opacity: pressed ? 0.8 : 1,
              },
            ]}
          >
            <Text className="text-center font-bold text-background text-lg">
              فتح إعدادات الوصول
            </Text>
          </Pressable>

          {/* زر الإلغاء */}
          <Pressable
            onPress={() => router.back()}
            style={({ pressed }) => [
              {
                backgroundColor: colors.border,
                paddingVertical: 12,
                borderRadius: 8,
                opacity: pressed ? 0.8 : 1,
              },
            ]}
          >
            <Text className="text-center font-semibold text-foreground">
              الرجوع
            </Text>
          </Pressable>
        </View>
      </ScrollView>
    </ScreenContainer>
  );
}
```

## 🔐 الأذونات المطلوبة

| الإذن | الغرض |
|------|-------|
| `BIND_ACCESSIBILITY_SERVICE` | السماح بتسجيل خدمة الوصول |
| `FOREGROUND_SERVICE` | تشغيل الخدمة في الخلفية |
| `SYSTEM_ALERT_WINDOW` | النافذة العائمة |
| `RECORD_AUDIO` | تسجيل الصوت |
| `CAPTURE_AUDIO_OUTPUT` | التقاط صوت النظام |

## 🧪 الاختبار

1. **التحقق من التسجيل:**
   - انتقل إلى Settings → Accessibility
   - تحقق من وجود "Screen Reader" في القائمة

2. **التفعيل:**
   - فعّل الخدمة من قائمة الوصول
   - يجب أن تظهر رسالة تأكيد

3. **الاختبار الوظيفي:**
   - افتح لعبة أو تطبيق
   - يجب أن تسمع قراءة النصوص بصوت درامي

## 📝 ملاحظات مهمة

- الخدمة تحتاج إلى تفعيل يدوي من المستخدم
- لا يمكن تفعيلها برمجياً مباشرة لأسباب أمنية
- يجب طلب الإذن من المستخدم عند أول تشغيل
- الخدمة تعمل في الخلفية حتى بعد إغلاق التطبيق

## 🐛 استكشاف الأخطاء

**المشكلة:** الخدمة لا تظهر في قائمة الوصول
- **الحل:** تأكد من تسجيل الخدمة في AndroidManifest.xml بشكل صحيح

**المشكلة:** الخدمة تتعطل عند التفعيل
- **الحل:** تحقق من السجلات في Logcat

**المشكلة:** لا تسمع قراءة النصوص
- **الحل:** تحقق من أن TTS مثبت ومفعل على الجهاز
