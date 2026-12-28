import React, { useEffect, useMemo, useState } from 'react';
import { Image, StyleSheet, Text, View } from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { cores, raio } from '../theme/cockpit';

/**
 * Ícone ORIGINAL de cada serviço, carregado em tempo de execução —
 * exatamente como um navegador faz com o favicon da aba.
 *
 * Nada de logo embutido no repositório (marca de terceiros não se
 * redistribui): o app pede o ícone ao próprio serviço.
 * Ordem de tentativa, com cache local da fonte que funcionou:
 *   1. Serviço de favicons do Google (s2, 128px — ícone oficial do domínio)
 *   2. /favicon.ico do próprio site
 *   3. Monograma (primeira letra) — nunca fica um buraco na tela.
 */
const CACHE_KEY = '@carfree/icones-v1';
const memoria = new Map<string, number>();

function hostDe(url: string): string {
  try {
    return new URL(url).hostname;
  } catch {
    return '';
  }
}

function fontes(url: string): string[] {
  const host = hostDe(url);
  if (!host) return [];
  return [
    `https://www.google.com/s2/favicons?domain=${encodeURIComponent(host)}&sz=128`,
    `https://${host}/favicon.ico`,
  ];
}

interface Props {
  nome: string;
  url: string;
  tamanho?: number;
}

export default function ShortcutIcon({ nome, url, tamanho = 56 }: Props) {
  const lista = useMemo(() => fontes(url), [url]);
  const host = hostDe(url);
  const [etapa, setEtapa] = useState<number>(() => memoria.get(host) ?? 0);

  useEffect(() => {
    let vivo = true;
    AsyncStorage.getItem(CACHE_KEY)
      .then((raw) => {
        if (!vivo || !raw) return;
        const cache = JSON.parse(raw) as Record<string, number>;
        if (typeof cache[host] === 'number') {
          memoria.set(host, cache[host]);
          setEtapa(cache[host]);
        }
      })
      .catch(() => {});
    return () => {
      vivo = false;
    };
  }, [host]);

  async function registrarEtapa(nova: number) {
    memoria.set(host, nova);
    try {
      const raw = await AsyncStorage.getItem(CACHE_KEY);
      const cache = raw ? (JSON.parse(raw) as Record<string, number>) : {};
      cache[host] = nova;
      await AsyncStorage.setItem(CACHE_KEY, JSON.stringify(cache));
    } catch {
      // Cache é otimização; sem ele o ícone ainda carrega.
    }
  }

  const tile = {
    width: tamanho,
    height: tamanho,
    borderRadius: Math.round(tamanho * 0.32),
  };
  const fonte = lista[etapa];

  return (
    <View style={[styles.tile, tile]}>
      {fonte ? (
        <Image
          source={{ uri: fonte }}
          // Ícone quadrado cheio parece maior que um redondo: área menor e
          // cantos arredondados igualam o peso visual entre os serviços.
          style={{ width: tamanho * 0.62, height: tamanho * 0.62, borderRadius: tamanho * 0.14 }}
          resizeMode="contain"
          onError={() => {
            const proxima = etapa + 1;
            setEtapa(proxima);
            registrarEtapa(proxima);
          }}
          onLoad={() => registrarEtapa(etapa)}
          accessibilityLabel={`Ícone do ${nome}`}
        />
      ) : (
        <Text style={[styles.monograma, { fontSize: tamanho * 0.42 }]}>
          {nome.trim().charAt(0).toUpperCase() || '?'}
        </Text>
      )}
    </View>
  );
}

const styles = StyleSheet.create({
  tile: {
    backgroundColor: 'rgba(255,255,255,0.92)',
    borderWidth: 1,
    borderColor: cores.bordaLuz,
    borderRadius: raio.tile,
    alignItems: 'center',
    justifyContent: 'center',
    overflow: 'hidden',
  },
  monograma: { color: cores.roxoProfundo, fontWeight: '800' },
});
