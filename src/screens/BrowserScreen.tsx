import React, { useEffect, useRef, useState } from 'react';
import { ActivityIndicator, Linking, Pressable, StyleSheet, Text, View } from 'react-native';
import { WebView } from 'react-native-webview';
import type { Shortcut } from '../data/shortcuts';
import { carregarUltimoLugar, salvarUltimoLugar } from '../data/continuar';
import ShortcutIcon from '../components/ShortcutIcon';
import RmsTicker from '../components/RmsTicker';
import { cores, raio } from '../theme/cockpit';
import { useLayoutResponsivo } from '../theme/responsivo';

const UA_DESKTOP =
  'Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0 Safari/537.36';

/**
 * Script injetado (nosso, genérico): a cada 5s lê o <video> da página
 * e avisa o app da posição, para o "continue de onde parou". Não
 * contorna nada: só lê o relógio do player que já está tocando.
 */
const SCRIPT_POSICAO = `
(function () {
  if (window.__carfreePosicao) return true;
  window.__carfreePosicao = setInterval(function () {
    var v = document.querySelector('video');
    if (v && v.currentTime > 0 && window.ReactNativeWebView) {
      window.ReactNativeWebView.postMessage(JSON.stringify({
        tipo: 'posicao', segundos: v.currentTime, url: location.href
      }));
    }
  }, 5000);
  true;
})();
`;

const SCRIPT_TELA_CHEIA = `
(function () {
  var v = document.querySelector('video');
  var alvo = v || document.documentElement;
  if (alvo.requestFullscreen) alvo.requestFullscreen();
  else if (v && v.webkitEnterFullscreen) v.webkitEnterFullscreen();
  true;
})();
`;

interface Props {
  shortcut: Shortcut;
  onClose: () => void;
}

export default function BrowserScreen({ shortcut, onClose }: Props) {
  const layout = useLayoutResponsivo();
  const webRef = useRef<WebView>(null);
  const [desktop, setDesktop] = useState(false);
  const [podeVoltar, setPodeVoltar] = useState(false);
  const [podeAvancar, setPodeAvancar] = useState(false);
  const [carregando, setCarregando] = useState(true);
  const [urlInicial, setUrlInicial] = useState<string | null>(null);
  const urlAtual = useRef(shortcut.url);
  const posicaoRetomar = useRef<number | undefined>(undefined);

  // Continue de onde parou: se o último lugar foi neste atalho, abre
  // direto na página exata onde a pessoa saiu.
  useEffect(() => {
    let vivo = true;
    carregarUltimoLugar().then((ultimo) => {
      if (!vivo) return;
      if (ultimo && ultimo.atalhoId === shortcut.id && ultimo.url !== shortcut.url) {
        posicaoRetomar.current = ultimo.posicaoSegundos;
        urlAtual.current = ultimo.url;
        setUrlInicial(ultimo.url);
      } else {
        if (ultimo && ultimo.atalhoId === shortcut.id) {
          posicaoRetomar.current = ultimo.posicaoSegundos;
        }
        setUrlInicial(shortcut.url);
      }
    });
    return () => { vivo = false; };
  }, [shortcut]);

  function registrar(url: string, posicaoSegundos?: number) {
    urlAtual.current = url;
    salvarUltimoLugar({
      atalhoId: shortcut.id,
      nome: shortcut.name,
      url,
      posicaoSegundos,
      quando: Date.now(),
    });
  }

  function retomarPosicao() {
    const segundos = posicaoRetomar.current;
    if (!segundos || segundos < 5) return;
    // Melhor esforço: ajusta o relógio do player, se ele permitir.
    webRef.current?.injectJavaScript(`
      (function () {
        var tentativas = 0;
        var t = setInterval(function () {
          var v = document.querySelector('video');
          tentativas++;
          if (v && v.readyState >= 1 && Math.abs(v.currentTime - ${Math.floor(segundos)}) > 3) {
            try { v.currentTime = ${Math.floor(segundos)}; } catch (e) {}
            clearInterval(t);
          }
          if (tentativas > 20) clearInterval(t);
        }, 500);
        true;
      })();
    `);
  }

  let dominio = shortcut.url;
  try {
    dominio = new URL(shortcut.url).hostname.replace(/^www\./, '');
  } catch {}

  const controle = (
    rotulo: string,
    simbolo: string,
    acao: () => void,
    ativo = true,
  ) => (
    <Pressable
      key={rotulo}
      style={({ pressed }) => [
        styles.controle,
        !ativo && styles.controleInativo,
        pressed && styles.pressionado,
      ]}
      onPress={ativo ? acao : undefined}
      accessibilityLabel={rotulo}
      accessibilityState={{ disabled: !ativo }}
    >
      <Text style={styles.controleSimbolo}>{simbolo}</Text>
      <Text style={styles.controleRotulo}>{rotulo}</Text>
    </Pressable>
  );

  return (
    <View style={styles.tela}>
      <View style={[styles.barra, { paddingHorizontal: layout.margemLateral - 4 }]}>
        <ShortcutIcon nome={shortcut.name} url={shortcut.url} tamanho={48} />
        <View style={styles.tituloBloco}>
          <Text style={styles.titulo} numberOfLines={1}>{shortcut.name}</Text>
          <Text style={styles.dominio} numberOfLines={1}>{dominio}</Text>
        </View>
        <Pressable
          style={({ pressed }) => [styles.pill, desktop && styles.pillAtiva, pressed && styles.pressionado]}
          onPress={() => setDesktop((d) => !d)}
          accessibilityLabel="Alternar modo desktop"
        >
          <Text style={[styles.pillTexto, desktop && styles.pillTextoAtiva]}>
            {desktop ? 'Desktop' : 'Celular'}
          </Text>
        </Pressable>
        <Pressable
          style={({ pressed }) => [styles.botaoRedondo, pressed && styles.pressionado]}
          onPress={() => Linking.openURL(urlAtual.current)}
          accessibilityLabel="Abrir no navegador externo"
        >
          <Text style={styles.botaoTexto}>↗</Text>
        </Pressable>
      </View>

      {carregando && <View style={styles.progresso} />}
      <View style={styles.webBloco}>
        {urlInicial && (
          <WebView
            ref={webRef}
            source={{ uri: urlInicial }}
            userAgent={desktop ? UA_DESKTOP : undefined}
            allowsFullscreenVideo
            mediaPlaybackRequiresUserAction={false}
            javaScriptEnabled
            domStorageEnabled
            injectedJavaScript={SCRIPT_POSICAO}
            onLoadStart={() => setCarregando(true)}
            onLoadEnd={() => { setCarregando(false); retomarPosicao(); }}
            onNavigationStateChange={(s) => {
              setPodeVoltar(s.canGoBack);
              setPodeAvancar(s.canGoForward);
              if (s.url && /^https?:\/\//.test(s.url)) registrar(s.url);
            }}
            onMessage={(e) => {
              try {
                const msg = JSON.parse(e.nativeEvent.data) as {
                  tipo?: string; segundos?: number; url?: string;
                };
                if (msg.tipo === 'posicao' && msg.url) registrar(msg.url, msg.segundos);
              } catch {}
            }}
            style={styles.web}
          />
        )}
        {carregando && (
          <View style={styles.carregando}>
            <ActivityIndicator color={cores.amareloRms} size="large" />
            <Text style={styles.carregandoTexto}>Abrindo {shortcut.name}…</Text>
          </View>
        )}
      </View>

      {/* Controles rápidos grandes: voltar, avançar, recarregar, tela cheia, fechar. */}
      <View style={[styles.controles, { paddingHorizontal: layout.margemLateral - 4 }]}>
        {controle('Voltar', '‹', () => webRef.current?.goBack(), podeVoltar)}
        {controle('Avançar', '›', () => webRef.current?.goForward(), podeAvancar)}
        {controle('Recarregar', '⟳', () => webRef.current?.reload())}
        {controle('Tela cheia', '⛶', () => webRef.current?.injectJavaScript(SCRIPT_TELA_CHEIA))}
        {controle('Fechar', '✕', onClose)}
      </View>

      <RmsTicker />
    </View>
  );
}

const styles = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cores.fundo },
  barra: {
    flexDirection: 'row', alignItems: 'center', gap: 10,
    paddingTop: 52, paddingBottom: 12,
  },
  botaoRedondo: {
    width: 56, height: 56, borderRadius: 28, backgroundColor: cores.vidroForte,
    borderWidth: 1, borderColor: cores.borda, alignItems: 'center', justifyContent: 'center',
  },
  botaoTexto: { color: cores.texto, fontSize: 24, fontWeight: '800' },
  tituloBloco: { flex: 1 },
  titulo: { color: cores.texto, fontWeight: '800', fontSize: 19 },
  dominio: { color: cores.textoFraco, fontSize: 12, marginTop: 1 },
  pill: {
    borderRadius: raio.pill, paddingHorizontal: 16, minHeight: 56, justifyContent: 'center',
    backgroundColor: cores.vidro, borderWidth: 1, borderColor: cores.borda,
  },
  pillAtiva: { backgroundColor: cores.amareloRms, borderColor: cores.amareloRms },
  pillTexto: { color: cores.texto, fontWeight: '700', fontSize: 14 },
  pillTextoAtiva: { color: '#17102E' },
  pressionado: { opacity: 0.8, transform: [{ scale: 0.97 }] },
  progresso: { height: 3, backgroundColor: cores.amareloRms, marginHorizontal: 16, borderRadius: 2 },
  webBloco: {
    flex: 1, marginHorizontal: 12, marginTop: 8, marginBottom: 12,
    borderRadius: 24, overflow: 'hidden', borderWidth: 1, borderColor: cores.borda,
    backgroundColor: '#fff',
  },
  web: { flex: 1 },
  carregando: {
    position: 'absolute', top: 0, left: 0, right: 0, bottom: 0,
    alignItems: 'center', justifyContent: 'center', gap: 14,
    backgroundColor: 'rgba(5,6,11,0.72)',
  },
  carregandoTexto: { color: cores.texto, fontWeight: '700', fontSize: 16 },
  controles: { flexDirection: 'row', gap: 8, paddingBottom: 12 },
  controle: {
    flex: 1, minHeight: 64, borderRadius: 18, alignItems: 'center', justifyContent: 'center',
    backgroundColor: cores.vidroForte, borderWidth: 1, borderColor: cores.borda, gap: 1,
    paddingVertical: 8,
  },
  controleInativo: { opacity: 0.35 },
  controleSimbolo: { color: cores.texto, fontSize: 22, fontWeight: '800', lineHeight: 24 },
  controleRotulo: { color: cores.textoSuave, fontSize: 11, fontWeight: '700' },
});
