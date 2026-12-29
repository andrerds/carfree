import React, { useEffect, useRef, useState } from 'react';
import { Animated, Easing, Image, Linking, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { cores } from '../theme/cockpit';

/**
 * Faixa de publicidade da RMS Corretora com scroll horizontal (letreiro),
 * fixa embaixo das telas principais, com o LOGO OFICIAL da RMS à
 * esquerda. Chamativa, com selo PUBLICIDADE, clique abre
 * https://rmscorretora.com.br. Sem preço/cobertura inventados.
 * É, junto com o banner de 3s ao voltar ao app, a única propaganda.
 */
const MENSAGEM =
  'Planos de saúde e seguros auto, residencial e empresarial em Cariacica/ES    •    WhatsApp (27) 99809-8339    •    rmscorretora.com.br    •    Ter seguro é estar seguro. A gente faz o seu. 💜    •    ';

export default function RmsTicker() {
  const translateX = useRef(new Animated.Value(0)).current;
  const [largura, setLargura] = useState(0);

  useEffect(() => {
    if (!largura) return;
    translateX.setValue(0);
    const anim = Animated.loop(
      Animated.timing(translateX, {
        toValue: -largura,
        duration: Math.max(14000, largura * 16),
        easing: Easing.linear,
        useNativeDriver: true,
      }),
    );
    anim.start();
    return () => anim.stop();
  }, [largura, translateX]);

  return (
    <Pressable
      accessibilityRole="link"
      accessibilityLabel="Publicidade RMS Corretora. Toque para abrir rmscorretora.com.br"
      onPress={() => Linking.openURL('https://rmscorretora.com.br')}
      style={({ pressed }) => [styles.faixa, pressed && styles.pressionada]}
    >
      <View style={styles.logoBloco}>
        <Image
          source={require('../../assets/rms-logo.png')}
          style={styles.logo}
          resizeMode="contain"
          accessibilityLabel="Logo RMS Corretora"
        />
      </View>
      <View style={styles.selo}><Text style={styles.seloTexto}>PUBLICIDADE</Text></View>
      {/* A ScrollView dá largura livre ao letreiro; numa View o texto era cortado com "…". */}
      <ScrollView horizontal scrollEnabled={false} showsHorizontalScrollIndicator={false}
        style={styles.recorte} pointerEvents="none">
        <Animated.View style={[styles.trilho, { transform: [{ translateX }] }]}>
          <Text
            numberOfLines={1}
            style={styles.texto}
            onLayout={(e) => setLargura(e.nativeEvent.layout.width)}
          >
            {MENSAGEM}
          </Text>
          <Text numberOfLines={1} style={styles.texto}>{MENSAGEM}</Text>
        </Animated.View>
      </ScrollView>
      <Text style={styles.seta}>›</Text>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  faixa: {
    flexDirection: 'row', alignItems: 'center', gap: 10,
    marginHorizontal: 16, marginBottom: 14,
    paddingVertical: 10, paddingHorizontal: 12,
    borderRadius: 18, backgroundColor: cores.amareloRms, overflow: 'hidden',
    shadowColor: cores.amareloRms, shadowOpacity: 0.35, shadowRadius: 16,
    shadowOffset: { width: 0, height: 4 }, elevation: 6, minHeight: 60,
  },
  pressionada: { opacity: 0.88, transform: [{ scale: 0.99 }] },
  logoBloco: {
    backgroundColor: '#FFFFFF', borderRadius: 12,
    paddingHorizontal: 8, paddingVertical: 5,
  },
  logo: { width: 92, height: 33 },
  selo: { backgroundColor: '#17102E', borderRadius: 999, paddingHorizontal: 9, paddingVertical: 4 },
  seloTexto: { color: cores.amareloRms, fontWeight: '800', fontSize: 9, letterSpacing: 1.2 },
  recorte: { flex: 1, overflow: 'hidden' },
  trilho: { flexDirection: 'row' },
  texto: { color: '#17102E', fontWeight: '800', fontSize: 15 },
  seta: { color: '#17102E', fontWeight: '800', fontSize: 22 },
});
