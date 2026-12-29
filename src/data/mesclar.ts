import type { Shortcut } from './shortcuts';

/**
 * Aplica a lista publicada de canais à biblioteca da pessoa.
 * `vistos` são os ids que já vieram da lista: o que ela removeu não volta.
 */
export function mesclarCanais(lista: Shortcut[], canais: Shortcut[], vistos: string[]): Shortcut[] {
  const novos = new Map(canais.map((c) => [c.id, c]));
  const mantidos = lista
    .filter((s) => s.custom || !vistos.includes(s.id) || s.categoria !== 'ao-vivo' || novos.has(s.id))
    .map((s) => (!s.custom && novos.get(s.id)) || s);
  const atuais = new Set(lista.map((s) => s.id));
  return [...mantidos, ...canais.filter((c) => !atuais.has(c.id) && !vistos.includes(c.id))];
}

/** Só entra canal bem formado e com https: a lista vem da rede. */
export function validarCanais(dados: unknown): Shortcut[] {
  if (!Array.isArray(dados)) return [];
  return dados.slice(0, 30).flatMap((c) =>
    c && typeof c.id === 'string' && typeof c.name === 'string' &&
    typeof c.url === 'string' && c.url.startsWith('https://')
      ? [{ id: c.id, name: c.name, url: c.url, categoria: 'ao-vivo' as const }]
      : [],
  );
}
