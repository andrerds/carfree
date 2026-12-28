import React from 'react';
import { Linking, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import RmsTicker from '../components/RmsTicker';
import { cores, raio } from '../theme/cockpit';

function Cartao({ titulo, children }: { titulo: string; children: React.ReactNode }) {
  return (
    <View style={styles.cartao}>
      <Text style={styles.cartaoTitulo}>{titulo}</Text>
      <Text style={styles.paragrafo}>{children}</Text>
    </View>
  );
}

export default function AboutScreen({
  onClose,
  onInstall,
}: {
  onClose: () => void;
  onInstall: () => void;
}) {
  return (
    <View style={styles.tela}>
      <View style={styles.brilho} />
      <View style={styles.cabecalho}>
        <Pressable style={styles.botaoRedondo} onPress={onClose} accessibilityLabel="Voltar">
          <Text style={styles.botaoTexto}>‹</Text>
        </Pressable>
        <View>
          <Text style={styles.titulo}>Sobre</Text>
          <Text style={styles.subtitulo}>CarFree • versão 1.0.0</Text>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.conteudo}>
        <View style={styles.heroi}>
          <Text style={styles.heroiTitulo}>Grátis. Sem mensalidade.{'\n'}Para sempre.</Text>
          <Text style={styles.heroiTexto}>
            Navegador de atalhos de vídeo e sites para o celular e para a tela do carro
            (Android Auto), feito para quem não tem como assinar nada só para abrir um site.
          </Text>
        </View>

        <Cartao titulo="Como funciona">
          O conteúdo é sempre o dos serviços oficiais, na sua própria conta. O app não hospeda
          vídeo nenhum e não contorna login nem pagamento de ninguém. Os ícones dos atalhos são
          os ícones originais de cada serviço, carregados do próprio site — como num navegador.
        </Cartao>

        <Cartao titulo="Qual é a propaganda?">
          Só da RMS Corretora (planos de saúde e seguros, Cariacica/ES): uma faixa rolando embaixo
          das telas e um banner de 3 segundos ao voltar para o app, no máximo 1 vez a cada 15
          minutos, sempre com selo PUBLICIDADE e toque abrindo rmscorretora.com.br. Nenhum anúncio
          de terceiros, nenhum rastreamento, nenhuma venda de dados.
        </Cartao>

        <Cartao titulo="Segurança">
          Vídeo e direção não combinam. Use com o carro parado ou deixe o passageiro operar.
          O motorista deve manter os olhos na estrada.
        </Cartao>

        <Cartao titulo="Licença">
          Código aberto sob licença MIT: pode usar, estudar, modificar e compartilhar.
        </Cartao>

        <Pressable
          style={({ pressed }) => [styles.linkBotao, pressed && styles.pressionado]}
          onPress={onInstall}
        >
          <Text style={styles.linkTexto}>Como instalar no carro  ›</Text>
        </Pressable>
        <Pressable
          style={({ pressed }) => [styles.linkBotao, pressed && styles.pressionado]}
          onPress={() => Linking.openURL('https://rmscorretora.com.br')}
        >
          <Text style={styles.linkTexto}>rmscorretora.com.br  ›</Text>
        </Pressable>
        <Pressable
          style={({ pressed }) => [styles.linkBotao, pressed && styles.pressionado]}
          onPress={() => Linking.openURL('https://wa.me/5527998098339')}
        >
          <Text style={styles.linkTexto}>WhatsApp da RMS: (27) 99809-8339  ›</Text>
        </Pressable>
      </ScrollView>

      <RmsTicker />
    </View>
  );
}

const styles = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cores.fundo },
  brilho: {
    position: 'absolute', width: 420, height: 420, borderRadius: 210,
    backgroundColor: cores.roxoRms, opacity: 0.2, top: -240, left: -160,
  },
  cabecalho: {
    flexDirection: 'row', alignItems: 'center', gap: 14,
    paddingHorizontal: 18, paddingTop: 56, paddingBottom: 12,
  },
  botaoRedondo: {
    width: 52, height: 52, borderRadius: 26, backgroundColor: cores.vidroForte,
    borderWidth: 1, borderColor: cores.borda, alignItems: 'center', justifyContent: 'center',
  },
  botaoTexto: { color: cores.texto, fontSize: 24, fontWeight: '800' },
  titulo: { color: cores.texto, fontSize: 26, fontWeight: '800', letterSpacing: -0.4 },
  subtitulo: { color: cores.textoSuave, marginTop: 2, fontSize: 13 },
  conteudo: { paddingHorizontal: 16, paddingBottom: 16, gap: 12 },
  heroi: {
    backgroundColor: cores.vidroForte, borderWidth: 1, borderColor: cores.bordaLuz,
    borderRadius: 28, padding: 22, gap: 10,
  },
  heroiTitulo: { color: cores.texto, fontSize: 28, fontWeight: '800', lineHeight: 36 },
  heroiTexto: { color: cores.textoSuave, fontSize: 16, lineHeight: 24 },
  cartao: {
    backgroundColor: cores.vidro, borderWidth: 1, borderColor: cores.borda,
    borderRadius: raio.card, padding: 20, gap: 8,
  },
  cartaoTitulo: { color: cores.amareloRms, fontSize: 13, fontWeight: '800', letterSpacing: 1.4, textTransform: 'uppercase' },
  paragrafo: { color: '#E8EAF2', fontSize: 16, lineHeight: 24 },
  linkBotao: {
    backgroundColor: cores.vidro, borderWidth: 1, borderColor: cores.borda,
    borderRadius: raio.pill, paddingVertical: 16, paddingHorizontal: 20, minHeight: 56, justifyContent: 'center',
  },
  linkTexto: { color: cores.texto, fontSize: 16, fontWeight: '700' },
  pressionado: { opacity: 0.82, transform: [{ scale: 0.99 }] },
});
