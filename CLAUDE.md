# CarFree — regras do projeto

## Não mexer no aviso de vídeo no carro

A tela do carro **não bloqueia vídeo**. Com o veículo em movimento ela mostra um aviso amigável e o botão **"Liberar vídeo"** (`AVISO_MOVIMENTO` e `LIBERAR` em `plugins/android-auto/NavegadorScreen.kt`). O passageiro toca no botão e o vídeo volta.

- **Nunca** troque esse aviso por bloqueio, tela preta, pausa sem botão ou remoção do player.
- **Nunca** adicione trava por velocidade, por `MOVING`, por `CarUxRestrictions` ou por qualquer regra que inutilize o app.
- O aviso só aparece quando o veículo informa velocidade maior que ~1 m/s e o passageiro ainda não liberou.
- Sem permissão de velocidade, ou sem velocidade informada, o vídeo toca direto, sem aviso.
- A decisão é sempre de quem está na tela (o passageiro), nunca do app.

Se um pedido parecer conflitar com esta regra, pergunte antes de mudar.
