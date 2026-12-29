import * as FileSystem from 'expo-file-system';
import * as IntentLauncher from 'expo-intent-launcher';
import { maisNova } from './versao';

const VERSAO_ATUAL: string = require('../../package.json').version;
const API = 'https://api.github.com/repos/andrerds/carfree/releases/latest';
const PREFIXO_APK = 'https://github.com/andrerds/carfree/releases/download/';

export interface Release {
  versao: string;
  apk: string;
  nova: boolean;
}

/** Última release publicada, ou null sem rede. */
export async function ultimaRelease(): Promise<Release | null> {
  try {
    const r = await fetch(API, { headers: { Accept: 'application/vnd.github+json' } });
    if (!r.ok) return null;
    const dados = await r.json();
    const apk: unknown = dados.assets?.find((a: { name: string }) => a.name === 'carfree.apk')?.browser_download_url;
    // Só instala o que veio das releases deste repositório.
    if (typeof dados.tag_name !== 'string' || typeof apk !== 'string' || !apk.startsWith(PREFIXO_APK)) return null;
    const versao = dados.tag_name.replace(/^v/, '');
    return { versao, apk, nova: maisNova(versao, VERSAO_ATUAL) };
  } catch {
    return null;
  }
}

/**
 * Baixa o APK e abre o instalador do Android, que pede a confirmação da pessoa e
 * recusa assinatura diferente. A origem vai declarada como Play Store porque o
 * Android Auto só lista apps instalados assim (documentado no README).
 */
export async function instalar(release: Release): Promise<void> {
  // Nunca rebaixar: se o app instalado é mais novo que a última release
  // (ex.: APK de teste), "Liberar no carro" apagaria as correções novas.
  if (maisNova(VERSAO_ATUAL, release.versao)) {
    throw new Error(`release ${release.versao} é anterior à instalada ${VERSAO_ATUAL}`);
  }
  const destino = `${FileSystem.cacheDirectory}carfree-${release.versao}.apk`;
  const { status } = await FileSystem.downloadAsync(release.apk, destino);
  if (status !== 200) throw new Error(`download ${status}`);
  await IntentLauncher.startActivityAsync('android.intent.action.INSTALL_PACKAGE', {
    data: await FileSystem.getContentUriAsync(destino),
    type: 'application/vnd.android.package-archive',
    flags: 1, // FLAG_GRANT_READ_URI_PERMISSION
    extra: {
      'android.intent.extra.INSTALLER_PACKAGE_NAME': 'com.android.vending',
      // Sem este extra, vários instaladores de sistema ignoram a origem
      // declarada e o Android Auto continua sem listar o app.
      'android.intent.extra.NOT_UNKNOWN_SOURCE': true,
    },
  });
}
