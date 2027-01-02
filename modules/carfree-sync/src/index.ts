import { requireOptionalNativeModule } from 'expo-modules-core';

interface NativeSync {
  setShortcutsJson(json: string): void;
  installSource(): string;
  canInstall(): boolean;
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

/** Origem de instalação registrada pelo Android (diagnóstico do carro). */
export function installSource(): string {
  try {
    return nativeModule?.installSource() ?? 'desconhecida';
  } catch {
    return 'desconhecida';
  }
}

/** A pessoa já permitiu que o CarFree instale atualizações? */
export function canInstall(): boolean {
  return nativeModule?.canInstall?.() ?? true;
}
