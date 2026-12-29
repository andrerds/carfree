import assert from 'node:assert/strict';
import { test } from 'node:test';
import { mesclarCanais, validarCanais } from './mesclar.ts';
import { maisNova } from './versao.ts';

const c = (id, url = `https://${id}.tv`) => ({ id, name: id, url, categoria: 'ao-vivo' });

test('adiciona novo, atualiza existente, tira o que saiu e não traz o removido', () => {
  const meu = { id: 'meu', name: 'meu', url: 'https://meu.com', custom: true };
  const lista = [c('a'), c('saiu'), meu];
  const r = mesclarCanais(lista, [c('a', 'https://a2.tv'), c('removido'), c('novo')], ['a', 'saiu', 'removido']);
  assert.deepEqual(r.map((s) => s.id), ['a', 'meu', 'novo']);
  assert.equal(r[0].url, 'https://a2.tv');
});

test('recusa entrada inválida ou sem https', () => {
  assert.equal(validarCanais({}).length, 0);
  assert.equal(validarCanais([null, { id: 'x', name: 'x', url: 'javascript:alert(1)' }, c('ok')]).length, 1);
});

test('compara versões número a número', () => {
  assert.ok(maisNova('v1.10.0', '1.9.3'));
  assert.ok(!maisNova('1.1.0', '1.1.0'));
  assert.ok(!maisNova('v1.0.2', '1.1.0'));
});
