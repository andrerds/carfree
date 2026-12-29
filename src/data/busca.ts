/**
 * Barra "Site ou busca" da tela do carro.
 *
 * Regra: texto sem espaço e com ponto vira endereço (`https://<texto>`);
 * o resto vira busca do Google. Só `http` e `https` passam.
 *
 * A tela do carro usa a mesma regra em `plugins/android-auto/Busca.kt`.
 */
export function urlOuBusca(texto: string): string {
  const t = texto.trim();
  if (!t) return '';
  if (/^https?:\/\//i.test(t)) return t;
  // Outro esquema (ftp:, javascript:) não é site nem busca: fica de fora.
  if (/^[a-z][a-z0-9+.-]*:/i.test(t)) return '';
  const pareceSite = !/\s/.test(t) && /\.[a-z]{2,}([/:?#]|$)/i.test(t);
  return pareceSite ? `https://${t}` : `https://www.google.com/search?q=${encodeURIComponent(t)}`;
}
