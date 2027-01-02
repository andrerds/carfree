import React from 'react';
import { Alert, Pressable, ScrollView, StyleSheet, Text, View } from 'react-native';
import { instalar, SEM_PERMISSAO, ultimaRelease } from '../data/atualizacao';
import { installSource } from '../../modules/carfree-sync/src';
import RmsTicker from '../components/RmsTicker';
import { cores, raio } from '../theme/cockpit';
import { useLayoutResponsivo } from '../theme/responsivo';

/**
 * Passo a passo de instalação no carro, em linguagem de leigo.
 * Fluxo: baixar -> permitir -> montar a biblioteca -> conectar ao
 * carro -> ativar na multimídia -> tocar no atalho. ~2 minutos.
 */
const PASSOS = [
  {
    titulo: 'Baixe o CarFree',
    texto:
      'No celular Android, baixe o arquivo carfree.apk na página do projeto no GitHub ' +
      '(aba Releases). É grátis e não pede cadastro nem cartão.',
  },
  {
    titulo: 'Permita a instalação',
    texto:
      'Abra o arquivo baixado. O Android vai avisar que ele veio de fora da loja: ' +
      'toque em Configurações, ligue "Permitir desta fonte" e volte para instalar. ' +
      'Isso é normal para app fora da Play Store.',
  },
  {
    titulo: 'Monte sua biblioteca',
    texto:
      'Abra o CarFree: YouTube, canais ao vivo e outros já vêm prontos, com o ícone ' +
      'original de cada serviço. Toque em "Adicionar atalho" para colocar os seus sites. ' +
      'Faça login nas suas contas uma vez, aqui no celular.',
  },
  {
    titulo: 'Conecte o celular ao carro',
    texto:
      'Ligue o carro (parado, no P) e conecte o celular do jeito que você já usa o ' +
      'Android Auto: cabo USB ou sem fio, se o seu carro tiver.',
  },
  {
    titulo: 'Ative o CarFree na multimídia',
    texto:
      'Toque no botão "Liberar no carro" abaixo e confirme a instalação (os atalhos ' +
      'continuam). Se ainda não aparecer, ligue também "Fontes desconhecidas" nas ' +
      'configurações de desenvolvedor do Android Auto. Depois reconecte o celular e ' +
      'procure o CarFree na lista de aplicativos do Android Auto. Na multimídia você ' +
      'vê a biblioteca; ao tocar, o vídeo abre no celular (limite oficial do Google).',
  },
  {
    titulo: 'Toque e assista',
    texto:
      'Na multimídia, toque no atalho que você quer: ele abre no CarFree do celular, ' +
      'na página certa, e da próxima vez continua de onde você parou. ' +
      'Com o carro andando, quem opera é o passageiro — motorista, olhos na estrada.',
  },
];

export default function InstallScreen({ onClose }: { onClose: () => void }) {
  const layout = useLayoutResponsivo();
  return (
    <View style={styles.tela}>
      <View style={styles.brilho} />
      <View style={[styles.cabecalho, { paddingHorizontal: layout.margemLateral }]}>
        <Pressable style={styles.botaoRedondo} onPress={onClose} accessibilityLabel="Voltar">
          <Text style={styles.botaoTexto}>‹</Text>
        </Pressable>
        <View style={{ flex: 1 }}>
          <Text style={[styles.titulo, { fontSize: layout.fonteTitulo }]}>Como instalar no carro</Text>
          <Text style={styles.subtitulo}>6 passos • uns 2 minutos • sem mensalidade</Text>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.conteudo}>
        <View style={[styles.coluna, { maxWidth: layout.larguraMaximaConteudo }]}>
          {PASSOS.map((passo, i) => (
            <View key={passo.titulo} style={styles.passo}>
              <View style={styles.numero}>
                <Text style={styles.numeroTexto}>{i + 1}</Text>
              </View>
              <View style={styles.passoTexto}>
                <Text style={styles.passoTitulo}>{passo.titulo}</Text>
                <Text style={styles.paragrafo}>{passo.texto}</Text>
              </View>
            </View>
          ))}

          <Pressable
            style={styles.botaoLiberar}
            onPress={async () => {
              const release = await ultimaRelease();
              try {
                if (!release) throw new Error('sem rede');
                await instalar(release);
              } catch (e) {
                if (e instanceof Error && e.message === SEM_PERMISSAO) {
                  Alert.alert('Não deu para liberar', e.message);
                  return;
                }
                Alert.alert(
                  'Não deu para liberar',
                  e instanceof Error && e.message.includes('anterior')
                    ? 'Você está numa versão de teste mais nova que a publicada. ' +
                      'Publique esta versão primeiro; reinstalar a antiga apagaria as correções.'
                    : 'Confira a internet e tente de novo.',
                );
              }
            }}
          >
            <Text style={styles.botaoLiberarTexto}>Liberar no carro</Text>
          </Pressable>

          <Text style={styles.diagnostico}>
            Diagnóstico: versão {require('../../package.json').version} • {installSource()}
          </Text>

          <View style={styles.aviso}>
            <Text style={styles.avisoTitulo}>⚠️ Segurança primeiro</Text>
            <Text style={styles.paragrafo}>
              Vídeo é para carro parado ou para o passageiro. Nunca assista dirigindo.
              O CarFree não contorna login nem pagamento de nenhum serviço: o conteúdo é
              sempre o oficial, na sua conta.
            </Text>
          </View>
        </View>
      </ScrollView>

      <RmsTicker />
    </View>
  );
}

const styles = StyleSheet.create({
  botaoLiberar: {
    minHeight: 56, borderRadius: raio.pill, backgroundColor: cores.amareloRms,
    alignItems: 'center', justifyContent: 'center', marginVertical: 8,
  },
  botaoLiberarTexto: { color: '#17102E', fontWeight: '800', fontSize: 16 },
  tela: { flex: 1, backgroundColor: cores.fundo },
  brilho: {
    position: 'absolute', width: 420, height: 420, borderRadius: 210,
    backgroundColor: cores.roxoRms, opacity: 0.2, top: -240, right: -160,
  },
  cabecalho: {
    flexDirection: 'row', alignItems: 'center', gap: 14,
    paddingTop: 56, paddingBottom: 12,
  },
  botaoRedondo: {
    width: 56, height: 56, borderRadius: 28, backgroundColor: cores.vidroForte,
    borderWidth: 1, borderColor: cores.borda, alignItems: 'center', justifyContent: 'center',
  },
  botaoTexto: { color: cores.texto, fontSize: 26, fontWeight: '800' },
  titulo: { color: cores.texto, fontWeight: '800', letterSpacing: -0.4 },
  subtitulo: { color: cores.textoSuave, marginTop: 2, fontSize: 14 },
  conteudo: { paddingHorizontal: 16, paddingBottom: 16, alignItems: 'center' },
  coluna: { width: '100%', gap: 12 },
  passo: {
    flexDirection: 'row', gap: 16, backgroundColor: cores.vidro,
    borderWidth: 1, borderColor: cores.borda, borderRadius: raio.card, padding: 20,
  },
  numero: {
    width: 52, height: 52, borderRadius: 26, backgroundColor: cores.amareloRms,
    alignItems: 'center', justifyContent: 'center',
  },
  numeroTexto: { color: '#17102E', fontSize: 22, fontWeight: '800' },
  passoTexto: { flex: 1, gap: 6 },
  passoTitulo: { color: cores.texto, fontSize: 19, fontWeight: '800' },
  paragrafo: { color: '#E8EAF2', fontSize: 16, lineHeight: 24 },
  diagnostico: { color: cores.textoSuave, fontSize: 13, textAlign: 'center' },
  aviso: {
    backgroundColor: 'rgba(255,184,1,0.10)', borderWidth: 1,
    borderColor: 'rgba(255,184,1,0.45)', borderRadius: raio.card, padding: 20, gap: 8,
  },
  avisoTitulo: { color: cores.amareloRms, fontSize: 16, fontWeight: '800' },
});
