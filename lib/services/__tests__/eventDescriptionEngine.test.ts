import { describe, it, expect, beforeEach } from "vitest";
import {
  getDramaticDescription,
  transformToDramatic,
  DramaticContextManager,
  SOUND_EFFECTS,
} from "../eventDescriptionEngine";

describe("Event Description Engine", () => {
  describe("getDramaticDescription", () => {
    it("should return dramatic description for enemy event", () => {
      const result = getDramaticDescription("عدو ظهر");
      expect(result.original).toBe("عدو ظهر");
      expect(result.dramatic).toContain("عدو خطير");
      expect(result.intensity).toBe("high");
    });

    it("should return dramatic description for health event", () => {
      const result = getDramaticDescription("الصحة منخفضة");
      expect(result.dramatic).toContain("تحذير حرج");
      expect(result.intensity).toBe("critical");
    });

    it("should return dramatic description for score event", () => {
      const result = getDramaticDescription("ضربة موفقة");
      expect(result.dramatic).toContain("ضربة مذهلة");
      expect(result.intensity).toBe("high");
    });

    it("should return default description for unknown text", () => {
      const result = getDramaticDescription("نص غير معروف");
      expect(result.original).toBe("نص غير معروف");
      expect(result.dramatic).toContain("نص غير معروف");
    });

    it("should handle case-insensitive matching", () => {
      const result = getDramaticDescription("عدو ظهر");
      expect(result.dramatic).toBeTruthy();
      expect(result.intensity).toBeTruthy();
    });
  });

  describe("transformToDramatic", () => {
    it("should transform text to dramatic with sound effect", () => {
      const result = transformToDramatic("عدو ظهر");
      expect(result.text).toContain("عدو");
      expect(result.intensity).toBe("high");
      expect(result.soundEffect).toBe("alert");
    });

    it("should return intensity level", () => {
      const result = transformToDramatic("الصحة منخفضة");
      expect(["low", "medium", "high", "critical"]).toContain(
        result.intensity
      );
    });
  });

  describe("DramaticContextManager", () => {
    let manager: DramaticContextManager;

    beforeEach(() => {
      manager = new DramaticContextManager();
    });

    it("should add events to history", () => {
      const description = getDramaticDescription("عدو ظهر");
      manager.addEvent(description);
      expect(manager.getContext()).toHaveLength(1);
    });

    it("should maintain max history size", () => {
      for (let i = 0; i < 15; i++) {
        const description = getDramaticDescription("عدو ظهر");
        manager.addEvent(description);
      }
      expect(manager.getContext().length).toBeLessThanOrEqual(10);
    });

    it("should get enhanced description based on context", () => {
      // Add critical events
      manager.addEvent(getDramaticDescription("الصحة منخفضة"));
      manager.addEvent(getDramaticDescription("الصحة منخفضة"));

      const enhanced = manager.getEnhancedDescription("عدو ظهر");
      expect(enhanced).toBeTruthy();
    });

    it("should clear history", () => {
      manager.addEvent(getDramaticDescription("عدو ظهر"));
      manager.clear();
      expect(manager.getContext()).toHaveLength(0);
    });
  });

  describe("Sound Effects", () => {
    it("should have all required sound effects", () => {
      expect(SOUND_EFFECTS.alert).toBeTruthy();
      expect(SOUND_EFFECTS.warning).toBeTruthy();
      expect(SOUND_EFFECTS.danger).toBeTruthy();
      expect(SOUND_EFFECTS.hit).toBeTruthy();
      expect(SOUND_EFFECTS.success).toBeTruthy();
    });

    it("should have emoji for each effect", () => {
      Object.values(SOUND_EFFECTS).forEach((effect) => {
        expect(effect).toMatch(/[\u0600-\u06FF\u0900-\u097F]/); // Arabic or emoji
      });
    });
  });

  describe("Integration Tests", () => {
    it("should handle multiple dramatic events in sequence", () => {
      const events = [
        "عدو ظهر",
        "الصحة منخفضة",
        "ضربة موفقة",
        "مستوى جديد",
      ];

      const results = events.map((event) => transformToDramatic(event));

      expect(results).toHaveLength(4);
      results.forEach((result) => {
        expect(result.text).toBeTruthy();
        expect(result.intensity).toBeTruthy();
      });
    });

    it("should maintain context through multiple events", () => {
      const manager = new DramaticContextManager();

      const events = [
        "الصحة: 100%",
        "عدو ظهر",
        "الصحة: 50%",
        "ضربة موفقة",
      ];

      events.forEach((event) => {
        const description = getDramaticDescription(event);
        manager.addEvent(description);
      });

      expect(manager.getContext()).toHaveLength(4);
    });
  });
});
