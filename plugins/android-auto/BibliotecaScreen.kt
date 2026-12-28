package br.com.rmscorretora.carfree.car

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import android.graphics.BitmapFactory
import androidx.car.app.model.CarIcon
import androidx.core.graphics.drawable.IconCompat
import org.json.JSONArray
import java.net.URL
import java.util.concurrent.Executors

private data class Atalho(val nome: String, val url: String)

/**
 * Biblioteca de atalhos na tela do carro.
 *
 * A lista vem do SharedPreferences "carfree" (chave "atalhos_json"),
 * gravado pelo app no celular sempre que a biblioteca muda. Sem dados
 * gravados (primeiro uso), usa a mesma lista padrão do app.
 *
 * Limitação honesta da Car App Library oficial: não existe template de
 * WebView/vídeo para Android Auto projetado. Ao tocar num atalho, abrimos
 * o site no app do celular (deep link carfree://abrir) e avisamos na
 * tela do carro. Use com o carro parado ou com o passageiro operando.
 */
class BibliotecaScreen(carContext: CarContext) : Screen(carContext) {

  // Ícones originais dos serviços, buscados em tempo de execução pelo
  // favicon do domínio (como um navegador) — nenhum logo embutido no app.
  private val icones = mutableMapOf<String, CarIcon>()
  private val buscando = mutableSetOf<String>()
  private val executor = Executors.newFixedThreadPool(4)

  private fun garantirIcone(atalho: Atalho) {
    val host = try { Uri.parse(atalho.url).host ?: return } catch (e: Exception) { return }
    synchronized(buscando) {
      if (icones.containsKey(host) || buscando.contains(host)) return
      buscando.add(host)
    }
    executor.execute {
      try {
        val bytes = URL("https://www.google.com/s2/favicons?domain=$host&sz=128")
          .openConnection().apply { connectTimeout = 5000; readTimeout = 5000 }
          .getInputStream().use { it.readBytes() }
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        if (bitmap != null) {
          synchronized(buscando) {
            icones[host] = CarIcon.Builder(IconCompat.createWithBitmap(bitmap)).build()
          }
          invalidate()
        }
      } catch (e: Exception) {
        // Sem ícone: a linha continua só com nome e endereço.
      }
    }
  }

  override fun onGetTemplate(): Template {
    val lista = ItemList.Builder()
    lerAtalhos().take(40).forEach { atalho ->
      garantirIcone(atalho)
      val linha = Row.Builder()
        .setTitle(atalho.nome)
        .addText(atalho.url.removePrefix("https://").removePrefix("http://"))
        .setOnClickListener { abrir(atalho) }
      val host = try { Uri.parse(atalho.url).host } catch (e: Exception) { null }
      val icone = synchronized(buscando) { if (host != null) icones[host] else null }
      if (icone != null) linha.setImage(icone)
      lista.addItem(linha.build())
    }

    return ListTemplate.Builder()
      .setTitle("CarFree — grátis, sem mensalidade")
      .setHeaderAction(Action.APP_ICON)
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
        if (nome.isNotBlank() && url.startsWith("http")) resultado.add(Atalho(nome, url))
      }
      if (resultado.isEmpty()) PADRAO else resultado
    } catch (e: Exception) {
      PADRAO
    }
  }

  companion object {
    // Mesma lista padrão do app (src/data/shortcuts.ts). Só serviços oficiais.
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
