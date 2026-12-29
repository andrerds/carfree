package br.com.rmscorretora.carfree.car

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

const val APAGAR = "⌫"
const val ENVIAR = "Buscar"
const val FECHAR = "▼"
const val LIMPAR = "Limpar"
private const val ESPACO = "espaço"
private const val SHIFT = "⇧"
private const val TRAVADO = "⇪"
private const val LETRAS = "abc"
private const val SIMBOLOS = "?123"
private const val ACENTOS = "áéí"

private val PAGINAS = mapOf(
  LETRAS to listOf(
    "1 2 3 4 5 6 7 8 9 0",
    "q w e r t y u i o p",
    "a s d f g h j k l ç",
    "$SHIFT z x c v b n m $APAGAR",
    "$FECHAR $SIMBOLOS $ACENTOS , $ESPACO . $ENVIAR",
  ),
  SIMBOLOS to listOf(
    "1 2 3 4 5 6 7 8 9 0",
    "@ # \$ % & * - + ( )",
    "! ? \" ' : ; / \\ = _",
    "< > [ ] { } | ~ ^ $APAGAR",
    "$FECHAR $LETRAS $LIMPAR , $ESPACO . $ENVIAR",
  ),
  ACENTOS to listOf(
    "á à â ã é ê í ó ô õ",
    "ú ü ç ñ º ª ° § € £",
    "¿ ¡ « » “ ” • … × ÷",
    "$SHIFT www. .com .br https:// @gmail.com $APAGAR",
    "$FECHAR $LETRAS $LIMPAR , $ESPACO . $ENVIAR",
  ),
)

private val NORMAL = Color.rgb(52, 56, 72)
private val ESPECIAL = Color.rgb(34, 37, 50)
private val APERTADA = Color.rgb(120, 130, 170)
private val DESTAQUE = Color.rgb(58, 110, 220)

/**
 * Teclado desenhado dentro da tela do carro: o teclado do Android não aparece
 * num display virtual. Teclas não pegam foco, para o campo da página não perdê-lo.
 */
fun criarTeclado(context: Context, aoTocar: (String) -> Unit): View {
  val metricas = context.resources.displayMetrics
  // Tecla alta para acertar fácil, sem tomar a tela em centrais pequenas.
  val alturaTecla = minOf((58 * metricas.density).toInt(), metricas.heightPixels / 11)
  val raio = 8 * metricas.density

  // 0 = minúsculas, 1 = só a próxima maiúscula, 2 = Caps Lock.
  var caixa = 0
  val letras = mutableListOf<TextView>()
  val shifts = mutableListOf<TextView>()
  val paginas = mutableMapOf<String, View>()

  fun pintar(botao: TextView, cor: Int) {
    botao.background = GradientDrawable().apply { setColor(cor); cornerRadius = raio }
  }

  fun aplicarCaixa() {
    letras.forEach { it.text = if (caixa == 0) it.tag as String else (it.tag as String).uppercase() }
    shifts.forEach {
      it.text = if (caixa == 2) TRAVADO else SHIFT
      pintar(it, if (caixa == 0) ESPECIAL else DESTAQUE)
    }
  }

  val teclado = FrameLayout(context).apply {
    setBackgroundColor(Color.rgb(18, 20, 28))
    isClickable = true
  }

  for ((nome, linhas) in PAGINAS) {
    val pagina = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
    for (linha in linhas) {
      val fileira = LinearLayout(context)
      for (tecla in linha.split(" ")) {
        val letra = tecla.length == 1 && tecla[0].isLetter() && tecla[0] !in "ºª"
        val comum = letra || (tecla.length == 1 && tecla !in listOf(SHIFT, APAGAR, FECHAR))
        val cor = when {
          tecla == ENVIAR -> DESTAQUE
          comum || tecla == ESPACO -> NORMAL
          else -> ESPECIAL
        }
        val botao = TextView(context)
        botao.text = tecla
        botao.tag = tecla
        botao.textSize = if (tecla.length == 1) 24f else 17f
        botao.gravity = Gravity.CENTER
        botao.setTextColor(Color.WHITE)
        pintar(botao, cor)
        if (letra) letras.add(botao)
        if (tecla == SHIFT) shifts.add(botao)
        botao.setOnClickListener {
          // Pisca a tecla: é o único retorno de que o toque entrou.
          if (tecla != SHIFT) {
            pintar(botao, APERTADA)
            botao.postDelayed({ pintar(botao, cor) }, 120)
          }
          when (tecla) {
            SHIFT -> {
              caixa = (caixa + 1) % 3
              aplicarCaixa()
            }
            LETRAS, SIMBOLOS, ACENTOS -> paginas.forEach { (n, p) ->
              p.visibility = if (n == tecla) View.VISIBLE else View.GONE
            }
            ESPACO -> aoTocar(" ")
            else -> {
              aoTocar(botao.text.toString())
              if (letra && caixa == 1) {
                caixa = 0
                aplicarCaixa()
              }
            }
          }
        }
        val peso = when (tecla) {
          ESPACO -> 4f
          ENVIAR -> 2f
          SHIFT, APAGAR -> 1.5f
          else -> 1f
        }
        fileira.addView(
          botao,
          LinearLayout.LayoutParams(0, alturaTecla, peso).apply { setMargins(3, 3, 3, 3) },
        )
      }
      pagina.addView(fileira)
    }
    pagina.visibility = if (nome == LETRAS) View.VISIBLE else View.GONE
    paginas[nome] = pagina
    teclado.addView(pagina)
  }
  return teclado
}
