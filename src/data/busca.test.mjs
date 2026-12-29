import assert from 'node:assert/strict';
import { test } from 'node:test';
import { urlOuBusca } from './busca.ts';

test('texto sem espaço e com ponto abre o site', () => {
  assert.equal(urlOuBusca('pluto.tv'), 'https://pluto.tv');
  assert.equal(urlOuBusca(' www.youtube.com/@CazeTV/streams '), 'https://www.youtube.com/@CazeTV/streams');
  assert.equal(urlOuBusca('https://vimeo.com/1'), 'https://vimeo.com/1');
});

test('frase com espaço vira busca do Google', () => {
  assert.equal(
    urlOuBusca('jogo do flamengo'),
    'https://www.google.com/search?q=jogo%20do%20flamengo',
  );
  assert.equal(urlOuBusca('flamengo'), 'https://www.google.com/search?q=flamengo');
});

test('recusa esquema que não é http ou https e texto vazio', () => {
  assert.equal(urlOuBusca('ftp://arquivo.com'), '');
  assert.equal(urlOuBusca('javascript:alert(1)'), '');
  assert.equal(urlOuBusca('   '), '');
});
