import { ScrollView, Text, View, Pressable, Alert } from "react-native";
import { ScreenContainer } from "@/components/screen-container";
import { useColors } from "@/hooks/use-colors";
import * as Haptics from "expo-haptics";
import { useEffect, useState } from "react";
import { openAccessibilitySettings, isReaderServiceEnabled } from "@/lib/native/AccessibilitySettingsModule";

/**
 * الشاشة الرئيسية - القارئ السعودي
 * Main Screen - Saudi Screen Reader
 */
export default function HomeScreen() {
  const colors = useColors();
  const [isServiceEnabled, setIsServiceEnabled] = useState(false);

  useEffect(() => {
    // التحقق من حالة الخدمة عند فتح التطبيق
    checkServiceStatus();
  }, []);

  const checkServiceStatus = async () => {
    try {
      const enabled = await isReaderServiceEnabled();
      setIsServiceEnabled(enabled);
      console.log("📋 حالة الخدمة:", enabled ? "مفعلة ✅" : "معطلة ❌");
    } catch (error) {
      console.error("❌ خطأ في التحقق من حالة الخدمة:", error);
      setIsServiceEnabled(false);
    }
  };

  const handleEnableReader = async () => {
    await Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Medium);

    try {
      console.log("🚀 جاري فتح إعدادات الوصول...");
      // استخدام Native Module لفتح الإعدادات بشكل صحيح
      await openAccessibilitySettings();
      console.log("✅ تم فتح إعدادات الوصول بنجاح");
    } catch (error) {
      console.error("❌ خطأ في فتح الإعدادات:", error);
      Alert.alert(
        "خطأ",
        "لم نتمكن من فتح الإعدادات. يرجى الانتقال يدوياً إلى:\nالإعدادات → إمكانية الوصول → القارئ السعودي"
      );
    }
  };

  const handleOpenSettings = async () => {
    await Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
    // سيتم التنقل إلى شاشة الإعدادات
  };

  return (
    <ScreenContainer className="p-6">
      <ScrollView showsVerticalScrollIndicator={false} contentContainerStyle={{ flexGrow: 1 }}>
        <View className="gap-8">
          {/* رأس الصفحة - الشعار والعنوان */}
          <View className="items-center gap-4 py-6">
            <Text className="text-6xl">📖</Text>
            <Text className="text-4xl font-bold text-foreground text-center">
              القارئ السعودي
            </Text>
            <Text className="text-lg text-muted text-center">
              قارئ شاشة ذكي للألعاب
            </Text>
          </View>

          {/* حالة الخدمة */}
          <View
            className="rounded-2xl p-6 border-2"
            style={{
              backgroundColor: colors.surface,
              borderColor: isServiceEnabled ? colors.success : colors.warning,
            }}
          >
            <View className="flex-row items-center gap-3 mb-3">
              <Text className="text-2xl">
                {isServiceEnabled ? "✅" : "⚠️"}
              </Text>
              <Text className="flex-1 text-lg font-bold text-foreground">
                حالة الخدمة
              </Text>
            </View>
            <Text
              className="text-base"
              style={{
                color: isServiceEnabled ? colors.success : colors.warning,
              }}
            >
              {isServiceEnabled
                ? "الخدمة مفعلة وجاهزة للعمل"
                : "الخدمة غير مفعلة - اضغط الزر أدناه للتفعيل"}
            </Text>
          </View>

          {/* الزر الرئيسي - تفعيل القارئ */}
          <Pressable
            onPress={handleEnableReader}
            style={({ pressed }) => [
              {
                backgroundColor: colors.primary,
                paddingVertical: 18,
                paddingHorizontal: 24,
                borderRadius: 14,
                opacity: pressed ? 0.85 : 1,
                transform: [{ scale: pressed ? 0.98 : 1 }],
              },
            ]}
          >
            <View className="items-center gap-2">
              <Text className="text-2xl">🚀</Text>
              <Text className="text-center font-bold text-background text-lg">
                تفعيل القارئ السعودي
              </Text>
              <Text className="text-center text-sm text-background opacity-90">
                انقر هنا لفتح إعدادات الوصول
              </Text>
            </View>
          </Pressable>

          {/* معلومات مهمة */}
          <View className="bg-surface rounded-2xl p-6 border border-border gap-4">
            <Text className="text-lg font-bold text-foreground">📋 خطوات التفعيل:</Text>

            <View className="gap-3">
              <View className="flex-row gap-3">
                <View
                  className="w-8 h-8 rounded-full items-center justify-center"
                  style={{ backgroundColor: colors.primary }}
                >
                  <Text className="text-white font-bold">1</Text>
                </View>
                <Text className="flex-1 text-foreground pt-1">
                  اضغط على زر "تفعيل القارئ السعودي"
                </Text>
              </View>

              <View className="flex-row gap-3">
                <View
                  className="w-8 h-8 rounded-full items-center justify-center"
                  style={{ backgroundColor: colors.primary }}
                >
                  <Text className="text-white font-bold">2</Text>
                </View>
                <Text className="flex-1 text-foreground pt-1">
                  ابحث عن "القارئ السعودي" في قائمة الخدمات
                </Text>
              </View>

              <View className="flex-row gap-3">
                <View
                  className="w-8 h-8 rounded-full items-center justify-center"
                  style={{ backgroundColor: colors.primary }}
                >
                  <Text className="text-white font-bold">3</Text>
                </View>
                <Text className="flex-1 text-foreground pt-1">
                  اضغط على المفتاح لتفعيل الخدمة
                </Text>
              </View>

              <View className="flex-row gap-3">
                <View
                  className="w-8 h-8 rounded-full items-center justify-center"
                  style={{ backgroundColor: colors.primary }}
                >
                  <Text className="text-white font-bold">4</Text>
                </View>
                <Text className="flex-1 text-foreground pt-1">
                  عد إلى التطبيق واستمتع بقراءة الشاشة!
                </Text>
              </View>
            </View>
          </View>

          {/* المميزات */}
          <View className="bg-surface rounded-2xl p-6 border border-border gap-4">
            <Text className="text-lg font-bold text-foreground">✨ المميزات:</Text>

            <View className="gap-2">
              <View className="flex-row gap-3">
                <Text className="text-xl">🎮</Text>
                <Text className="flex-1 text-foreground">
                  قراءة نصوص الألعاب تلقائياً
                </Text>
              </View>

              <View className="flex-row gap-3">
                <Text className="text-xl">🎬</Text>
                <Text className="flex-1 text-foreground">
                  أوصاف درامية مثيرة للأحداث
                </Text>
              </View>

              <View className="flex-row gap-3">
                <Text className="text-xl">🌍</Text>
                <Text className="flex-1 text-foreground">
                  دعم اللغة العربية والإنجليزية
                </Text>
              </View>

              <View className="flex-row gap-3">
                <Text className="text-xl">⚡</Text>
                <Text className="flex-1 text-foreground">
                  استجابة فورية (Low Latency)
                </Text>
              </View>

              <View className="flex-row gap-3">
                <Text className="text-xl">🔧</Text>
                <Text className="flex-1 text-foreground">
                  إعدادات قابلة للتخصيص
                </Text>
              </View>
            </View>
          </View>

          {/* زر الإعدادات */}
          <Pressable
            onPress={handleOpenSettings}
            style={({ pressed }) => [
              {
                backgroundColor: colors.border,
                paddingVertical: 14,
                borderRadius: 10,
                opacity: pressed ? 0.8 : 1,
              },
            ]}
          >
            <Text className="text-center font-semibold text-foreground">
              ⚙️ الإعدادات
            </Text>
          </Pressable>

          {/* تذكير مهم */}
          <View className="bg-warning/10 rounded-2xl p-4 border border-warning gap-2">
            <Text className="font-bold text-warning">⚠️ ملاحظة مهمة:</Text>
            <Text className="text-sm text-foreground">
              يجب تفعيل الخدمة من إعدادات النظام لكي تعمل بشكل صحيح. هذا إجراء أمني من أندرويد.
            </Text>
          </View>
        </View>
      </ScrollView>
    </ScreenContainer>
  );
}
