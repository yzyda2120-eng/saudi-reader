/**
 * وحدة Expo Native Module - إعدادات الوصول
 * Expo Native Module - Accessibility Settings
 * 
 * هذه الوحدة توفر واجهة TypeScript لفتح إعدادات الوصول
 * من خلال Native Code الأندرويد
 */

import { NativeModules, Platform } from 'react-native';

// الحصول على الوحدة الأصلية
const AccessibilityModule = NativeModules.AccessibilitySettingsModule;

/**
 * فتح صفحة إعدادات الوصول مباشرة
 * 
 * استخدام:
 * ```typescript
 * import { openAccessibilitySettings } from '@/lib/native/AccessibilitySettingsModule';
 * 
 * const handleOpenSettings = async () => {
 *   await openAccessibilitySettings();
 * };
 * ```
 */
export async function openAccessibilitySettings(): Promise<void> {
  if (Platform.OS !== 'android') {
    console.warn('⚠️ فتح إعدادات الوصول متاح فقط على أندرويد');
    return;
  }

  try {
    if (AccessibilityModule && AccessibilityModule.openAccessibilitySettings) {
      await AccessibilityModule.openAccessibilitySettings();
      console.log('✅ تم فتح إعدادات الوصول');
    } else {
      console.error('❌ الوحدة الأصلية غير متاحة');
    }
  } catch (error) {
    console.error('❌ خطأ في فتح إعدادات الوصول:', error);
    throw error;
  }
}

/**
 * التحقق من تفعيل خدمة القارئ السعودي
 * 
 * استخدام:
 * ```typescript
 * import { isReaderServiceEnabled } from '@/lib/native/AccessibilitySettingsModule';
 * 
 * const isEnabled = await isReaderServiceEnabled();
 * console.log('الخدمة مفعلة:', isEnabled);
 * ```
 */
export async function isReaderServiceEnabled(): Promise<boolean> {
  if (Platform.OS !== 'android') {
    return false;
  }

  try {
    if (AccessibilityModule && AccessibilityModule.isReaderServiceEnabled) {
      const result = await AccessibilityModule.isReaderServiceEnabled();
      return result === true;
    }
    return false;
  } catch (error) {
    console.error('❌ خطأ في التحقق من حالة الخدمة:', error);
    return false;
  }
}

/**
 * فتح إعدادات الوصول مع رسالة تأكيد
 * 
 * استخدام:
 * ```typescript
 * import { openAccessibilitySettingsWithConfirm } from '@/lib/native/AccessibilitySettingsModule';
 * 
 * const handleEnable = async () => {
 *   await openAccessibilitySettingsWithConfirm();
 * };
 * ```
 */
export async function openAccessibilitySettingsWithConfirm(): Promise<void> {
  try {
    console.log('📋 جاري فتح إعدادات الوصول...');
    await openAccessibilitySettings();
    console.log('✅ تم فتح الإعدادات بنجاح');
  } catch (error) {
    console.error('❌ فشل فتح الإعدادات:', error);
    throw error;
  }
}
