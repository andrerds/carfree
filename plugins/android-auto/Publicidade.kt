package br.com.rmscorretora.carfree.car

import android.content.Context
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.ScreenManager
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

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

fun publicarNoRetorno(carContext: CarContext) {
  val telas = carContext.getCarService(ScreenManager::class.java)
  val topo = telas.top
  when {
    // No navegador vai por cima da página: trocar de tela recarregaria o vídeo.
    topo is NavegadorScreen -> topo.mostrarPublicidade()
    // Já é o banner; e o host derruba o app se a pilha passar de 5 telas.
    topo !is PublicidadeScreen && telas.stackSize < 5 -> telas.push(PublicidadeScreen(carContext))
  }
}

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

/** Banner para as telas de lista, que não aceitam desenho próprio. */
class PublicidadeScreen(carContext: CarContext) : Screen(carContext) {
  private val main = Handler(Looper.getMainLooper())
  private val fechar = Runnable { if (screenManager.top === this) screenManager.pop() }

  init {
    lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onStart(owner: LifecycleOwner) {
        main.postDelayed(fechar, PUBLICIDADE_MS)
      }

      override fun onStop(owner: LifecycleOwner) = main.removeCallbacks(fechar)
    })
  }

  override fun onGetTemplate(): Template =
    // O host mostra só duas linhas: o contato não pode ser cortado.
    MessageTemplate.Builder("Planos de saúde e seguros.\nWhatsApp (27) 99809-8339")
      .setTitle("Publicidade")
      .setHeaderAction(Action.BACK)
      .setIcon(CarIcon.Builder(IconCompat.createWithResource(carContext, logo(carContext))).build())
      .addAction(Action.Builder().setTitle("Fechar").setOnClickListener { screenManager.pop() }.build())
      .build()
}
