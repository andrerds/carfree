# SPEC: melhorias na tela do carro

Base: 1.2.0 (navegador e teclado na multimídia). Referência de ideias: CarFlix. Código e visual são nossos.

## Objetivo

Usar o CarFree na multimídia sem precisar pegar o celular, e sempre saber o que o app está fazendo.

## Fora de escopo

- Bloqueio de anúncios (viola os termos dos serviços).
- Plano pago, limite de tempo ou anúncio de terceiros.
- Afrouxar a trava de vídeo com o carro em movimento.
- Fila "Próximo" e tema claro/escuro (reavaliar depois da Fase 3).
- SDK legado `CarActivity` (binários proprietários em repositório MIT).

## Regras para todas as fases

- Kotlin em `plugins/android-auto/`; todo arquivo novo entra em `ARQUIVOS_KOTLIN` no plugin.
- A `ActionStrip` aceita só um botão com texto; os demais são ícones brancos em `res/drawable`, gerados pelo plugin. Máximo de 4.
- A área desenhável é a de `onVisibleAreaChanged`, não a `Surface` inteira.
- Toda tela nova respeita a trava (`atualizarBloqueio`).
- Lógica pura (URL, ordenação, serialização) em funções sem Android, com um teste.

## Fase 1: pacote rápido

| # | Entrega | Aceite (observado no DHU) |
|---|---------|---------------------------|
| 1.1 | Barra de carregamento e "Abrindo…" (`onProgressChanged`, `onPageCommitVisible`) | Ao tocar num atalho, nunca aparece tela preta sem indicação |
| 1.2 | Botão recarregar | Recarrega a página atual sem voltar à biblioteca |
| 1.3 | Alternar versão computador ou celular (troca o user agent, guarda a escolha) | O site muda de layout e a escolha vale ao reabrir o app |
| 1.4 | Item "Site ou busca" na biblioteca, usando o teclado atual | `pluto.tv` abre o site; `jogo do flamengo` abre a busca |

Regra de 1.4: texto sem espaço e com ponto vira `https://<texto>`; o resto vira busca do Google. Só `http` e `https`. Teste unitário obrigatório.

## Fase 2: continuidade com o celular

| # | Entrega | Aceite |
|---|---------|--------|
| 2.1 | Continuar assistindo: guarda URL, título e segundo no `SharedPreferences`; aparece como primeiro item, com miniatura quando for YouTube | Fechar e reabrir o app volta ao mesmo vídeo, perto do mesmo ponto |
| 2.2 | Enviar do celular: em "Compartilhar → CarFree", opção "Abrir no carro" | Com o carro conectado, o link abre na multimídia; desconectado, o app avisa |

Decisão pendente antes da Fase 2: o celular e o carro dividem o mesmo "continuar de onde parou" (`src/data/continuar.ts`) ou cada um guarda o seu. Recomendação: dividir.

## Fase 3: tela inicial própria

Home desenhada na `Surface`, com abas Início, Sites, Navegador e Ajustes e relógio. Substitui a `GridTemplate`.
Só começa depois das fases 1 e 2 em uso no carro real. Precisa de mockup aprovado antes do código.

## Riscos

- Login do Google pode ser recusado em WebView.
- Netflix e Prime Video podem não reproduzir (DRM em display virtual). **Não testado.**
- Sites mudam o HTML e quebram a leitura do tempo do vídeo (2.1).
- A rolagem por arraste e a tela cheia ainda não têm verificação registrada.

## Verificações

```bash
npm run typecheck
node --test src/data/mesclar.test.mjs
npx expo prebuild --platform android
cd android && JAVA_HOME=$(/usr/libexec/java_home -v 17) ./gradlew assembleRelease
```

Mais o teste no DHU, ou no carro, de cada linha de aceite.
