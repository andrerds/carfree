import AsyncStorage from '@react-native-async-storage/async-storage';
import { syncShortcutsToCar } from '../../modules/carfree-sync/src';
import { mesclarCanais, validarCanais } from './mesclar';

export type Categoria = 'video' | 'ao-vivo' | 'musica';

export interface Shortcut {
  id: string;
  name: string;
  url: string;
  categoria?: Categoria;
  custom?: boolean;
}

/**
 * Atalhos padrão: apenas serviços oficiais/legais. Nada de pirataria.
 * Inclui canais AO VIVO oficiais e gratuitos (TV aberta via YouTube e
 * Pluto TV), equivalente legal aos "canais ao vivo" dos apps pagos.
 */
export const DEFAULT_SHORTCUTS: Shortcut[] = [
  { id: 'youtube', name: 'YouTube', url: 'https://www.youtube.com', categoria: 'video' },
  { id: 'pluto', name: 'Pluto TV (grátis)', url: 'https://pluto.tv', categoria: 'ao-vivo' },
  { id: 'cazetv', name: 'CazéTV ao vivo', url: 'https://www.youtube.com/@CazeTV/streams', categoria: 'ao-vivo' },
  { id: 'sbt', name: 'SBT ao vivo', url: 'https://www.youtube.com/@sbt/streams', categoria: 'ao-vivo' },
  { id: 'record', name: 'Record ao vivo', url: 'https://www.youtube.com/@record/streams', categoria: 'ao-vivo' },
  { id: 'twitch', name: 'Twitch', url: 'https://www.twitch.tv', categoria: 'ao-vivo' },
  { id: 'netflix', name: 'Netflix', url: 'https://www.netflix.com', categoria: 'video' },
  { id: 'prime', name: 'Prime Video', url: 'https://www.primevideo.com', categoria: 'video' },
  { id: 'vimeo', name: 'Vimeo', url: 'https://vimeo.com', categoria: 'video' },
  { id: 'dailymotion', name: 'Dailymotion', url: 'https://www.dailymotion.com', categoria: 'video' },
  { id: 'spotify', name: 'Spotify', url: 'https://open.spotify.com', categoria: 'musica' },
];

/**
 * Limite generoso de atalhos sincronizados com a tela do carro.
 * (Apps pagos limitam a 8+8; aqui o limite é só técnico da lista do
 * Android Auto, então deixamos folgado.)
 */
export const LIMITE_ATALHOS_CARRO = 40;

const STORAGE_KEY = '@carfree/atalhos-v1';

export async function loadShortcuts(): Promise<Shortcut[]> {
  try {
    const raw = await AsyncStorage.getItem(STORAGE_KEY);
    if (!raw) {
      await saveShortcuts(DEFAULT_SHORTCUTS);
      return DEFAULT_SHORTCUTS;
    }
    const parsed = JSON.parse(raw) as Shortcut[];
    if (!Array.isArray(parsed) || parsed.length === 0) return DEFAULT_SHORTCUTS;
    syncShortcutsToCar(parsed.slice(0, LIMITE_ATALHOS_CARRO));
    return parsed;
  } catch {
    return DEFAULT_SHORTCUTS;
  }
}

export async function saveShortcuts(list: Shortcut[]): Promise<void> {
  await AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(list));
  // Espelha no SharedPreferences que o módulo Android Auto (Kotlin) lê.
  syncShortcutsToCar(list.slice(0, LIMITE_ATALHOS_CARRO));
}

/** Canais ao vivo publicados no repositório: mudam sem precisar de APK novo. */
const URL_CANAIS = 'https://raw.githubusercontent.com/andrerds/carfree/main/canais.json';
const CHAVE_VISTOS = '@carfree/canais-vistos-v1';

/** Devolve a biblioteca atualizada, ou null se nada mudou ou não há rede. */
export async function atualizarCanais(): Promise<Shortcut[] | null> {
  try {
    const resposta = await fetch(URL_CANAIS);
    if (!resposta.ok) return null;
    const canais = validarCanais(await resposta.json());
    if (canais.length === 0) return null;
    const raw = await AsyncStorage.getItem(CHAVE_VISTOS);
    const vistos: string[] = raw
      ? JSON.parse(raw)
      : DEFAULT_SHORTCUTS.filter((s) => s.categoria === 'ao-vivo').map((s) => s.id);
    const lista = await loadShortcuts();
    const nova = mesclarCanais(lista, canais, vistos);
    await AsyncStorage.setItem(CHAVE_VISTOS, JSON.stringify([...new Set([...vistos, ...canais.map((c) => c.id)])]));
    if (JSON.stringify(nova) === JSON.stringify(lista)) return null;
    await saveShortcuts(nova);
    return nova;
  } catch {
    return null;
  }
}

export function normalizeUrl(input: string): string | null {
  const trimmed = input.trim();
  if (!trimmed) return null;
  const withScheme = /^https?:\/\//i.test(trimmed) ? trimmed : `https://${trimmed}`;
  try {
    const u = new URL(withScheme);
    if (!u.hostname.includes('.')) return null;
    return u.toString();
  } catch {
    return null;
  }
}
