import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Alert, AppState, BackHandler, Linking } from 'react-native';
import { StatusBar } from 'expo-status-bar';
import AsyncStorage from '@react-native-async-storage/async-storage';
import HomeScreen from './src/screens/HomeScreen';
import BrowserScreen from './src/screens/BrowserScreen';
import AboutScreen from './src/screens/AboutScreen';
import InstallScreen from './src/screens/InstallScreen';
import { instalar, Release, SEM_PERMISSAO, ultimaRelease } from './src/data/atualizacao';
import RmsSplash, { SPLASH_INTERVALO_MINIMO_MS } from './src/components/RmsSplash';
import {
  atualizarCanais, DEFAULT_SHORTCUTS, loadShortcuts, normalizeUrl, saveShortcuts, Shortcut,
} from './src/data/shortcuts';

const CHAVE_ULTIMO_SPLASH = 'carfree:ultimo-splash-rms';

type Rota =
  | { tipo: 'home' }
  | { tipo: 'sobre' }
  | { tipo: 'instalar' }
  | { tipo: 'navegador'; atalho: Shortcut };

function oferecerAtualizacao(release: Release) {
  Alert.alert(`Nova versão ${release.versao}`, 'Atualizar agora? Seus atalhos continuam.', [
    { text: 'Depois', style: 'cancel' },
    {
      text: 'Atualizar',
      onPress: () => instalar(release).catch((e: Error) =>
        Alert.alert('Não deu para atualizar',
          e.message === SEM_PERMISSAO ? e.message : 'Confira a internet e tente de novo.')),
    },
  ]);
}

export default function App() {
  const [atalhos, setAtalhos] = useState<Shortcut[]>(DEFAULT_SHORTCUTS);
  const [rota, setRota] = useState<Rota>({ tipo: 'home' });
  const [splashVisivel, setSplashVisivel] = useState(false);
  const estadoAnterior = useRef(AppState.currentState);
  const voltarNavegador = useRef<(() => boolean) | null>(null);

  useEffect(() => {
    ultimaRelease().then((release) => release?.nova && oferecerAtualizacao(release));
  }, []);

  useEffect(() => {
    loadShortcuts()
      .then(setAtalhos)
      .then(atualizarCanais)
      .then((lista) => lista && setAtalhos(lista));
  }, []);

  // Banner RMS de tela toda (3s) a cada troca/voltar ao app.
  // Intervalo mínimo entre exibições: SPLASH_INTERVALO_MINIMO_MS
  // (constante comentada em src/components/RmsSplash.tsx), persistido
  // para trocar de app várias vezes seguidas não repetir o banner.
  // Não aparece na abertura fria do app.
  useEffect(() => {
    const sub = AppState.addEventListener('change', async (proximo) => {
      const voltou = estadoAnterior.current !== 'active' && proximo === 'active';
      estadoAnterior.current = proximo;
      if (!voltou) return;
      try {
        const ultimo = Number(await AsyncStorage.getItem(CHAVE_ULTIMO_SPLASH)) || 0;
        if (Date.now() - ultimo < SPLASH_INTERVALO_MINIMO_MS) return;
        await AsyncStorage.setItem(CHAVE_ULTIMO_SPLASH, String(Date.now()));
      } catch {
        // Sem persistência, ainda mostra uma vez por retorno.
      }
      setSplashVisivel(true);
    });
    return () => sub.remove();
  }, []);

  // "Compartilhar > CarFree". Qualquer app pode abrir este link, por isso pergunta antes.
  const oferecerAtalho = useCallback((link: string, titulo: string) => {
    const url = normalizeUrl(link);
    if (!url) return;
    const nome = titulo.trim().slice(0, 60) || new URL(url).hostname.replace(/^www\./, '');
    Alert.alert('Adicionar atalho?', `${nome}\n${url}`, [
      { text: 'Cancelar', style: 'cancel' },
      {
        text: 'Adicionar',
        onPress: async () => {
          const lista = await loadShortcuts();
          if (lista.some((s) => s.url === url)) return;
          const nova = [...lista, { id: `custom-${Date.now()}`, name: nome, url, custom: true }];
          setAtalhos(nova);
          saveShortcuts(nova);
        },
      },
    ]);
  }, []);

  // Deep link vindo da tela do carro: carfree://abrir?url=...&nome=...
  const tratarUrl = useCallback(({ url }: { url: string }) => {
    try {
      const u = new URL(url);
      const destino = u.searchParams.get('url');
      if (destino && url.startsWith('carfree://adicionar')) {
        oferecerAtalho(destino, u.searchParams.get('nome') ?? '');
      } else if (destino && /^https?:\/\//.test(destino)) {
        setRota({
          tipo: 'navegador',
          atalho: { id: 'carro', name: u.searchParams.get('nome') ?? 'Site', url: destino },
        });
      }
    } catch {
      // URL inválida: ignora.
    }
  }, [oferecerAtalho]);

  useEffect(() => {
    Linking.getInitialURL().then((url) => url && tratarUrl({ url }));
    const sub = Linking.addEventListener('url', tratarUrl);
    return () => sub.remove();
  }, [tratarUrl]);

  useEffect(() => {
    const sub = BackHandler.addEventListener('hardwareBackPress', () => {
      if (splashVisivel) {
        setSplashVisivel(false);
        return true;
      }
      if (voltarNavegador.current?.()) return true;
      if (rota.tipo !== 'home') {
        setRota({ tipo: 'home' });
        return true;
      }
      return false;
    });
    return () => sub.remove();
  }, [rota, splashVisivel]);

  function atualizar(lista: Shortcut[]) {
    setAtalhos(lista);
    saveShortcuts(lista);
  }

  return (
    <>
      <StatusBar style="light" />
      {rota.tipo === 'home' && (
        <HomeScreen
          shortcuts={atalhos}
          onChange={atualizar}
          onOpen={(atalho) => setRota({ tipo: 'navegador', atalho })}
          onAbout={() => setRota({ tipo: 'sobre' })}
          onInstall={() => setRota({ tipo: 'instalar' })}
        />
      )}
      {rota.tipo === 'sobre' && (
        <AboutScreen
          onClose={() => setRota({ tipo: 'home' })}
          onInstall={() => setRota({ tipo: 'instalar' })}
        />
      )}
      {rota.tipo === 'instalar' && <InstallScreen onClose={() => setRota({ tipo: 'home' })} />}
      {rota.tipo === 'navegador' && (
        <BrowserScreen
          shortcut={rota.atalho}
          voltarRef={voltarNavegador}
          onClose={() => setRota({ tipo: 'home' })}
        />
      )}
      {splashVisivel && <RmsSplash onClose={() => setSplashVisivel(false)} />}
    </>
  );
}
