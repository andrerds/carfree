package br.com.rmscorretora.carfree.car

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Banner da RMS Corretora na tela do carro, por 3 segundos: a cada troca de
 * atalho e a cada volta ao CarFree, nunca na primeira abertura. No carro não
 * há intervalo mínimo (no celular há, em src/components/RmsSplash.tsx).
 */
const val PUBLICIDADE_MS = 3000L
private const val TEXTO =
  "Ter seguro é estar seguro.\nPlanos de saúde e seguros.\nWhatsApp (27) 99809-8339 • rmscorretora.com.br"

private fun logo(context: Context) =
  context.resources.getIdentifier("car_rms_logo", "drawable", context.packageName)

/** Banner desenhado sobre o navegador; o toque fecha. */
fun criarBanner(context: Context, fechar: () -> Unit): View {
  fun texto(conteudo: String, tamanho: Float) = TextView(context).apply {
    text = conteudo
    textSize = tamanho
    gravity = Gravity.CENTER
    setTextColor(Color.WHITE)
    setPadding(0, 12, 0, 12)
  }
  return LinearLayout(context).apply {
    orientation = LinearLayout.VERTICAL
    gravity = Gravity.CENTER
    setBackgroundColor(Color.parseColor("#0D0821"))
    setPadding(32, 24, 32, 24)
    setOnClickListener { fechar() }
    // Acima dos botões da tela (o Android eleva Button por padrão).
    elevation = 32f
    addView(texto("PUBLICIDADE", 18f))
    addView(
      ImageView(context).apply {
        setImageResource(logo(context))
        adjustViewBounds = true
      },
      LinearLayout.LayoutParams(-1, 0, 1f),
    )
    addView(texto(TEXTO, 26f))
    addView(texto("Fechar ✕", 22f))
  }
}
