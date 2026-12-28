import { useWindowDimensions } from 'react-native';

/**
 * Responsivo para carro de verdade.
 *
 * O CarFree roda em três realidades de tela:
 * - Celular em pé (compacta): grade de 2 colunas, alvos grandes.
 * - Celular deitado / multimídia média (média): 3 colunas.
 * - Multimídia larga/panorâmica (larga): 4–5 colunas, conteúdo com
 *   largura máxima para não esticar até perder a leitura em relance.
 *
 * Breakpoints (largura em dp):
 * - compacta:  < 600          -> 2 colunas
 * - média:     600 – 1023     -> 3 colunas
 * - larga:     >= 1024        -> 4 colunas (5 se panorâmica, proporção >= 1.9)
 *
 * Regras que valem em qualquer tamanho: alvo de toque >= 56dp, ícone
 * do serviço sempre grande, nada cortado nas bordas, faixa RMS sempre
 * visível embaixo sem cobrir conteúdo.
 */
export type FaixaTela = 'compacta' | 'media' | 'larga';

export interface LayoutResponsivo {
  faixa: FaixaTela;
  largura: number;
  altura: number;
  panoramica: boolean;
  colunas: number;
  /** Largura máxima do conteúdo central (telas muito largas não esticam). */
  larguraMaximaConteudo: number;
  /** Tamanho do ícone original do serviço nos cards da grade. */
  tamanhoIcone: number;
  alturaMinimaCard: number;
  fonteTitulo: number;
  fonteNomeCard: number;
  margemLateral: number;
}

export function layoutPara(largura: number, altura: number): LayoutResponsivo {
  const panoramica = altura > 0 && largura / altura >= 1.9;
  if (largura < 600) {
    return {
      faixa: 'compacta', largura, altura, panoramica,
      colunas: 2, larguraMaximaConteudo: largura,
      tamanhoIcone: 60, alturaMinimaCard: 142,
      fonteTitulo: 25, fonteNomeCard: 17, margemLateral: 16,
    };
  }
  if (largura < 1024) {
    return {
      faixa: 'media', largura, altura, panoramica,
      colunas: 3, larguraMaximaConteudo: 980,
      tamanhoIcone: 68, alturaMinimaCard: 156,
      fonteTitulo: 29, fonteNomeCard: 18, margemLateral: 22,
    };
  }
  return {
    faixa: 'larga', largura, altura, panoramica,
    colunas: panoramica ? 5 : 4, larguraMaximaConteudo: 1440,
    tamanhoIcone: 76, alturaMinimaCard: 168,
    fonteTitulo: 33, fonteNomeCard: 19, margemLateral: 28,
  };
}

/** Hook: recalcula o layout ao girar o aparelho ou mudar a janela. */
export function useLayoutResponsivo(): LayoutResponsivo {
  const { width, height } = useWindowDimensions();
  return layoutPara(width, height);
}
