import assert from "node:assert/strict";
import { test } from "node:test";
import { fileURLToPath } from "node:url";
import { ESLint } from "eslint";

const webRoot = fileURLToPath(new URL("..", import.meta.url));

test("app code cannot call document.open", async () => {
  const eslint = new ESLint({ cwd: webRoot });
  const [result] = await eslint.lintText('document.open("https://example.test", "_blank", "noopener");\n', {
    filePath: `${webRoot}/src/example.ts`,
  });
  assert.ok(result);
  assert.ok(
    result.messages.some((message) => message.ruleId === "no-restricted-properties"),
    "expected document.open to be rejected by boundary lint rules",
  );
});
