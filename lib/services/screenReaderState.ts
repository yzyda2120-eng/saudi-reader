/**
 * إدارة حالة قارئ الشاشة
 */

export interface ScreenReaderSettings {
  // إعدادات الصوت
  language: 'ar' | 'en';
  speechRate: number; // 0.5 - 2.0
  volume: number; // 0 - 100
  voiceGender: 'male' | 'female';

  // إعدادات الالتقاط
  captureRate: number; // ملي ثانية
  resolution: 'low' | 'medium' | 'high';

  // إعدادات الدراما
  dramaticMode: boolean;
  dramaticIntensity: 'low' | 'medium' | 'high'; // مستوى الدراما

  // إعدادات التصفية
  filterDuplicates: boolean;
  duplicateTimeout: number; // ثانية
  filterSymbols: boolean;

  // إعدادات الخدمة
  backgroundService: boolean;
  floatingWindow: boolean;
}

export interface ScreenReaderState {
  isRunning: boolean;
  currentText: string;
  lastText: string;
  dramaticText: string;
  settings: ScreenReaderSettings;
  captureCount: number;
  startTime: number | null;
  errorMessage: string | null;
}

// الإعدادات الافتراضية
export const DEFAULT_SETTINGS: ScreenReaderSettings = {
  language: 'ar',
  speechRate: 1.0,
  volume: 80,
  voiceGender: 'male',
  captureRate: 200,
  resolution: 'high',
  dramaticMode: true,
  dramaticIntensity: 'high',
  filterDuplicates: true,
  duplicateTimeout: 2,
  filterSymbols: true,
  backgroundService: true,
  floatingWindow: true,
};

// الحالة الافتراضية
export const DEFAULT_STATE: ScreenReaderState = {
  isRunning: false,
  currentText: '',
  lastText: '',
  dramaticText: '',
  settings: DEFAULT_SETTINGS,
  captureCount: 0,
  startTime: null,
  errorMessage: null,
};

/**
 * فئة إدارة حالة قارئ الشاشة
 */
export class ScreenReaderStateManager {
  private state: ScreenReaderState = { ...DEFAULT_STATE };
  private listeners: Set<(state: ScreenReaderState) => void> = new Set();

  /**
   * الحصول على الحالة الحالية
   */
  getState(): ScreenReaderState {
    return { ...this.state };
  }

  /**
   * تحديث الحالة
   */
  setState(updates: Partial<ScreenReaderState>): void {
    this.state = { ...this.state, ...updates };
    this.notifyListeners();
  }

  /**
   * تحديث الإعدادات
   */
  updateSettings(updates: Partial<ScreenReaderSettings>): void {
    this.state.settings = { ...this.state.settings, ...updates };
    this.notifyListeners();
  }

  /**
   * بدء القارئ
   */
  start(): void {
    this.state.isRunning = true;
    this.state.startTime = Date.now();
    this.state.captureCount = 0;
    this.state.errorMessage = null;
    this.notifyListeners();
  }

  /**
   * إيقاف القارئ
   */
  stop(): void {
    this.state.isRunning = false;
    this.state.currentText = '';
    this.state.dramaticText = '';
    this.notifyListeners();
  }

  /**
   * تحديث النص المستخرج
   */
  setCurrentText(text: string, dramaticText: string): void {
    this.state.lastText = this.state.currentText;
    this.state.currentText = text;
    this.state.dramaticText = dramaticText;
    this.state.captureCount++;
    this.notifyListeners();
  }

  /**
   * تعيين رسالة خطأ
   */
  setError(message: string | null): void {
    this.state.errorMessage = message;
    this.notifyListeners();
  }

  /**
   * الاستماع للتغييرات
   */
  subscribe(listener: (state: ScreenReaderState) => void): () => void {
    this.listeners.add(listener);
    return () => this.listeners.delete(listener);
  }

  /**
   * إخطار المستمعين بالتغييرات
   */
  private notifyListeners(): void {
    this.listeners.forEach(listener => listener(this.getState()));
  }

  /**
   * الحصول على إحصائيات الاستخدام
   */
  getStatistics() {
    const elapsedTime = this.state.startTime 
      ? (Date.now() - this.state.startTime) / 1000 
      : 0;

    return {
      isRunning: this.state.isRunning,
      captureCount: this.state.captureCount,
      elapsedTime: Math.round(elapsedTime),
      capturesPerSecond: elapsedTime > 0 
        ? (this.state.captureCount / elapsedTime).toFixed(2)
        : '0',
    };
  }

  /**
   * إعادة تعيين الحالة
   */
  reset(): void {
    this.state = { ...DEFAULT_STATE };
    this.notifyListeners();
  }
}

// مثيل عام لمدير الحالة
export const screenReaderStateManager = new ScreenReaderStateManager();
