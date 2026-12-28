import React, { useCallback, useEffect, useState } from 'react';
import {
  Alert, Modal, Pressable, ScrollView, StyleSheet, Text, TextInput, View,
} from 'react-native';
import Ionicons from '@expo/vector-icons/Ionicons';
import { useFocusEffect } from './useFocusEffect';
import RmsTicker from '../components/RmsTicker';
import ShortcutIcon from '../components/ShortcutIcon';
import { DEFAULT_SHORTCUTS, normalizeUrl, Shortcut } from '../data/shortcuts';
import { carregarUltimoLugar, formatarPosicao, UltimoLugar } from '../data/continuar';
import { cores, raio } from '../theme/cockpit';
import { useLayoutResponsivo } from '../theme/responsivo';

interface Props {
  shortcuts: Shortcut[];
  onChange: (list: Shortcut[]) => void;
  onOpen: (s: Shortcut) => void;
  onAbout: () => void;
  onInstall: () => void;
}

function dominio(url: string): string {
  try {
    return new URL(url).hostname.replace(/^www\./, '');
  } catch {
    return url;
  }
}

function saudacao(): string {
  const h = new Date().getHours();
  if (h < 12) return 'Bom dia';
  if (h < 18) return 'Boa tarde';
  return 'Boa noite';
}

export default function HomeScreen({ shortcuts, onChange, onOpen, onAbout, onInstall }: Props) {
  const layout = useLayoutResponsivo();
  const [modal, setModal] = useState(false);
  const [nome, setNome] = useState('');
  const [url, setUrl] = useState('');
  const [agora, setAgora] = useState(new Date());
  const [ultimo, setUltimo] = useState<UltimoLugar | null>(null);

  useEffect(() => {
    const t = setInterval(() => setAgora(new Date()), 30000);
    return () => clearInterval(t);
  }, []);

  useFocusEffect(useCallback(() => { carregarUltimoLugar().then(setUltimo); }, []));

  const hora = agora.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' });
  const aoVivo = shortcuts.filter((s) => s.categoria === 'ao-vivo');
  const larguraCard = `${100 / layout.colunas}%` as const;
  const posicao = formatarPosicao(ultimo?.posicaoSegundos);

  function adicionar() {
    const normalizada = normalizeUrl(url);
    if (!nome.trim() || !normalizada) {
      Alert.alert('Confira os dados', 'Informe um nome e um endereço válido, ex.: exemplo.com.br');
      return;
    }
    onChange([...shortcuts, { id: `custom-${Date.now()}`, name: nome.trim(), url: normalizada, custom: true }]);
    setNome(''); setUrl(''); setModal(false);
  }

  function remover(s: Shortcut) {
    Alert.alert('Remover atalho', `Remover “${s.name}” da biblioteca?`, [
      { text: 'Cancelar', style: 'cancel' },
      { text: 'Remover', style: 'destructive', onPress: () => onChange(shortcuts.filter((x) => x.id !== s.id)) },
    ]);
  }

  function cartao(item: Shortcut) {
    return (
      <View key={item.id} style={{ width: larguraCard, padding: 6 }}>
        <Pressable
          style={({ pressed }) => [
            styles.cartao,
            { minHeight: layout.alturaMinimaCard },
            pressed && styles.pressionado,
          ]}
          onPress={() => onOpen(item)}
          onLongPress={() => remover(item)}
          accessibilityLabel={`Abrir ${item.name}`}
        >
          <ShortcutIcon nome={item.name} url={item.url} tamanho={layout.tamanhoIcone} />
          <Text style={[styles.nome, { fontSize: layout.fonteNomeCard }]} numberOfLines={2}>
            {item.name}
          </Text>
          <Text style={styles.endereco} numberOfLines={1}>{dominio(item.url)}</Text>
          {item.categoria === 'ao-vivo' && (
            <View style={styles.seloVivo}><Text style={styles.seloVivoTexto}>● AO VIVO</Text></View>
          )}
        </Pressable>
      </View>
    );
  }

  return (
    <View style={styles.tela}>
      <View style={styles.brilho} />
      <View style={[styles.cabecalho, { paddingHorizontal: layout.margemLateral }]}>
        <View style={styles.marcaBloco}>
          <View style={styles.logo}><Ionicons name="play" size={24} color="#17102E" /></View>
          <View>
            <Text style={[styles.titulo, { fontSize: layout.fonteTitulo }]}>CarFree</Text>
            <Text style={styles.subtitulo}>{saudacao()} • grátis, sem mensalidade</Text>
          </View>
        </View>
        <View style={styles.cabecalhoDireita}>
          <Text style={styles.relogio}>{hora}</Text>
          <View style={styles.botoesTopo}>
            <Pressable onPress={onInstall} style={styles.botaoTopo} hitSlop={8}>
              <Text style={styles.botaoTopoTexto}>Instalar no carro</Text>
            </Pressable>
            <Pressable onPress={onAbout} style={styles.botaoTopo} hitSlop={8}>
              <Text style={styles.botaoTopoTexto}>Sobre</Text>
            </Pressable>
          </View>
        </View>
      </View>

      <ScrollView contentContainerStyle={styles.rolagem}>
        <View style={[styles.coluna, { maxWidth: layout.larguraMaximaConteudo, paddingHorizontal: layout.margemLateral - 6 }]}>
          {ultimo && (
            <Pressable
              style={({ pressed }) => [styles.continuar, pressed && styles.pressionado]}
              onPress={() =>
                onOpen({ id: ultimo.atalhoId, name: ultimo.nome, url: ultimo.url })
              }
              accessibilityLabel={`Continuar assistindo ${ultimo.nome}`}
            >
              <ShortcutIcon nome={ultimo.nome} url={ultimo.url} tamanho={layout.tamanhoIcone + 12} />
              <View style={styles.continuarTexto}>
                <Text style={styles.continuarRotulo}>CONTINUE DE ONDE PAROU</Text>
                <Text style={styles.continuarNome} numberOfLines={1}>{ultimo.nome}</Text>
                <Text style={styles.continuarDominio} numberOfLines={1}>
                  {dominio(ultimo.url)}{posicao ? ` • parou em ${posicao}` : ''}
                </Text>
              </View>
              <View style={styles.play}><Ionicons name="play" size={24} color="#17102E" /></View>
            </Pressable>
          )}

          {aoVivo.length > 0 && (
            <>
              <Text style={styles.secao}>● Canais ao vivo</Text>
              <View style={styles.grade}>{aoVivo.map(cartao)}</View>
            </>
          )}

          <Text style={styles.secao}>Sua biblioteca</Text>
          <View style={styles.grade}>{shortcuts.map(cartao)}</View>

          <View style={styles.rodape}>
            <Pressable
              style={({ pressed }) => [styles.botaoAdicionar, pressed && styles.pressionado]}
              onPress={() => setModal(true)}
            >
              <Text style={styles.botaoAdicionarTexto}>＋  Adicionar atalho</Text>
            </Pressable>
            <Pressable onPress={() => onChange(DEFAULT_SHORTCUTS)} hitSlop={8}>
              <Text style={styles.restaurar}>Restaurar atalhos padrão</Text>
            </Pressable>
            <Text style={styles.dica}>Toque para abrir • segure para remover</Text>
            <Text style={styles.aviso}>
              Use com o carro parado ou deixe o passageiro operar. Dirigir exige atenção total.
            </Text>
          </View>
        </View>
      </ScrollView>

      <RmsTicker />

      <Modal visible={modal} transparent animationType="slide" onRequestClose={() => setModal(false)}>
        <View style={styles.fundoModal}>
          <View style={[styles.caixaModal, { maxWidth: 560, width: '100%', alignSelf: 'center' }]}>
            <Text style={styles.tituloModal}>Novo atalho</Text>
            <Text style={styles.textoModal}>O ícone original do site é carregado automaticamente.</Text>
            <TextInput
              style={styles.campo}
              placeholder="Nome (ex.: Meu site)"
              placeholderTextColor={cores.textoFraco}
              value={nome}
              onChangeText={setNome}
            />
            <TextInput
              style={styles.campo}
              placeholder="Endereço (ex.: exemplo.com.br)"
              placeholderTextColor={cores.textoFraco}
              value={url}
              onChangeText={setUrl}
              autoCapitalize="none"
              keyboardType="url"
            />
            <View style={styles.botoesModal}>
              <Pressable style={[styles.botaoModal, styles.botaoCancelar]} onPress={() => setModal(false)}>
                <Text style={styles.textoCancelar}>Cancelar</Text>
              </Pressable>
              <Pressable style={[styles.botaoModal, styles.botaoSalvar]} onPress={adicionar}>
                <Text style={styles.textoSalvar}>Adicionar</Text>
              </Pressable>
            </View>
          </View>
        </View>
      </Modal>
    </View>
  );
}

const styles = StyleSheet.create({
  tela: { flex: 1, backgroundColor: cores.fundo },
  brilho: {
    position: 'absolute', width: 460, height: 460, borderRadius: 230,
    backgroundColor: cores.roxoRms, opacity: 0.22, top: -260, right: -170,
  },
  cabecalho: {
    flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center',
    paddingTop: 56, paddingBottom: 14, gap: 12, flexWrap: 'wrap',
  },
  marcaBloco: { flexDirection: 'row', alignItems: 'center', gap: 12 },
  logo: {
    width: 52, height: 52, borderRadius: 16, backgroundColor: cores.amareloRms,
    alignItems: 'center', justifyContent: 'center',
  },
  titulo: { color: cores.texto, fontWeight: '800', letterSpacing: -0.4 },
  subtitulo: { color: cores.textoSuave, marginTop: 2, fontSize: 13 },
  cabecalhoDireita: { alignItems: 'flex-end', gap: 6 },
  relogio: { color: cores.texto, fontSize: 20, fontWeight: '700' },
  botoesTopo: { flexDirection: 'row', gap: 8 },
  botaoTopo: {
    borderWidth: 1, borderColor: cores.bordaLuz, borderRadius: raio.pill,
    paddingHorizontal: 14, paddingVertical: 9, backgroundColor: cores.vidro, minHeight: 44,
    justifyContent: 'center',
  },
  botaoTopoTexto: { color: cores.texto, fontWeight: '700', fontSize: 13 },
  rolagem: { paddingBottom: 8, alignItems: 'center' },
  coluna: { width: '100%' },
  continuar: {
    flexDirection: 'row', alignItems: 'center', gap: 16,
    backgroundColor: cores.vidroForte, borderWidth: 1, borderColor: cores.bordaLuz,
    borderRadius: 28, padding: 18, marginHorizontal: 6, marginBottom: 18, minHeight: 112,
  },
  continuarTexto: { flex: 1 },
  continuarRotulo: { color: cores.amareloRms, fontWeight: '800', fontSize: 11, letterSpacing: 1.8 },
  continuarNome: { color: cores.texto, fontSize: 26, fontWeight: '800', marginTop: 3 },
  continuarDominio: { color: cores.textoSuave, marginTop: 3, fontSize: 14 },
  play: {
    width: 60, height: 60, borderRadius: 30, backgroundColor: cores.amareloRms,
    alignItems: 'center', justifyContent: 'center',
  },
  secao: { color: cores.texto, fontSize: 19, fontWeight: '800', marginHorizontal: 6, marginTop: 8, marginBottom: 6 },
  grade: { flexDirection: 'row', flexWrap: 'wrap' },
  cartao: {
    flex: 1, backgroundColor: cores.vidro, borderWidth: 1, borderColor: cores.borda,
    borderRadius: raio.card, padding: 16, justifyContent: 'center', gap: 4,
  },
  pressionado: { opacity: 0.82, transform: [{ scale: 0.985 }] },
  // Altura fixa de 2 linhas: cartões iguais, com nome curto ou longo.
  nome: { color: cores.texto, fontWeight: '700', marginTop: 10, lineHeight: 23, minHeight: 46 },
  endereco: { color: cores.textoFraco, fontSize: 12 },
  seloVivo: {
    position: 'absolute', top: 12, right: 12, backgroundColor: 'rgba(255,59,48,0.18)',
    borderRadius: 999, paddingHorizontal: 8, paddingVertical: 3,
  },
  seloVivoTexto: { color: '#FF6B61', fontWeight: '800', fontSize: 10, letterSpacing: 1 },
  rodape: { alignItems: 'center', paddingVertical: 20, gap: 14 },
  botaoAdicionar: {
    backgroundColor: cores.texto, borderRadius: raio.pill,
    paddingHorizontal: 26, paddingVertical: 15, minHeight: 56, justifyContent: 'center',
  },
  botaoAdicionarTexto: { color: '#0B0D16', fontWeight: '800', fontSize: 16 },
  restaurar: { color: cores.textoSuave, textDecorationLine: 'underline', fontSize: 14 },
  dica: { color: cores.textoFraco, fontSize: 12 },
  aviso: { color: '#FFD166', textAlign: 'center', paddingHorizontal: 28, fontSize: 13, lineHeight: 19 },
  fundoModal: { flex: 1, backgroundColor: 'rgba(0,0,0,0.7)', justifyContent: 'flex-end' },
  caixaModal: {
    backgroundColor: cores.fundoElevado, padding: 24, gap: 14,
    borderTopLeftRadius: 28, borderTopRightRadius: 28,
    borderWidth: 1, borderColor: cores.borda,
  },
  tituloModal: { color: cores.texto, fontSize: 22, fontWeight: '800' },
  textoModal: { color: cores.textoSuave, fontSize: 14 },
  campo: {
    backgroundColor: cores.vidro, color: cores.texto, borderRadius: 16,
    borderWidth: 1, borderColor: cores.borda, padding: 16, fontSize: 16, minHeight: 56,
  },
  botoesModal: { flexDirection: 'row', gap: 12 },
  botaoModal: { flex: 1, borderRadius: raio.pill, paddingVertical: 15, alignItems: 'center', minHeight: 56, justifyContent: 'center' },
  botaoCancelar: { borderWidth: 1, borderColor: cores.bordaLuz },
  botaoSalvar: { backgroundColor: cores.amareloRms },
  textoCancelar: { color: cores.texto, fontWeight: '700', fontSize: 16 },
  textoSalvar: { color: '#17102E', fontWeight: '800', fontSize: 16 },
});
