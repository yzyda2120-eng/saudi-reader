import { useEffect, useState, useCallback } from 'react';
import { screenReaderStateManager, ScreenReaderState, ScreenReaderSettings } from '@/lib/services/screenReaderState';

/**
 * Hook لاستخدام حالة قارئ الشاشة
 */
export function useScreenReader() {
  const [state, setState] = useState<ScreenReaderState>(screenReaderStateManager.getState());

  useEffect(() => {
    // الاستماع للتغييرات
    const unsubscribe = screenReaderStateManager.subscribe(setState);
    return unsubscribe;
  }, []);

  const start = useCallback(() => {
    screenReaderStateManager.start();
  }, []);

  const stop = useCallback(() => {
    screenReaderStateManager.stop();
  }, []);

  const toggle = useCallback(() => {
    if (state.isRunning) {
      stop();
    } else {
      start();
    }
  }, [state.isRunning, start, stop]);

  const updateSettings = useCallback((updates: Partial<ScreenReaderSettings>) => {
    screenReaderStateManager.updateSettings(updates);
  }, []);

  const setCurrentText = useCallback((text: string, dramaticText: string) => {
    screenReaderStateManager.setCurrentText(text, dramaticText);
  }, []);

  const getStatistics = useCallback(() => {
    return screenReaderStateManager.getStatistics();
  }, []);

  return {
    state,
    start,
    stop,
    toggle,
    updateSettings,
    setCurrentText,
    getStatistics,
  };
}
