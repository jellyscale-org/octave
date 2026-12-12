import assert from "node:assert/strict";
import test from "node:test";
import { markFirstFrame, markPlayPressed } from "./playMarks.ts";

const pressed = "octave:play-pressed";
const frame = "octave:first-frame";

function details(name: string): unknown[] {
  return performance.getEntriesByName(name).map((entry) => (entry as PerformanceMark).detail as number);
}

test("each Play press gets one numbered first frame, and no frame is marked before one", () => {
  performance.clearMarks(pressed);
  performance.clearMarks(frame);

  markFirstFrame();
  assert.deepEqual(details(frame), []);

  markPlayPressed();
  markFirstFrame();
  markFirstFrame();
  markPlayPressed();
  markFirstFrame();

  assert.deepEqual(details(pressed), [1, 2]);
  assert.deepEqual(details(frame), [1, 2]);
});
