package br.com.rmscorretora.carfree.car

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextClock
import android.widget.TextView

/** Peças do cockpit "Trilho": coluna de velocidade e letreiro da RMS. */

private val AMARELO = Color.parseColor("#FFB801")
private val TINTA = Color.parseColor("#17102E")
private val FUNDO = Color.parseColor("#05060B")
private val SUAVE = Color.parseColor("#A7ABC0")

fun dp(context: Context, valor: Int) = (valor * context.resources.displayMetrics.density).toInt()

private fun rotulo(context: Context, conteudo: String, tamanho: Float, cor: Int) =
  TextView(context).apply {
    text = conteudo
    textSize = tamanho
    gravity = Gravity.CENTER
    setTextColor(cor)
    typeface = Typeface.DEFAULT_BOLD
  }

private fun arredondado(context: Context, cor: Int, raio: Int) = GradientDrawable().apply {
  setColor(cor)
  cornerRadius = dp(context, raio).toFloat()
}

/** Botão amarelo em pílula, grande o bastante para tocar no carro. */
fun destacar(botao: TextView) {
  val c = botao.context
  botao.textSize = 22f
  botao.isAllCaps = false
  botao.typeface = Typeface.DEFAULT_BOLD
  botao.setTextColor(TINTA)
  botao.background = arredondado(c, AMARELO, 40)
  botao.setPadding(dp(c, 32), dp(c, 14), dp(c, 32), dp(c, 14))
}

/** Coluna fixa: velocidade, traço amarelo e hora. */
fun criarTrilho(context: Context, velocidade: TextView): View = LinearLayout(context).apply {
  orientation = LinearLayout.VERTICAL
  gravity = Gravity.CENTER
  setBackgroundColor(FUNDO)
  velocidade.apply {
    textSize = 64f
    gravity = Gravity.CENTER
    setTextColor(Color.WHITE)
    typeface = Typeface.DEFAULT_BOLD
  }
  addView(velocidade)
  addView(rotulo(context, "km/h", 21f, SUAVE))
  addView(
    View(context).apply { background = arredondado(context, AMARELO, 4) },
    LinearLayout.LayoutParams(dp(context, 64), dp(context, 4)).apply {
      topMargin = dp(context, 14)
      bottomMargin = dp(context, 14)
    },
  )
  addView(
    TextClock(context).apply {
      format24Hour = "HH:mm"
      format12Hour = "HH:mm"
      textSize = 28f
      setTextColor(SUAVE)
      gravity = Gravity.CENTER
    },
  )
}

/** Velocidade por cima do vídeo em tela cheia, onde o trilho some. */
fun criarPilula(context: Context) = TextView(context).apply {
  textSize = 30f
  setTextColor(Color.WHITE)
  typeface = Typeface.DEFAULT_BOLD
  background = arredondado(context, Color.argb(190, 5, 6, 11), 40)
  setPadding(dp(context, 20), dp(context, 8), dp(context, 20), dp(context, 8))
  visibility = View.GONE
}

/** Letreiro de publicidade da RMS, como o do celular. Só informa: não abre nada. */
fun criarLetreiro(context: Context): View = LinearLayout(context).apply {
  gravity = Gravity.CENTER_VERTICAL
  setBackgroundColor(AMARELO)
  setPadding(dp(context, 12), 0, dp(context, 12), 0)
  addView(
    ImageView(context).apply {
      setImageResource(
        context.resources.getIdentifier("car_rms_logo_escuro", "drawable", context.packageName),
      )
      background = arredondado(context, Color.WHITE, 10)
      setPadding(dp(context, 8), dp(context, 4), dp(context, 8), dp(context, 4))
    },
    LinearLayout.LayoutParams(dp(context, 92), dp(context, 36)),
  )
  addView(
    rotulo(context, "PUBLICIDADE", 13f, AMARELO).apply {
      background = arredondado(context, TINTA, 40)
      setPadding(dp(context, 10), dp(context, 4), dp(context, 10), dp(context, 4))
    },
    LinearLayout.LayoutParams(-2, -2).apply {
      marginStart = dp(context, 10)
      marginEnd = dp(context, 10)
    },
  )
  addView(
    rotulo(
      context,
      "Planos de saúde e seguros auto, residencial e empresarial em Cariacica/ES    •    " +
        "WhatsApp (27) 99809-8339    •    rmscorretora.com.br    •    " +
        "Ter seguro é estar seguro. A gente faz o seu. 💜",
      23f,
      TINTA,
    ).apply {
      isSingleLine = true
      ellipsize = TextUtils.TruncateAt.MARQUEE
      marqueeRepeatLimit = -1
      isSelected = true
    },
    LinearLayout.LayoutParams(0, -2, 1f),
  )
}
