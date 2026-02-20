import { describe, it, expect } from 'vitest';

// محاكاة لمنطق معالجة النصوص في الإصدار 8
function applyDramaticDescription(text: string): string {
    const lowerText = text.toLowerCase();
    if (lowerText.includes("win") || lowerText.includes("فوز") || lowerText.includes("مبروك")) {
        return `🎉 إنجاز عظيم! ${text}`;
    }
    if (lowerText.includes("lose") || lowerText.includes("خسارة") || lowerText.includes("هزيمة")) {
        return `⚠️ حظاً أوفر، انتبه في المرة القادمة! ${text}`;
    }
    if (lowerText.includes("enemy") || lowerText.includes("عدو") || lowerText.includes("خطر")) {
        return `⚔️ تنبيه! يوجد خطر قريب: ${text}`;
    }
    if (lowerText.includes("health") || lowerText.includes("صحة") || lowerText.includes("دم")) {
        return `💚 مستوى الطاقة: ${text}`;
    }
    if (lowerText.includes("loading") || lowerText.includes("جاري التحميل")) {
        return `⏳ لحظات من فضلك، جاري التحميل...`;
    }
    return text;
}

describe('Saudi Reader V8 Logic Tests', () => {
    it('should apply dramatic description for winning', () => {
        const input = "You Win!";
        const output = applyDramaticDescription(input);
        expect(output).toContain("🎉");
        expect(output).toContain("إنجاز عظيم!");
    });

    it('should apply dramatic description for losing', () => {
        const input = "Game Over - You Lose";
        const output = applyDramaticDescription(input);
        expect(output).toContain("⚠️");
        expect(output).toContain("حظاً أوفر");
    });

    it('should apply dramatic description for enemies', () => {
        const input = "Enemy spotted!";
        const output = applyDramaticDescription(input);
        expect(output).toContain("⚔️");
        expect(output).toContain("تنبيه!");
    });

    it('should apply dramatic description for health', () => {
        const input = "Health: 50%";
        const output = applyDramaticDescription(input);
        expect(output).toContain("💚");
        expect(output).toContain("مستوى الطاقة");
    });

    it('should handle Arabic text correctly', () => {
        const input = "مبروك لقد فزت";
        const output = applyDramaticDescription(input);
        expect(output).toContain("🎉");
        expect(output).toContain("إنجاز عظيم!");
    });

    it('should return original text if no keywords match', () => {
        const input = "Hello World";
        const output = applyDramaticDescription(input);
        expect(output).toBe(input);
    });
});
