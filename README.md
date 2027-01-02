# 🚗 CarFree

**Navegador de atalhos de vídeo e sites para o celular e para a tela do carro (Android Auto) — gratuito, open source, sem mensalidade.**

## Por que ele existe

Tem gente cobrando mensalidade só para você abrir um site de vídeo na tela do carro. O conteúdo já é seu — você já paga (ou usa grátis) o serviço de vídeo. O CarFree é o atalho, e atalho não se cobra: **é grátis para sempre, para quem não tem como assinar nada.**

O app não hospeda vídeo nenhum, não contorna login nem pagamento de ninguém e não tem site de pirataria na lista. Ele abre os **serviços oficiais** (YouTube, Pluto TV, CazéTV, SBT, Record, Twitch, Netflix, Prime Video, Vimeo, Dailymotion, Spotify e os atalhos que você adicionar), sempre na sua própria conta.

**Quem quiser pode modificar o código** (licença MIT). Mas a versão que você baixa já vem com tudo funcionando: biblioteca com ícones originais, canais ao vivo, continuar de onde parou, controles grandes e a tela do carro sincronizada. Não precisa montar nada.

## O que ele faz

- **Biblioteca com ícones originais** de cada serviço (carregados do próprio site, como um navegador faz com o favicon) — reconhecimento instantâneo, sem limite apertado: até 40 atalhos sincronizados com a tela do carro.
- **Canais ao vivo oficiais e gratuitos**: Pluto TV, CazéTV, SBT e Record ao vivo, Twitch.
- **Continue de onde parou**: o app guarda a página exata onde você saiu e, quando o player permite, o segundo do vídeo; ao reabrir, volta para lá e tenta retomar no ponto certo.
- **Controles rápidos grandes** no navegador: voltar, avançar, recarregar, tela cheia e fechar — alvos de toque amplos, leitura em relance.
- **Responsivo para carro de verdade**: compacta (< 600dp, 2 colunas), média (600–1023dp, 3 colunas) e larga/panorâmica (≥ 1024dp, 4–5 colunas), no celular e na multimídia, sem nada cortado.
- **Android Auto**: a mesma biblioteca aparece na tela do carro; tocar abre o site ali mesmo, num navegador próprio com teclado (maiúsculas, símbolos e acentos), barra de carregamento, **recarregar** e **versão computador ou celular**. Tem também **Site ou busca** (digita o endereço ou o que quer ver, sem precisar de atalho) e o cartão **Continuar**, que volta à última página vista no carro.

- **Compartilhar para o CarFree**: no YouTube (ou outro app), toque em "Compartilhar", escolha CarFree e confirme.
- **Cockpit na tela do carro**: velocidade e hora à esquerda, todos os atalhos numa tela só e o letreiro da RMS embaixo.
- **Atualização dentro do app**: ele consulta as releases deste repositório e avisa quando há versão nova.
- **Canais atualizáveis**: a lista ao vivo vem de [`canais.json`](canais.json), sem precisar instalar APK novo.

## A única propaganda (transparência total)

A propaganda é só da **RMS Corretora** — planos de saúde e seguros auto, residencial e empresarial em Cariacica/ES, WhatsApp (27) 99809-8339, [rmscorretora.com.br](https://rmscorretora.com.br) — com o **logo oficial da RMS**, sempre com selo PUBLICIDADE, de dois jeitos:

1. Uma **faixa com scroll horizontal** embaixo das telas principais (toque abre o site da RMS).
2. Um **banner de tela toda por 3 segundos** quando você volta para o app depois de trocar de app (some sozinho, tem botão de fechar, toque abre o site, no máximo 1 vez a cada 15 minutos para não irritar). Na tela do carro ele aparece a cada troca de atalho e a cada volta ao CarFree; o toque só fecha.

É isso que sustenta o projeto. Nenhum anúncio de terceiros, nenhum rastreamento, nenhuma venda de dados. Se você fizer um fork, pode trocar a propaganda — a licença MIT permite.

## ⚠️ Segurança ao dirigir

Vídeo e direção não combinam. **Na tela do carro, com o veículo em movimento aparece um aviso e o vídeo pausa** (quando ele informa a velocidade). Quem está na tela toca em "Liberar vídeo" e o vídeo volta. O motorista mantém os olhos na estrada. O app foi desenhado para leitura rápida (alvos grandes, alto contraste, poucos elementos por tela), mas nenhuma interface substitui atenção.

## Como instalar no carro (passo a passo)

Uns 2 minutos, sem jargão. O mesmo passo a passo está dentro do app, em **Instalar no carro**.

Este app é distribuído por **APK direto, fora da Play Store**. O motivo: as regras do Android Auto na Play Store não permitem apps de vídeo/navegador projetados na tela do carro, então projetos assim vivem fora da loja.

1. **Baixe o CarFree** — no celular Android, baixe o arquivo `carfree.apk` na aba **Releases** deste repositório. É grátis e não pede cadastro nem cartão.
2. **Permita a instalação** — abra o arquivo baixado. O Android vai avisar que ele veio de fora da loja: toque em Configurações, ligue **"Permitir desta fonte"** e volte para instalar. Isso é normal para app fora da Play Store.
3. **Monte sua biblioteca** — abra o CarFree: YouTube, canais ao vivo e outros já vêm prontos, com o ícone original de cada serviço. Toque em "Adicionar atalho" para colocar os seus sites e faça login nas suas contas uma vez, aqui no celular.
4. **Conecte o celular ao carro** — carro ligado e parado (no P), conecte do jeito que você já usa o Android Auto: cabo USB ou sem fio, se o seu carro tiver.
5. **Libere e abra no carro** — no app, em **Instalar no carro**, toque em **Liberar no carro** e confirme. O CarFree se reinstala declarando a Play Store como origem, porque o Android Auto só lista apps templated instalados de fonte confiável; ele **não** foi revisado pela Play Store. Os atalhos continuam. Se ainda não aparecer, ligue **Fontes desconhecidas** nas configurações de desenvolvedor do Android Auto (Configurações do Android Auto → tocar 10× em Versão → menu ⋮ → Configurações do desenvolvedor). Depois reconecte o celular e procure o CarFree no Android Auto. A tela **Instalar no carro** mostra um diagnóstico com a origem de instalação registrada — se não listar, fotografe essa linha.
6. **Toque e assista** — na multimídia, toque no atalho: o site abre na própria tela do carro. Na primeira vez, autorize no celular o acesso à velocidade do carro. Com o carro em movimento, o vídeo pausa e aparece um aviso; toque em "Liberar vídeo" para assistir.

> **Como funciona na multimídia:** o app usa o template de navegação da Car App Library, que entrega uma `Surface`; sobre ela desenhamos um `WebView`. Alguns sites podem recusar login ou reprodução em navegador embutido. O aviso de movimento só aparece quando o veículo informa a velocidade, e o próprio passageiro pode liberar o vídeo.

## Como compilar

Pré-requisitos: Node 20+, JDK 17 e Android SDK (ou Android Studio).

```bash
npm install
npx expo prebuild --platform android   # gera a pasta android/ com o módulo do carro
cd android
./gradlew assembleRelease              # APK em app/build/outputs/apk/release/app-release.apk
```

> Sem configurar nada, o APK sai com a chave debug do template (só para teste). O APK das Releases é assinado com a keystore própria do mantenedor, que fica fora do repositório, passada ao Gradle pelas propriedades `android.injected.signing.store.file`, `store.password`, `key.alias` e `key.password`.

### Publicar no GitHub (mantenedor)

```bash
gh repo create carfree --public --source=. --remote=origin \
  --description "Navegador de atalhos de vídeo para celular e Android Auto — grátis e open source, sem mensalidade" --push
gh release create v1.0.0 android/app/build/outputs/apk/release/app-release.apk \
  --title "CarFree 1.0.0" \
  --notes "Primeira versão: gratuita, open source (MIT), sem mensalidade. Ícones originais dos serviços, canais ao vivo, continue de onde parou, biblioteca sincronizada com o Android Auto e só a publicidade da RMS Corretora."
```

Para desenvolver no celular (requer build de desenvolvimento, pois há módulo nativo):

```bash
npx expo run:android
```

### Como funciona por dentro

- **Celular:** Expo / React Native (TypeScript). Biblioteca de atalhos com persistência local (AsyncStorage), WebView em tela cheia com modo desktop opcional e controles grandes.
- **Responsivo:** breakpoints em `src/theme/responsivo.ts` (compacta/média/larga-panorâmica) — grade, ícones e fontes mudam por largura, alvos sempre ≥ 56dp.
- **Continue de onde parou:** `src/data/continuar.ts` guarda atalho + URL exata + segundo do vídeo (lido do player a cada 5s por script genérico nosso, sem contornar nada).
- **Sincronização:** o módulo local `modules/carfree-sync` (Kotlin) espelha os atalhos no `SharedPreferences` sempre que a biblioteca muda.
- **Carro:** módulo Android Auto em Kotlin (`CarAppService` + `Session` + `Screen`, navegador e teclado, em `plugins/android-auto/`), injetado no projeto pelo config plugin `plugins/withCarFreeAndroidAuto.js` durante o `prebuild`. A tela do carro lê o mesmo `SharedPreferences` — a biblioteca é uma só.
- **Design cockpit moderno:** fundo preto-azulado profundo com brilho ambiente roxo RMS, cards de vidro escuro com borda luminosa, uma única cor de voltagem (amarelo RMS `#FFB801`) nos pontos de ação — inspirado nos cockpits atuais (Android Auto Material 3 Expressive, Tesla/Rivian, Mercedes MBUX/BMW iDrive). Tokens em `src/theme/cockpit.ts`.
- **Ícones originais dos serviços:** cada atalho mostra o ícone real do serviço, carregado em tempo de execução do próprio domínio — como um navegador faz com o favicon da aba (`src/components/ShortcutIcon.tsx`; no carro, o módulo Kotlin busca o mesmo favicon). **Nenhum logo de terceiro é embutido neste repositório.**
- **Logo RMS:** arquivo oficial da RMS Corretora em `assets/rms-logo.png` (e `rms-logo-claro.png`, o mesmo logo com a assinatura em branco para fundo escuro), usado no banner de 3s e na faixa.

## Como contribuir

1. Faça um fork e crie uma branch (`git checkout -b minha-melhoria`).
2. Mantenha os textos em pt-BR e a lista padrão só com serviços oficiais/legais.
3. Rode `npm run typecheck` antes de abrir o pull request.
4. Descreva o que mudou e, se mexeu no visual, anexe imagem.

## Licença

[MIT](LICENSE) — use, estude, modifique e compartilhe. Só não cobre mensalidade de quem não tem como pagar. 💜
