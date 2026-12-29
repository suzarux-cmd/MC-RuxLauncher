import { invoke } from '@tauri-apps/api/core';

export interface IpcResponse {
  status: string;
  method: string;
  [key: string]: unknown;
}

/**
 * Send a JSON-RPC command to the Java core via Tauri IPC.
 * The Java core is spawned as a subprocess and communicates over stdin/stdout.
 */
export async function ipcSend(method: string, params?: Record<string, unknown>): Promise<IpcResponse> {
  return invoke<IpcResponse>('ipc_send', { method, params: params ?? null });
}

export async function javaCoreStart(): Promise<string> {
  return invoke<string>('java_core_start');
}

export async function javaCoreStop(): Promise<string> {
  return invoke<string>('java_core_stop');
}

export async function getAppInfo(): Promise<{ name: string; version: string; description: string }> {
  return invoke<{ name: string; version: string; description: string }>('get_app_info');
}
