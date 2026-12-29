/** "v1.10.0" é mais nova que "1.9.3"? Compara número a número. */
export function maisNova(candidata: string, atual: string): boolean {
  const partes = (v: string) => v.replace(/^v/, '').split('.').map((n) => parseInt(n, 10) || 0);
  const a = partes(candidata);
  const b = partes(atual);
  for (let i = 0; i < Math.max(a.length, b.length); i++) {
    if ((a[i] ?? 0) !== (b[i] ?? 0)) return (a[i] ?? 0) > (b[i] ?? 0);
  }
  return false;
}
