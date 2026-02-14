import { ScrollView, Text, View, TouchableOpacity, Pressable } from "react-native";
import { ScreenContainer } from "@/components/screen-container";
import { useScreenReader } from "@/hooks/use-screen-reader";
import { useColors } from "@/hooks/use-colors";
import { useState, useEffect } from "react";
import * as Haptics from "expo-haptics";

/**
 * الشاشة الرئيسية - قارئ الشاشة للألعاب
 */
export default function HomeScreen() {
  const { state, toggle, getStatistics } = useScreenReader();
  const colors = useColors();
  const [stats, setStats] = useState(getStatistics());

  useEffect(() => {
    if (state.isRunning) {
      const interval = setInterval(() => {
        setStats(getStatistics());
      }, 1000);
      return () => clearInterval(interval);
    }
  }, [state.isRunning, getStatistics]);

  const handleToggle = async () => {
    await Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Medium);
    toggle();
  };

  return (
    <ScreenContainer className="p-6">
      <ScrollView contentContainerStyle={{ flexGrow: 1 }} showsVerticalScrollIndicator={false}>
        <View className="flex-1 gap-8">
          {/* رأس التطبيق */}
          <View className="items-center gap-3">
            <Text className="text-4xl font-bold text-foreground">
              🎮 قارئ الشاشة
            </Text>
            <Text className="text-base text-muted text-center">
              Screen Reader for Games
            </Text>
            <Text className="text-sm text-muted text-center">
              اختبر الألعاب بطريقة جديدة
            </Text>
          </View>

          {/* حالة الخدمة */}
          <View className="bg-surface rounded-2xl p-6 gap-4 border border-border">
            <View className="flex-row items-center justify-between">
              <Text className="text-lg font-semibold text-foreground">
                حالة الخدمة
              </Text>
              <View
                className={`w-3 h-3 rounded-full ${
                  state.isRunning ? "bg-success" : "bg-muted"
                }`}
              />
            </View>
            <Text className="text-base text-muted">
              {state.isRunning ? "✅ مفعلة" : "⏸️ معطلة"}
            </Text>
          </View>

          {/* زر التشغيل/الإيقاف الرئيسي */}
          <Pressable
            onPress={handleToggle}
            style={({ pressed }) => [
              {
                backgroundColor: state.isRunning ? colors.error : colors.primary,
                transform: [{ scale: pressed ? 0.97 : 1 }],
              },
            ]}
            className="rounded-full py-6 items-center justify-center shadow-lg"
          >
            <Text className="text-2xl font-bold text-background">
              {state.isRunning ? "⏹️ إيقاف" : "▶️ تشغيل"}
            </Text>
            <Text className="text-sm text-background mt-2 opacity-90">
              {state.isRunning ? "اضغط لإيقاف القراءة" : "اضغط لبدء القراءة"}
            </Text>
          </Pressable>

          {/* النص المستخرج الحالي */}
          {state.currentText && (
            <View className="bg-surface rounded-2xl p-6 gap-3 border border-primary/50">
              <Text className="text-sm font-semibold text-muted">
                النص المستخرج:
              </Text>
              <Text className="text-base text-foreground leading-relaxed">
                {state.currentText}
              </Text>
            </View>
          )}

          {/* الوصف الدرامي */}
          {state.dramaticText && (
            <View className="bg-primary/10 rounded-2xl p-6 gap-3 border border-primary">
              <Text className="text-sm font-semibold text-primary">
                🎬 الوصف الدرامي:
              </Text>
              <Text className="text-base text-foreground leading-relaxed italic">
                "{state.dramaticText}"
              </Text>
            </View>
          )}

          {/* الإحصائيات */}
          {state.isRunning && (
            <View className="bg-surface rounded-2xl p-6 gap-4 border border-border">
              <Text className="text-lg font-semibold text-foreground mb-2">
                📊 الإحصائيات
              </Text>
              
              <View className="flex-row justify-between items-center py-3 border-b border-border">
                <Text className="text-muted">عدد الالتقاطات:</Text>
                <Text className="text-foreground font-semibold">
                  {stats.captureCount}
                </Text>
              </View>

              <View className="flex-row justify-between items-center py-3 border-b border-border">
                <Text className="text-muted">الوقت المنقضي:</Text>
                <Text className="text-foreground font-semibold">
                  {stats.elapsedTime}s
                </Text>
              </View>

              <View className="flex-row justify-between items-center py-3">
                <Text className="text-muted">الالتقاطات/الثانية:</Text>
                <Text className="text-foreground font-semibold">
                  {stats.capturesPerSecond}
                </Text>
              </View>
            </View>
          )}

          {/* رسالة الخطأ */}
          {state.errorMessage && (
            <View className="bg-error/10 rounded-2xl p-6 gap-2 border border-error">
              <Text className="text-sm font-semibold text-error">
                ⚠️ خطأ:
              </Text>
              <Text className="text-sm text-error">
                {state.errorMessage}
              </Text>
            </View>
          )}

          {/* معلومات مفيدة */}
          <View className="bg-surface rounded-2xl p-6 gap-3 border border-border">
            <Text className="text-sm font-semibold text-muted mb-2">
              💡 نصائح:
            </Text>
            <Text className="text-sm text-muted leading-relaxed">
              • اضغط على الزر الأزرق لبدء قراءة الشاشة{"\n"}
              • سيتم التقاط محتوى الشاشة تلقائياً{"\n"}
              • النصوص ستُقرأ بصوت عالٍ وواضح{"\n"}
              • استخدم الإعدادات لتخصيص التجربة
            </Text>
          </View>
        </View>
      </ScrollView>
    </ScreenContainer>
  );
}
