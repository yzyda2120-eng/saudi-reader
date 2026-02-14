import { ScrollView, Text, View, Switch, Pressable } from "react-native";
import { ScreenContainer } from "@/components/screen-container";
import { useScreenReader } from "@/hooks/use-screen-reader";
import { useColors } from "@/hooks/use-colors";
import { useRouter } from "expo-router";
import * as Haptics from "expo-haptics";

/**
 * شاشة الإعدادات (Settings Screen)
 */
export default function SettingsScreen() {
  const { state, updateSettings } = useScreenReader();
  const colors = useColors();
  const router = useRouter();

  const handleToggle = async (key: string, value: boolean) => {
    await Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
    updateSettings({ [key]: value } as any);
  };

  const handleSliderChange = (key: string, value: number) => {
    updateSettings({ [key]: value } as any);
  };

  return (
    <ScreenContainer className="p-6">
      <ScrollView showsVerticalScrollIndicator={false}>
        <View className="gap-6 pb-8">
          {/* رأس الصفحة */}
          <View className="flex-row items-center justify-between mb-4">
            <Text className="text-3xl font-bold text-foreground">
              ⚙️ الإعدادات
            </Text>
            <Pressable
              onPress={() => router.back()}
              style={({ pressed }) => [{ opacity: pressed ? 0.7 : 1 }]}
            >
              <Text className="text-2xl">✕</Text>
            </Pressable>
          </View>

          {/* إعدادات الصوت والنطق */}
          <View className="bg-surface rounded-2xl p-6 gap-6 border border-border">
            <Text className="text-lg font-bold text-foreground">
              🔊 إعدادات الصوت
            </Text>

            {/* اللغة */}
            <View className="gap-3">
              <Text className="text-sm font-semibold text-muted">اللغة</Text>
              <View className="flex-row gap-3">
                <Pressable
                  onPress={() => {
                    Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
                    updateSettings({ language: "ar" });
                  }}
                  style={({ pressed }) => [
                    {
                      flex: 1,
                      backgroundColor:
                        state.settings.language === "ar"
                          ? colors.primary
                          : colors.border,
                      paddingVertical: 12,
                      borderRadius: 8,
                      opacity: pressed ? 0.8 : 1,
                    },
                  ]}
                >
                  <Text
                    className={`text-center font-semibold ${
                      state.settings.language === "ar"
                        ? "text-background"
                        : "text-foreground"
                    }`}
                  >
                    العربية
                  </Text>
                </Pressable>

                <Pressable
                  onPress={() => {
                    Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
                    updateSettings({ language: "en" });
                  }}
                  style={({ pressed }) => [
                    {
                      flex: 1,
                      backgroundColor:
                        state.settings.language === "en"
                          ? colors.primary
                          : colors.border,
                      paddingVertical: 12,
                      borderRadius: 8,
                      opacity: pressed ? 0.8 : 1,
                    },
                  ]}
                >
                  <Text
                    className={`text-center font-semibold ${
                      state.settings.language === "en"
                        ? "text-background"
                        : "text-foreground"
                    }`}
                  >
                    English
                  </Text>
                </Pressable>
              </View>
            </View>

            {/* سرعة النطق */}
            <View className="gap-3">
              <View className="flex-row justify-between items-center">
                <Text className="text-sm font-semibold text-muted">
                  سرعة النطق
                </Text>
                <Text className="text-sm font-semibold text-foreground">
                  {state.settings.speechRate.toFixed(1)}x
                </Text>
              </View>
              <View className="flex-row gap-2">
                {[0.5, 1, 1.5, 2].map((speed) => (
                  <Pressable
                    key={speed}
                    onPress={() => {
                      Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
                      handleSliderChange("speechRate", speed);
                    }}
                    style={({ pressed }) => [
                      {
                        flex: 1,
                        backgroundColor:
                          Math.abs(state.settings.speechRate - speed) < 0.1
                            ? colors.primary
                            : colors.border,
                        paddingVertical: 10,
                        borderRadius: 6,
                        opacity: pressed ? 0.8 : 1,
                      },
                    ]}
                  >
                    <Text
                      className={`text-center text-xs font-semibold ${
                        Math.abs(state.settings.speechRate - speed) < 0.1
                          ? "text-background"
                          : "text-foreground"
                      }`}
                    >
                      {speed}x
                    </Text>
                  </Pressable>
                ))}
              </View>
            </View>

            {/* مستوى الصوت */}
            <View className="gap-3">
              <View className="flex-row justify-between items-center">
                <Text className="text-sm font-semibold text-muted">
                  مستوى الصوت
                </Text>
                <Text className="text-sm font-semibold text-foreground">
                  {state.settings.volume}%
                </Text>
              </View>
              <View className="flex-row gap-2">
                {[0, 25, 50, 75, 100].map((vol) => (
                  <Pressable
                    key={vol}
                    onPress={() => {
                      Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
                      handleSliderChange("volume", vol);
                    }}
                    style={({ pressed }) => [
                      {
                        flex: 1,
                        backgroundColor:
                          state.settings.volume === vol
                            ? colors.primary
                            : colors.border,
                        paddingVertical: 10,
                        borderRadius: 6,
                        opacity: pressed ? 0.8 : 1,
                      },
                    ]}
                  >
                    <Text
                      className={`text-center text-xs font-semibold ${
                        state.settings.volume === vol
                          ? "text-background"
                          : "text-foreground"
                      }`}
                    >
                      {vol}
                    </Text>
                  </Pressable>
                ))}
              </View>
            </View>

            {/* جنس الصوت */}
            <View className="gap-3">
              <Text className="text-sm font-semibold text-muted">جنس الصوت</Text>
              <View className="flex-row gap-3">
                <Pressable
                  onPress={() => {
                    Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
                    updateSettings({ voiceGender: "male" });
                  }}
                  style={({ pressed }) => [
                    {
                      flex: 1,
                      backgroundColor:
                        state.settings.voiceGender === "male"
                          ? colors.primary
                          : colors.border,
                      paddingVertical: 12,
                      borderRadius: 8,
                      opacity: pressed ? 0.8 : 1,
                    },
                  ]}
                >
                  <Text
                    className={`text-center font-semibold ${
                      state.settings.voiceGender === "male"
                        ? "text-background"
                        : "text-foreground"
                    }`}
                  >
                    ذكر
                  </Text>
                </Pressable>

                <Pressable
                  onPress={() => {
                    Haptics.impactAsync(Haptics.ImpactFeedbackStyle.Light);
                    updateSettings({ voiceGender: "female" });
                  }}
                  style={({ pressed }) => [
                    {
                      flex: 1,
                      backgroundColor:
                        state.settings.voiceGender === "female"
                          ? colors.primary
                          : colors.border,
                      paddingVertical: 12,
                      borderRadius: 8,
                      opacity: pressed ? 0.8 : 1,
                    },
                  ]}
                >
                  <Text
                    className={`text-center font-semibold ${
                      state.settings.voiceGender === "female"
                        ? "text-background"
                        : "text-foreground"
                    }`}
                  >
                    أنثى
                  </Text>
                </Pressable>
              </View>
            </View>
          </View>

          {/* إعدادات الدراما */}
          <View className="bg-surface rounded-2xl p-6 gap-6 border border-border">
            <Text className="text-lg font-bold text-foreground">
              🎬 إعدادات الوصف الدرامي
            </Text>

            {/* تفعيل الوصف الدرامي */}
            <View className="flex-row items-center justify-between">
              <Text className="text-sm font-semibold text-foreground">
                تفعيل الوصف الدرامي
              </Text>
              <Switch
                value={state.settings.dramaticMode}
                onValueChange={(value) =>
                  handleToggle("dramaticMode", value)
                }
                trackColor={{ false: "#ccc", true: colors.primary }}
              />
            </View>

            {/* مستوى الدراما */}
            {state.settings.dramaticMode && (
              <View className="gap-3">
                <Text className="text-sm font-semibold text-muted">
                  مستوى الدراما
                </Text>
                <View className="flex-row gap-2">
                  {["low", "medium", "high"].map((level) => (
                    <Pressable
                      key={level}
                      onPress={() => {
                        Haptics.impactAsync(
                          Haptics.ImpactFeedbackStyle.Light
                        );
                        updateSettings({
                          dramaticIntensity: level as any,
                        });
                      }}
                      style={({ pressed }) => [
                        {
                          flex: 1,
                          backgroundColor:
                            state.settings.dramaticIntensity === level
                              ? colors.primary
                              : colors.border,
                          paddingVertical: 12,
                          borderRadius: 8,
                          opacity: pressed ? 0.8 : 1,
                        },
                      ]}
                    >
                      <Text
                        className={`text-center font-semibold text-xs ${
                          state.settings.dramaticIntensity === level
                            ? "text-background"
                            : "text-foreground"
                        }`}
                      >
                        {level === "low"
                          ? "منخفض"
                          : level === "medium"
                          ? "متوسط"
                          : "عالي"}
                      </Text>
                    </Pressable>
                  ))}
                </View>
              </View>
            )}
          </View>

          {/* إعدادات التصفية */}
          <View className="bg-surface rounded-2xl p-6 gap-6 border border-border">
            <Text className="text-lg font-bold text-foreground">
              🧹 إعدادات التصفية
            </Text>

            {/* تصفية النصوص المتكررة */}
            <View className="flex-row items-center justify-between">
              <Text className="text-sm font-semibold text-foreground">
                تصفية النصوص المتكررة
              </Text>
              <Switch
                value={state.settings.filterDuplicates}
                onValueChange={(value) =>
                  handleToggle("filterDuplicates", value)
                }
                trackColor={{ false: "#ccc", true: colors.primary }}
              />
            </View>

            {/* تصفية الرموز */}
            <View className="flex-row items-center justify-between">
              <Text className="text-sm font-semibold text-foreground">
                تصفية الرموز والأحرف الخاصة
              </Text>
              <Switch
                value={state.settings.filterSymbols}
                onValueChange={(value) =>
                  handleToggle("filterSymbols", value)
                }
                trackColor={{ false: "#ccc", true: colors.primary }}
              />
            </View>
          </View>

          {/* إعدادات الخدمة */}
          <View className="bg-surface rounded-2xl p-6 gap-6 border border-border">
            <Text className="text-lg font-bold text-foreground">
              🔧 إعدادات الخدمة
            </Text>

            {/* تشغيل في الخلفية */}
            <View className="flex-row items-center justify-between">
              <Text className="text-sm font-semibold text-foreground">
                تشغيل في الخلفية
              </Text>
              <Switch
                value={state.settings.backgroundService}
                onValueChange={(value) =>
                  handleToggle("backgroundService", value)
                }
                trackColor={{ false: "#ccc", true: colors.primary }}
              />
            </View>

            {/* نافذة عائمة */}
            <View className="flex-row items-center justify-between">
              <Text className="text-sm font-semibold text-foreground">
                نافذة عائمة
              </Text>
              <Switch
                value={state.settings.floatingWindow}
                onValueChange={(value) =>
                  handleToggle("floatingWindow", value)
                }
                trackColor={{ false: "#ccc", true: colors.primary }}
              />
            </View>
          </View>
        </View>
      </ScrollView>
    </ScreenContainer>
  );
}
