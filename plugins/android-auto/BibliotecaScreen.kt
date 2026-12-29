package br.com.rmscorretora.carfree.car

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import org.json.JSONArray
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.Executors

private data class Atalho(val nome: String, val url: String)

/**
 * Biblioteca de atalhos na tela do carro (Car App Library oficial).
 *
 * A lista vem do SharedPreferences "carfree" (chave "atalhos_json"),
 * gravado pelo app no celular sempre que a biblioteca muda.
 *
 * O host impõe um limite de itens por lista (em geral 6 dirigindo).
 * Mandar 40 linhas de uma vez faz o host truncar/rejeitar a tela, então
 * paginamos respeitando ConstraintManager.getContentLimit e oferecemos
 * "Mais atalhos" como última linha quando há próxima página.
 *
 * Limitação honesta: template oficial não tem WebView/vídeo. Ao tocar,
 * abrimos o site no celular (deep link carfree://abrir) e avisamos aqui.
 */
class BibliotecaScreen(
  carContext: CarContext,
  private val inicio: Int = 0,
) : Screen(carContext) {

  private val icones = mutableMapOf<String, CarIcon>()
  private val buscando = mutableSetOf<String>()
  private val executor = Executors.newFixedThreadPool(4)

  init {
    // Ao voltar para esta tela (ex.: depois do aviso), relê os atalhos
    // sincronizados pelo celular e libera o executor ao destruir.
    lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onResume(owner: LifecycleOwner) = invalidate()
      override fun onDestroy(owner: LifecycleOwner) {
        executor.shutdownNow()
      }
    })
  }

  private fun garantirIcone(atalho: Atalho) {
    val host = try { Uri.parse(atalho.url).host ?: return } catch (e: Exception) { return }
    synchronized(buscando) {
      if (icones.containsKey(host) || buscando.contains(host)) return
      buscando.add(host)
    }
    executor.execute {
      try {
        val dominio = URLEncoder.encode(host, "UTF-8")
        val bytes = URL("https://www.google.com/s2/favicons?domain=$dominio&sz=128")
          .openConnection().apply { connectTimeout = 5000; readTimeout = 5000 }
          .getInputStream().use { it.readBytes() }
        val original = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (original != null) {
          // Host espera ícone pequeno; normaliza para no máx. 96px.
          val bitmap = if (original.width > 96 || original.height > 96) {
            Bitmap.createScaledBitmap(original, 96, 96, true)
          } else original
          synchronized(buscando) {
            icones[host] = CarIcon.Builder(IconCompat.createWithBitmap(bitmap)).build()
          }
          invalidate()
        }
      } catch (e: Exception) {
        // Sem ícone: a linha continua só com nome e endereço.
      } finally {
        synchronized(buscando) { buscando.remove(host) }
      }
    }
  }

  private fun limiteDoHost(): Int {
    val limite = try {
      if (carContext.carAppApiLevel >= 2) {
        carContext.getCarService(ConstraintManager::class.java)
          .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_LIST)
      } else 6
    } catch (e: Exception) { 6 }
    return limite.coerceIn(2, 40)
  }

  override fun onGetTemplate(): Template {
    val atalhos = lerAtalhos().take(40)
    val limite = limiteDoHost()
    val inicioSeguro = inicio.coerceAtMost(atalhos.size)
    val restantes = atalhos.drop(inicioSeguro)
    val temProxima = restantes.size > limite
    val visiveis = if (temProxima) restantes.take(limite - 1) else restantes

    val lista = ItemList.Builder()
    visiveis.forEach { atalho ->
      garantirIcone(atalho)
      val linha = Row.Builder()
        .setTitle(atalho.nome.take(60))
        .addText(atalho.url.removePrefix("https://").removePrefix("http://").take(60))
        .setOnClickListener { abrir(atalho) }
      val host = try { Uri.parse(atalho.url).host } catch (e: Exception) { null }
      val icone = synchronized(buscando) { if (host != null) icones[host] else null }
      if (icone != null) linha.setImage(icone, Row.IMAGE_TYPE_LARGE)
      lista.addItem(linha.build())
    }
    if (temProxima) {
      lista.addItem(
        Row.Builder()
          .setTitle("Mais atalhos ›")
          .addText("${restantes.size - visiveis.size} restantes")
          .setOnClickListener {
            screenManager.push(BibliotecaScreen(carContext, inicioSeguro + visiveis.size))
          }
          .build()
      )
    }

    return ListTemplate.Builder()
      .setTitle(if (inicio == 0) "CarFree — grátis, sem mensalidade" else "CarFree — mais atalhos")
      .setHeaderAction(if (inicio == 0) Action.APP_ICON else Action.BACK)
      .setSingleList(lista.build())
      .build()
  }

  private fun abrir(atalho: Atalho) {
    val destino = Uri.Builder()
      .scheme("carfree")
      .authority("abrir")
      .appendQueryParameter("url", atalho.url)
      .appendQueryParameter("nome", atalho.nome)
      .build()
    val intent = Intent(Intent.ACTION_VIEW, destino).apply {
      setPackage(carContext.packageName)
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
      carContext.startActivity(intent)
    } catch (e: Exception) {
      // Alguns hosts bloqueiam abrir activity a partir do carro: só avisamos.
    }
    screenManager.push(AvisoScreen(carContext, atalho.nome))
  }

  private fun lerAtalhos(): List<Atalho> {
    val prefs = carContext.getSharedPreferences("carfree", Context.MODE_PRIVATE)
    val json = prefs.getString("atalhos_json", null) ?: return PADRAO
    return try {
      val array = JSONArray(json)
      val resultado = mutableListOf<Atalho>()
      for (i in 0 until array.length()) {
        val item = array.getJSONObject(i)
        val nome = item.optString("name")
        val url = item.optString("url")
        if (nome.isNotBlank() && (url.startsWith("https://") || url.startsWith("http://"))) {
          resultado.add(Atalho(nome, url))
        }
      }
      if (resultado.isEmpty()) PADRAO else resultado
    } catch (e: Exception) {
      PADRAO
    }
  }

  companion object {
    private val PADRAO = listOf(
      Atalho("YouTube", "https://www.youtube.com"),
      Atalho("Pluto TV (grátis)", "https://pluto.tv"),
      Atalho("CazéTV ao vivo", "https://www.youtube.com/@CazeTV/streams"),
      Atalho("SBT ao vivo", "https://www.youtube.com/@sbt/streams"),
      Atalho("Record ao vivo", "https://www.youtube.com/@record/streams"),
      Atalho("Twitch", "https://www.twitch.tv"),
      Atalho("Netflix", "https://www.netflix.com"),
      Atalho("Prime Video", "https://www.primevideo.com"),
      Atalho("Vimeo", "https://vimeo.com"),
      Atalho("Dailymotion", "https://www.dailymotion.com"),
      Atalho("Spotify", "https://open.spotify.com"),
    )
  }
}

class AvisoScreen(carContext: CarContext, private val nome: String) : Screen(carContext) {
  override fun onGetTemplate(): Template {
    return MessageTemplate.Builder(
      "Abrindo “$nome” no celular.\n\n" +
        "Use com o carro parado ou deixe o passageiro operar. " +
        "Dirigir exige atenção total.\n\n" +
        "💜 RMS Corretora — rmscorretora.com.br • WhatsApp (27) 99809-8339"
    )
      .setTitle("CarFree")
      .setHeaderAction(Action.BACK)
      .build()
  }
}
