import type { Plugin } from "vite";
import { breakpoints } from "./src/breakpoints.generated.ts";

const values: Readonly<Record<string, string>> = breakpoints;

function replaceBreakpoints(code: string) {
  return code.replace(/@breakpoint\(([^)]+)\)/g, (_match, path: string) => {
    const value = values[path];
    if (!value) throw new Error(`Unknown breakpoint token: ${path}`);
    return value;
  });
}

export function breakpointConditions(): Plugin {
  return {
    name: "octave-breakpoint-conditions",
    enforce: "pre",
    transform(code, id) {
      if (!id.endsWith(".css")) return null;
      return { code: replaceBreakpoints(code), map: null };
    },
  };
}
