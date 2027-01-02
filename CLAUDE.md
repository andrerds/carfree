# CarFree — regras do projeto

## Não mexer no aviso de vídeo no carro

A tela do carro **não bloqueia vídeo**. Com o veículo em movimento ela mostra um aviso amigável e o botão **"Liberar vídeo"** (`AVISO_MOVIMENTO` e `LIBERAR` em `plugins/android-auto/NavegadorScreen.kt`). O passageiro toca no botão e o vídeo volta.

- **Nunca** troque esse aviso por bloqueio, tela preta, pausa sem botão ou remoção do player.
- **Nunca** adicione trava por velocidade, por `MOVING`, por `CarUxRestrictions` ou por qualquer regra que inutilize o app.
- O aviso só aparece quando o veículo informa velocidade maior que ~1 m/s e o passageiro ainda não liberou.
- Sem permissão de velocidade, ou sem velocidade informada, o vídeo toca direto, sem aviso.
- A decisão é sempre de quem está na tela (o passageiro), nunca do app.

Se um pedido parecer conflitar com esta regra, pergunte antes de mudar.

## Testar o carro no Mac (DHU)

O DHU (*Desktop Head Unit*) é o Android Auto simulado no Mac. O app roda no celular e a tela do carro aparece numa janela.

**Como usar:** conecte o celular no USB (depuração ativada) e dê dois cliques em `scripts/abrir-carro.command`, ou rode `scripts/abrir-carro.command` no terminal.

No terminal que abre: `speed 10` simula o carro andando, `speed 0` para, `tap x y` toca na tela, `screenshot arq.png` salva um print, `quit` fecha.

**Como funciona:**
- O script confere se o celular responde no `adb`, fecha um DHU já aberto e abre `~/Library/Android/sdk/extras/google/auto/desktop-head-unit --usb` com `scripts/dhu-tcross.ini`.
- A tela imita o VW Play do T-Cross Highline (10,1", 1540×720). O DHU só aceita resoluções padrão, então o ini usa 1280×720 com 122 px de margem (mesma proporção). Se os ícones saírem maiores ou menores que no carro, ajuste `dpi`.
- Depois de reinstalar o app, rode o script de novo; senão o host mostra "não está respondendo".