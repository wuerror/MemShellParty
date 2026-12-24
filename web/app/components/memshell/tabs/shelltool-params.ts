import type { RemoteSelectUiHint, ShellToolConfigParam } from "@/types/memshell";

export function isRemoteParam(
  param: ShellToolConfigParam,
): param is ShellToolConfigParam & { ui: RemoteSelectUiHint } {
  return param.ui?.kind === "remote-select";
}

// Protocol selects (e.g. Behinder AES / Custom) are a mode switch, not generated
// credential material, so they stay visible when random params are enabled.
const NON_RANDOMIZABLE_PARAMS = new Set(["protocol"]);

export function isRandomizableParam(param: ShellToolConfigParam): boolean {
  return (
    !isRemoteParam(param) &&
    !NON_RANDOMIZABLE_PARAMS.has(param.name) &&
    (param.type === "string" || param.type === "enum")
  );
}

export function displayedShellToolParams(
  params: ShellToolConfigParam[],
  hideRandomizable: boolean,
): ShellToolConfigParam[] {
  return hideRandomizable ? params.filter((param) => !isRandomizableParam(param)) : params;
}
