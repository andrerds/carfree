# SPEC: melhorias na tela do carro

Base: 1.2.0 (navegador e teclado na multimídia). Referência de ideias: CarFlix. Código e visual são nossos.

## Objetivo

Usar o CarFree na multimídia sem precisar pegar o celular, e sempre saber o que o app está fazendo.

## Melhorias pedidas

| Função | O que faz | Valor | Esforço | Onde |
|---|---|---|---|---|
| Continuar assistindo | Cartão com a capa do último vídeo, para voltar de onde parou | Alto | Médio | 2.1 |
| Enviar do celular para o carro | Compartilha um link no celular e ele abre na tela do carro | Alto | Médio | 2.2 |
| Barra "Site ou busca" | Digita um endereço ou pesquisa sem precisar de atalho | Alto | Baixo | 1.4 |
| Barra de carregamento e "Abrindo…" | Mostra que o toque funcionou, em vez de tela preta | Alto | Baixo | 1.1 |
| Recarregar | Destrava uma página que travou | Médio | Baixo | 1.2 |
| Versão computador ou celular | Alterna o layout do site | Médio | Baixo | 1.3 |
| Qualidade do vídeo | Automática ou máxima, útil para poupar dados | Médio | Médio | 4.1 |
| Fila "Próximo" | Enfileira vídeos e toca em sequência | Médio | Alto | 4.2 |
| Tema claro, escuro ou automático | Acompanha o dia e a noite do carro | Baixo | Médio | 4.3 |
| Relógio e abas (Home, Sites, Navegador, Ajustes) | Tela inicial própria no lugar da grade padrão | Médio | Alto | 3 |

## Fora de escopo

- Bloqueio de anúncios (viola os termos dos serviços).
- Plano pago, limite de tempo ou anúncio de terceiros.
- Travar o vídeo: com o carro em movimento fica só o aviso com o botão "Liberar vídeo", como já é hoje.
- SDK legado `CarActivity` (binários proprietários em repositório MIT).

## Regras para todas as fases

- Kotlin em `plugins/android-auto/`; todo arquivo novo entra em `ARQUIVOS_KOTLIN` no plugin.
- A `ActionStrip` aceita só um botão com texto; os demais são ícones brancos em `res/drawable`, gerados pelo plugin. Máximo de 4.
- A área desenhável é a de `onVisibleAreaChanged`, não a `Surface` inteira.
- Toda tela nova mantém o aviso de movimento com o botão "Liberar vídeo" (`atualizarAviso`), nunca um bloqueio.
- Lógica pura (URL, ordenação, serialização) em funções sem Android, com um teste.

## Fase 0: correções antes de publicar

> Feito na 1.3.0: 0.3 (`onRenderProcessGone`) e 0.4 (a página volta igual depois que o carro recria a tela).
>
> Feito na 1.4.0: 0.1 e 0.2. O 0.2 saiu como a regra do `CLAUDE.md` pede: sem a permissão de velocidade aparece um lembrete no topo com o botão **"Permitir"** (pede de novo), e o vídeo continua tocando; o aviso não bloqueia nada.

| # | Entrega | Aceite |
|---|---------|--------|
| 0.1 | Aceitar só hosts conhecidos (`HostValidator` com `hosts_allowlist_sample`; todos apenas em debug) | O DHU conecta; outro app não consegue fazer bind |
| 0.2 | Sem permissão de velocidade, avisar e pedir de novo | Com a permissão negada, o vídeo não toca sem aviso |
| 0.3 | Tratar `onRenderProcessGone` | Queda do renderer não derruba o app |
| 0.4 | Manter a página quando o carro recria a tela | Mudar o layout não volta à URL inicial |

## Fase 1: pacote rápido

> Feito na 1.3.0: 1.1 (barra e "Abrindo…"), 1.2 (recarregar) e 1.3 (versão computador ou celular, guardada).
>
> Feito na 1.4.0: 1.4. A biblioteca ganhou o cartão **"Site ou busca"**; ele abre uma página desenhada na própria tela do carro, com campo de texto e o teclado atual. A regra vive em `src/data/busca.ts` (com teste) e em `plugins/android-auto/Busca.kt`.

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

> Feito na 1.4.0 (parcial): o carro grava URL e título em `ultimo_json` e a biblioteca mostra o cartão **"Continuar: título"** antes do "Site ou busca". Falta o segundo do vídeo e a miniatura do YouTube.
| 2.2 | Enviar do celular: em "Compartilhar → CarFree", opção "Abrir no carro" | Com o carro conectado, o link abre na multimídia; desconectado, o app avisa |

Decisão pendente antes da Fase 2: o celular e o carro dividem o mesmo "continuar de onde parou" (`src/data/continuar.ts`) ou cada um guarda o seu. Recomendação: dividir.

## Fase 3: tela inicial própria

Home desenhada na `Surface`, com abas Início, Sites, Navegador e Ajustes e relógio. Substitui a `GridTemplate`.
Só começa depois das fases 1 e 2 em uso no carro real. Precisa de mockup aprovado antes do código.

## Fase 4: extras

| # | Entrega | Aceite |
|---|---------|--------|
| 4.1 | Qualidade do vídeo: automática ou máxima, só onde o player permitir | A escolha vale no próximo vídeo |
| 4.2 | Fila "Próximo": enfileirar e tocar em sequência | Ao terminar um vídeo, o próximo começa |
| 4.3 | Tema claro, escuro ou automático (depende da Fase 3) | Automático acompanha o dia e a noite do carro |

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
