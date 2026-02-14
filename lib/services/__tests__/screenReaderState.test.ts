import { describe, it, expect, beforeEach } from "vitest";
import {
  ScreenReaderStateManager,
  DEFAULT_SETTINGS,
  DEFAULT_STATE,
} from "../screenReaderState";

describe("ScreenReaderStateManager", () => {
  let manager: ScreenReaderStateManager;

  beforeEach(() => {
    manager = new ScreenReaderStateManager();
  });

  describe("Initial State", () => {
    it("should initialize with default state", () => {
      const state = manager.getState();
      expect(state.isRunning).toBe(false);
      expect(state.currentText).toBe("");
      expect(state.captureCount).toBe(0);
    });

    it("should have default settings", () => {
      const state = manager.getState();
      expect(state.settings.language).toBe("ar");
      expect(state.settings.speechRate).toBe(1.0);
      expect(state.settings.volume).toBe(80);
    });
  });

  describe("State Management", () => {
    it("should update state", () => {
      manager.setState({ currentText: "test" });
      const state = manager.getState();
      expect(state.currentText).toBe("test");
    });

    it("should update settings", () => {
      manager.updateSettings({ language: "en", volume: 50 });
      const state = manager.getState();
      expect(state.settings.language).toBe("en");
      expect(state.settings.volume).toBe(50);
    });

    it("should preserve other settings when updating one", () => {
      manager.updateSettings({ language: "en" });
      const state = manager.getState();
      expect(state.settings.language).toBe("en");
      expect(state.settings.volume).toBe(80); // unchanged
    });
  });

  describe("Start/Stop Operations", () => {
    it("should start the reader", () => {
      manager.start();
      const state = manager.getState();
      expect(state.isRunning).toBe(true);
      expect(state.startTime).not.toBeNull();
      expect(state.captureCount).toBe(0);
    });

    it("should stop the reader", () => {
      manager.start();
      manager.stop();
      const state = manager.getState();
      expect(state.isRunning).toBe(false);
      expect(state.currentText).toBe("");
    });

    it("should clear text when stopping", () => {
      manager.setCurrentText("test", "dramatic test");
      manager.stop();
      const state = manager.getState();
      expect(state.currentText).toBe("");
      expect(state.dramaticText).toBe("");
    });
  });

  describe("Text Management", () => {
    it("should set current text", () => {
      manager.setCurrentText("hello", "Hello World!");
      const state = manager.getState();
      expect(state.currentText).toBe("hello");
      expect(state.dramaticText).toBe("Hello World!");
    });

    it("should track last text", () => {
      manager.setCurrentText("first", "First");
      manager.setCurrentText("second", "Second");
      const state = manager.getState();
      expect(state.lastText).toBe("first");
      expect(state.currentText).toBe("second");
    });

    it("should increment capture count", () => {
      manager.setCurrentText("text1", "Text 1");
      manager.setCurrentText("text2", "Text 2");
      const state = manager.getState();
      expect(state.captureCount).toBe(2);
    });
  });

  describe("Error Handling", () => {
    it("should set error message", () => {
      manager.setError("Test error");
      const state = manager.getState();
      expect(state.errorMessage).toBe("Test error");
    });

    it("should clear error message", () => {
      manager.setError("Test error");
      manager.setError(null);
      const state = manager.getState();
      expect(state.errorMessage).toBeNull();
    });
  });

  describe("Subscriptions", () => {
    it("should notify listeners on state change", () => {
      let callCount = 0;
      const unsubscribe = manager.subscribe(() => {
        callCount++;
      });

      manager.setState({ currentText: "test" });
      expect(callCount).toBe(1);

      unsubscribe();
      manager.setState({ currentText: "test2" });
      expect(callCount).toBe(1); // Should not increase
    });

    it("should handle multiple subscribers", () => {
      let count1 = 0;
      let count2 = 0;

      const unsub1 = manager.subscribe(() => {
        count1++;
      });
      const unsub2 = manager.subscribe(() => {
        count2++;
      });

      manager.setState({ currentText: "test" });
      expect(count1).toBe(1);
      expect(count2).toBe(1);

      unsub1();
      manager.setState({ currentText: "test2" });
      expect(count1).toBe(1);
      expect(count2).toBe(2);
    });
  });

  describe("Statistics", () => {
    it("should return statistics", () => {
      manager.start();
      manager.setCurrentText("text1", "Text 1");
      manager.setCurrentText("text2", "Text 2");

      const stats = manager.getStatistics();
      expect(stats.isRunning).toBe(true);
      expect(stats.captureCount).toBe(2);
      expect(stats.elapsedTime).toBeGreaterThanOrEqual(0);
    });

    it("should calculate captures per second", () => {
      manager.start();
      for (let i = 0; i < 5; i++) {
        manager.setCurrentText(`text${i}`, `Text ${i}`);
      }

      const stats = manager.getStatistics();
      expect(stats.capturesPerSecond).toBeTruthy();
    });

    it("should handle zero elapsed time", () => {
      manager.start();
      const stats = manager.getStatistics();
      expect(stats.capturesPerSecond).toBe("0");
    });
  });

  describe("Reset", () => {
    it("should reset to default state", () => {
      manager.start();
      manager.setCurrentText("test", "Test");
      manager.updateSettings({ language: "en" });

      manager.reset();
      const state = manager.getState();

      expect(state.isRunning).toBe(false);
      expect(state.currentText).toBe("");
      expect(state.settings.language).toBe("ar");
    });
  });

  describe("Integration Tests", () => {
    it("should handle complete workflow", () => {
      // Start
      manager.start();
      let state = manager.getState();
      expect(state.isRunning).toBe(true);

      // Update text
      manager.setCurrentText("Enemy appeared", "An enemy appeared!");
      state = manager.getState();
      expect(state.currentText).toBe("Enemy appeared");
      expect(state.dramaticText).toBe("An enemy appeared!");

      // Update settings
      manager.updateSettings({ volume: 90 });
      state = manager.getState();
      expect(state.settings.volume).toBe(90);

      // Stop
      manager.stop();
      state = manager.getState();
      expect(state.isRunning).toBe(false);
    });

    it("should maintain state consistency", () => {
      const states: any[] = [];

      manager.subscribe((state) => {
        states.push({ ...state });
      });

      manager.start();
      manager.setCurrentText("text1", "Text 1");
      manager.updateSettings({ language: "en" });
      manager.stop();

      expect(states.length).toBeGreaterThan(0);
      states.forEach((state) => {
        expect(state.settings).toBeTruthy();
        expect(typeof state.isRunning).toBe("boolean");
      });
    });
  });
});
