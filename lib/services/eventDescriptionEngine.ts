/**
 * محرك وصف الأحداث الدرامي (Live Event Description Engine)
 * يحول النصوص الجافة إلى أوصاف درامية وسينمائية مثيرة
 */

export interface EventDescription {
  original: string;
  dramatic: string;
  intensity: 'low' | 'medium' | 'high' | 'critical';
  soundEffect?: string;
}

// قاموس الأحداث والأوصاف الدرامية
const DRAMATIC_DESCRIPTIONS: Record<string, EventDescription[]> = {
  // أحداث الألعاب الشهيرة
  enemy: [
    {
      original: 'عدو ظهر',
      dramatic: 'تحذير! عدو خطير ظهر أمامك! استعد للمعركة!',
      intensity: 'high',
      soundEffect: 'alert'
    },
    {
      original: 'ظهر عدو على اليسار',
      dramatic: 'احذر! عدو يقترب من جهة اليسار بسرعة فائقة!',
      intensity: 'high',
      soundEffect: 'warning'
    },
    {
      original: 'ظهر عدو على اليمين',
      dramatic: 'انتبه! عدو يهاجم من جهة اليمين!',
      intensity: 'high',
      soundEffect: 'warning'
    },
    {
      original: 'عدو في الأمام',
      dramatic: 'خطر مباشر! عدو قوي يقف أمامك مباشرة!',
      intensity: 'critical',
      soundEffect: 'danger'
    },
  ],
  
  health: [
    {
      original: 'الصحة منخفضة',
      dramatic: 'تحذير حرج! صحتك تتدهور بسرعة! ابحث عن علاج فوراً!',
      intensity: 'critical',
      soundEffect: 'alert'
    },
    {
      original: 'الصحة: 50%',
      dramatic: 'أنت في منتصف الطريق! حافظ على تركيزك!',
      intensity: 'medium',
      soundEffect: 'info'
    },
    {
      original: 'الصحة: 25%',
      dramatic: 'خطر! صحتك على وشك الانتهاء! تحرك بسرعة!',
      intensity: 'critical',
      soundEffect: 'danger'
    },
    {
      original: 'الصحة: 100%',
      dramatic: 'ممتاز! أنت في أفضل حالاتك! استعد للمعركة!',
      intensity: 'low',
      soundEffect: 'success'
    },
  ],

  score: [
    {
      original: 'ضربة موفقة',
      dramatic: 'ضربة مذهلة! أنت تحطم العدو!',
      intensity: 'high',
      soundEffect: 'hit'
    },
    {
      original: 'نقاط إضافية',
      dramatic: 'رائع! حصلت على نقاط إضافية! استمر في الفوز!',
      intensity: 'medium',
      soundEffect: 'bonus'
    },
    {
      original: 'مستوى جديد',
      dramatic: 'مبروك! لقد أكملت المستوى! استعد للتحدي الأكبر!',
      intensity: 'high',
      soundEffect: 'levelup'
    },
    {
      original: 'لعبة انتهت',
      dramatic: 'انتهت اللعبة! لقد أظهرت مهارات رائعة!',
      intensity: 'medium',
      soundEffect: 'gameover'
    },
  ],

  movement: [
    {
      original: 'تحرك للأمام',
      dramatic: 'تقدم بجرأة! الطريق أمامك واضح!',
      intensity: 'low',
      soundEffect: 'move'
    },
    {
      original: 'طريق مسدود',
      dramatic: 'توقف! هناك عائق أمامك! ابحث عن طريق آخر!',
      intensity: 'medium',
      soundEffect: 'blocked'
    },
    {
      original: 'سقوط',
      dramatic: 'آآآآه! أنت تسقط! حاول الإمساك بشيء!',
      intensity: 'critical',
      soundEffect: 'fall'
    },
  ],

  treasure: [
    {
      original: 'كنز وجد',
      dramatic: 'يا إلهي! وجدت كنزاً! ثروة تنتظرك!',
      intensity: 'high',
      soundEffect: 'treasure'
    },
    {
      original: 'صندوق ذهبي',
      dramatic: 'صندوق ذهبي براق! قد يحتوي على شيء ثمين!',
      intensity: 'high',
      soundEffect: 'gold'
    },
    {
      original: 'سلاح قوي',
      dramatic: 'سلاح أسطوري! هذا سيغير مسار المعركة!',
      intensity: 'high',
      soundEffect: 'powerup'
    },
  ],

  danger: [
    {
      original: 'حفرة',
      dramatic: 'احذر! هناك حفرة عميقة أمامك!',
      intensity: 'high',
      soundEffect: 'danger'
    },
    {
      original: 'نار',
      dramatic: 'نار! ابتعد عن اللهب الملتهب!',
      intensity: 'critical',
      soundEffect: 'fire'
    },
    {
      original: 'سم',
      dramatic: 'سم! لا تقترب من هذا المكان!',
      intensity: 'critical',
      soundEffect: 'poison'
    },
  ],
};

/**
 * تحليل النص واستخراج الحدث الرئيسي
 */
function analyzeEvent(text: string): string {
  const lowerText = text.toLowerCase().trim();
  
  // البحث عن الكلمات المفتاحية
  for (const [eventType, descriptions] of Object.entries(DRAMATIC_DESCRIPTIONS)) {
    for (const desc of descriptions) {
      if (lowerText.includes(desc.original.toLowerCase())) {
        return eventType;
      }
    }
  }
  
  return 'general';
}

/**
 * الحصول على وصف درامي للنص
 */
export function getDramaticDescription(text: string): EventDescription {
  const lowerText = text.toLowerCase().trim();
  
  // البحث عن تطابق دقيق
  for (const descriptions of Object.values(DRAMATIC_DESCRIPTIONS)) {
    for (const desc of descriptions) {
      if (lowerText.includes(desc.original.toLowerCase())) {
        return desc;
      }
    }
  }
  
  // إذا لم يتم العثور على تطابق، إنشاء وصف عام
  return {
    original: text,
    dramatic: `${text} - انتبه لهذا!`,
    intensity: 'medium',
  };
}

/**
 * تحويل النص إلى وصف درامي مع تأثيرات صوتية
 */
export function transformToDramatic(text: string): {
  text: string;
  soundEffect?: string;
  intensity: string;
} {
  const description = getDramaticDescription(text);
  
  return {
    text: description.dramatic,
    soundEffect: description.soundEffect,
    intensity: description.intensity,
  };
}

/**
 * إضافة سياق درامي بناءً على الأحداث السابقة
 */
export class DramaticContextManager {
  private eventHistory: EventDescription[] = [];
  private maxHistory = 10;

  addEvent(description: EventDescription): void {
    this.eventHistory.push(description);
    if (this.eventHistory.length > this.maxHistory) {
      this.eventHistory.shift();
    }
  }

  getContext(): EventDescription[] {
    return [...this.eventHistory];
  }

  /**
   * الحصول على وصف محسّن بناءً على السياق
   */
  getEnhancedDescription(text: string): string {
    const description = getDramaticDescription(text);
    const recentEvents = this.eventHistory.slice(-3);
    
    // إذا كان هناك أحداث خطيرة متتالية، زيادة الدراما
    const hasRecentDanger = recentEvents.some(e => e.intensity === 'critical');
    
    if (hasRecentDanger && description.intensity === 'high') {
      return `${description.dramatic} الوضع يتفاقم!`;
    }
    
    return description.dramatic;
  }

  clear(): void {
    this.eventHistory = [];
  }
}

/**
 * تأثيرات صوتية درامية
 */
export const SOUND_EFFECTS: Record<string, string> = {
  alert: '🔔 تنبيه',
  warning: '⚠️ تحذير',
  danger: '🚨 خطر',
  hit: '💥 ضربة',
  bonus: '⭐ مكافأة',
  levelup: '🎉 مستوى جديد',
  gameover: '💀 نهاية اللعبة',
  move: '👣 حركة',
  blocked: '🚫 مسدود',
  fall: '📉 سقوط',
  treasure: '💎 كنز',
  gold: '🏆 ذهب',
  powerup: '⚡ قوة',
  fire: '🔥 نار',
  poison: '☠️ سم',
  success: '✅ نجاح',
  info: 'ℹ️ معلومة',
};
