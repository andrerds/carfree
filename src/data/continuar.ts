import AsyncStorage from '@react-native-async-storage/async-storage';

/**
 * "Continue de onde parou".
 *
 * Guarda o último lugar onde a pessoa estava: qual atalho, qual URL
 * exata (a página do vídeo, não só a página inicial do serviço) e,
 * quando o player da página permite ler, o segundo do vídeo.
 *
 * Ao reabrir o mesmo atalho, o navegador abre direto na URL salva e
 * tenta retomar o vídeo no segundo salvo (melhor esforço: depende do
 * player de cada serviço aceitar o ajuste; se não aceitar, abre na
 * página certa e a pessoa aperta o play).
 */
export interface UltimoLugar {
  atalhoId: string;
  nome: string;
  /** URL exata onde a pessoa saiu (página do vídeo/canal). */
  url: string;
  /** Segundo do vídeo, quando o player permitiu ler. */
  posicaoSegundos?: number;
  /** Quando foi salvo (epoch ms). */
  quando: number;
}

const CHAVE = '@carfree/ultimo-lugar-v1';

export async function salvarUltimoLugar(lugar: UltimoLugar): Promise<void> {
  try {
    await AsyncStorage.setItem(CHAVE, JSON.stringify(lugar));
  } catch {
    // Sem persistência o app segue; só não retoma.
  }
}

export async function carregarUltimoLugar(): Promise<UltimoLugar | null> {
  try {
    const raw = await AsyncStorage.getItem(CHAVE);
    if (!raw) return null;
    const parsed = JSON.parse(raw) as UltimoLugar;
    if (!parsed.url || !/^https?:\/\//.test(parsed.url)) return null;
    return parsed;
  } catch {
    return null;
  }
}

export async function limparUltimoLugar(): Promise<void> {
  try {
    await AsyncStorage.removeItem(CHAVE);
  } catch {}
}

/** "12:34" a partir de segundos, para o card de continuar. */
export function formatarPosicao(segundos?: number): string | null {
  if (!segundos || segundos < 5) return null;
  const total = Math.floor(segundos);
  const h = Math.floor(total / 3600);
  const m = Math.floor((total % 3600) / 60);
  const s = total % 60;
  const mm = h > 0 ? String(m).padStart(2, '0') : String(m);
  const ss = String(s).padStart(2, '0');
  return h > 0 ? `${h}:${mm}:${ss}` : `${mm}:${ss}`;
}
