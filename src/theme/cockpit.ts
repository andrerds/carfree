/**
 * Tema "cockpit moderno" do CarFree (v1).
 *
 * Referências de mercado pesquisadas em 28/12/2026:
 * - Android Auto (redesign Material 3 Expressive): cards flutuantes sobre
 *   fundo edge-to-edge, cantos bem arredondados, cor de destaque que
 *   "vaza" do conteúdo para o card.
 * - Tesla / Rivian: subtração radical, superfícies escuras de vidro,
 *   UMA cor de voltagem usada com parcimônia (aqui, o amarelo RMS),
 *   tipografia grande e hierarquia por tamanho, não por enfeite.
 * - Mercedes MBUX / BMW iDrive: matriz de ícones grandes e reconhecíveis,
 *   área de toque ampla, tudo a 1 toque, leitura em relance de 2 segundos.
 *
 * Tradução para o CarFree: fundo preto-azulado profundo com brilho
 * ambiente roxo (RMS), cards de vidro escuro com borda fina luminosa,
 * ícones originais dos serviços em tiles grandes, amarelo RMS só nos
 * pontos de ação/publicidade. Alvos >= 56dp, contraste alto.
 */
export const cores = {
  fundo: '#05060B',
  fundoElevado: '#0B0D16',
  vidro: 'rgba(255,255,255,0.055)',
  vidroForte: 'rgba(255,255,255,0.09)',
  borda: 'rgba(255,255,255,0.10)',
  bordaLuz: 'rgba(255,255,255,0.18)',
  texto: '#F5F6FA',
  textoSuave: '#A7ABC0',
  textoFraco: '#6E7288',
  amareloRms: '#FFB801',
  roxoRms: '#5B3CC4',
  roxoProfundo: '#2A1B5E',
  rosaRms: '#C13B8F',
  sucesso: '#2FD67B',
};

export const raio = { card: 24, tile: 18, pill: 999 };
