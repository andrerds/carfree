import React, { useEffect, useRef } from 'react';
import { Animated, Easing, Image, Linking, Pressable, StyleSheet, Text, View } from 'react-native';
import { cores } from '../theme/cockpit';
import { useLayoutResponsivo } from '../theme/responsivo';

/**
 * Banner publicitário de tela toda da RMS Corretora (3 segundos),
 * com o LOGO OFICIAL da RMS (assets/rms-logo-claro.png — mesmo logo,
 * só a assinatura em branco para ler no fundo escuro).
 *
 * Aparece a cada troca/voltar ao app, some sozinho, tem fechar
 * discreto e toque abre https://rmscorretora.com.br.
 *
 * INTERVALO: presença forte da marca sem irritar. O mínimo entre
 * exibições é SPLASH_INTERVALO_MINIMO_MS — para mostrar com mais ou
 * menos frequência, mude só esta constante (ex.: 5 min = mais presença;
 * 30 min = mais discreto). Controle de exibição fica no App.tsx.
 */
export const SPLASH_DURACAO_MS = 3000;
export const SPLASH_INTERVALO_MINIMO_MS = 15 * 60 * 1000;

const SERVICOS = [
  { icone: '✚', nome: 'Planos de saúde' },
  { icone: '◎', nome: 'Seguro auto' },
  { icone: '⌂', nome: 'Seguro residencial' },
  { icone: '▦', nome: 'Seguro empresarial' },
];

export default function RmsSplash({ onClose }: { onClose: () => void }) {
  const progresso = useRef(new Animated.Value(0)).current;
  const entrada = useRef(new Animated.Value(0)).current;
  const layout = useLayoutResponsivo();
  const larguraCartao = Math.min(layout.largura - 44, layout.faixa === 'compacta' ? 520 : 760);
  const larguraLogo = Math.min(larguraCartao - 72, 420);

  useEffect(() => {
    Animated.timing(entrada, {
      toValue: 1, duration: 420, easing: Easing.out(Easing.cubic), useNativeDriver: true,
    }).start();
    const anim = Animated.timing(progresso, {
      toValue: 1, duration: SPLASH_DURACAO_MS, easing: Easing.linear, useNativeDriver: false,
    });
    anim.start(({ finished }) => { if (finished) onClose(); });
    return () => anim.stop();
  }, [onClose, progresso, entrada]);

  function abrirSite() {
    onClose();
    Linking.openURL('https://rmscorretora.com.br');
  }

  return (
    <View style={styles.tela} accessibilityViewIsModal>
      <View style={styles.brilhoRoxo} />
      <View style={styles.brilhoRosa} />
      <Animated.View
        style={[
          styles.conteudo,
          {
            opacity: entrada,
            transform: [{ translateY: entrada.interpolate({ inputRange: [0, 1], outputRange: [26, 0] }) }],
          },
        ]}
      >
        <Pressable
          accessibilityRole="link"
          accessibilityLabel="Publicidade RMS Corretora. Toque para abrir rmscorretora.com.br"
          onPress={abrirSite}
          style={[styles.cartao, { width: larguraCartao }]}
        >
          <View style={styles.selo}><Text style={styles.seloTexto}>PUBLICIDADE</Text></View>
          <Image
            source={require('../../assets/rms-logo-claro.png')}
            style={{ width: larguraLogo, height: larguraLogo * 0.361 }}
            resizeMode="contain"
            accessibilityLabel="Logo RMS Corretora de Seguros e Planos de Saúde"
          />
          <Text style={styles.slogan}>Ter seguro é estar seguro.{'\n'}A gente faz o seu. 💜</Text>
          <View style={styles.grade}>
            {SERVICOS.map((s) => (
              <View key={s.nome} style={styles.servico}>
                <Text style={styles.servicoIcone}>{s.icone}</Text>
                <Text style={styles.servicoTexto}>{s.nome}</Text>
              </View>
            ))}
          </View>
          <View style={styles.cta}><Text style={styles.ctaTexto}>Conhecer a RMS  ›</Text></View>
          <Text style={styles.contato}>
            Cariacica/ES • WhatsApp (27) 99809-8339{'\n'}rmscorretora.com.br
          </Text>
        </Pressable>
      </Animated.View>

      <Pressable
        style={styles.fechar}
        accessibilityRole="button"
        accessibilityLabel="Fechar publicidade"
        hitSlop={16}
        onPress={onClose}
      >
        <Text style={styles.fecharTexto}>Fechar ✕</Text>
      </Pressable>

      <View style={styles.barraFundo}>
        <Animated.View
          style={[
            styles.barra,
            { width: progresso.interpolate({ inputRange: [0, 1], outputRange: ['0%', '100%'] }) },
          ]}
        />
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  tela: {
    position: 'absolute', top: 0, left: 0, right: 0, bottom: 0,
    backgroundColor: '#0D0821', zIndex: 999, elevation: 999, overflow: 'hidden',
  },
  brilhoRoxo: {
    position: 'absolute', width: 520, height: 520, borderRadius: 260,
    backgroundColor: cores.roxoRms, opacity: 0.32, top: -220, right: -160,
  },
  brilhoRosa: {
    position: 'absolute', width: 420, height: 420, borderRadius: 210,
    backgroundColor: cores.rosaRms, opacity: 0.18, bottom: -200, left: -150,
  },
  conteudo: { flex: 1, justifyContent: 'center', alignItems: 'center', paddingHorizontal: 22 },
  cartao: {
    backgroundColor: 'rgba(255,255,255,0.06)',
    borderWidth: 1, borderColor: cores.bordaLuz, borderRadius: 32,
    paddingHorizontal: 26, paddingVertical: 30, alignItems: 'center', gap: 14,
  },
  selo: { backgroundColor: cores.amareloRms, borderRadius: 999, paddingHorizontal: 12, paddingVertical: 5 },
  seloTexto: { color: '#17102E', fontWeight: '800', fontSize: 10, letterSpacing: 1.6 },
  slogan: { color: cores.textoSuave, fontSize: 19, lineHeight: 27, textAlign: 'center' },
  grade: { flexDirection: 'row', flexWrap: 'wrap', gap: 10, justifyContent: 'center', marginTop: 6 },
  servico: {
    width: '47%', backgroundColor: 'rgba(255,255,255,0.07)',
    borderWidth: 1, borderColor: cores.borda, borderRadius: 18,
    paddingVertical: 14, paddingHorizontal: 12, alignItems: 'center', gap: 6,
  },
  servicoIcone: { color: cores.amareloRms, fontSize: 22, fontWeight: '800' },
  servicoTexto: { color: cores.texto, fontWeight: '700', fontSize: 15, textAlign: 'center' },
  cta: {
    backgroundColor: cores.amareloRms, borderRadius: 999,
    paddingHorizontal: 30, paddingVertical: 15, marginTop: 8,
  },
  ctaTexto: { color: '#17102E', fontWeight: '800', fontSize: 17 },
  contato: { color: cores.textoSuave, fontSize: 15, lineHeight: 22, textAlign: 'center' },
  fechar: { position: 'absolute', top: 52, right: 22, paddingHorizontal: 14, paddingVertical: 8 },
  fecharTexto: { color: cores.textoSuave, fontWeight: '700', fontSize: 15 },
  barraFundo: { height: 4, backgroundColor: 'rgba(255,255,255,0.12)' },
  barra: { height: 4, backgroundColor: cores.amareloRms },
});
