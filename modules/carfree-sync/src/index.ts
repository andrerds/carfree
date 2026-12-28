import { requireOptionalNativeModule } from 'expo-modules-core';

interface NativeSync {
  setShortcutsJson(json: string): void;
}

const nativeModule = requireOptionalNativeModule<NativeSync>('CarFreeSync');

/** Grava os atalhos no SharedPreferences "carfree" que o Android Auto lê. */
export function syncShortcutsToCar(shortcuts: unknown): void {
  try {
    nativeModule?.setShortcutsJson(JSON.stringify(shortcuts));
  } catch {
    // No Expo Go / web o módulo nativo não existe: o app segue funcionando no celular.
  }
}
