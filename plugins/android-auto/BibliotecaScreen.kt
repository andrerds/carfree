package br.com.rmscorretora.carfree.car

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.constraints.ConstraintManager
import androidx.car.app.model.Action
import androidx.car.app.model.CarIcon
import androidx.car.app.model.GridItem
import androidx.car.app.model.GridTemplate
import androidx.car.app.model.ItemList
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
 * Ao tocar num atalho, o site abre na própria tela do carro (NavegadorScreen).
 *
 * O host impõe um limite de itens por lista (em geral 6 dirigindo).
 * Mandar 40 linhas de uma vez faz o host truncar/rejeitar a tela, então
 * paginamos respeitando ConstraintManager.getContentLimit e oferecemos
 * "Mais atalhos" como última linha quando há próxima página.
 */
class BibliotecaScreen(
  carContext: CarContext,
  private val inicio: Int = 0,
) : Screen(carContext) {

  private val icones = mutableMapOf<String, CarIcon>()
  private val buscando = mutableSetOf<String>()
  private val executor = Executors.newFixedThreadPool(4)

  // Um GridItem não pode ter onClickListener enquanto está "carregando" (sem
  // imagem), então usamos o ícone do próprio app como estado inicial e
  // trocamos pelo favicon assim que ele chega.
  private val iconePadrao: CarIcon by lazy {
    val resId = carContext.resources.getIdentifier("ic_launcher", "mipmap", carContext.packageName)
    CarIcon.Builder(IconCompat.createWithResource(carContext, resId)).build()
  }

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
        // Sem ícone: o card continua com nome e favicon ausente (ícone do app).
      } finally {
        synchronized(buscando) { buscando.remove(host) }
      }
    }
  }

  private fun limiteDoHost(): Int {
    val limite = try {
      if (carContext.carAppApiLevel >= 2) {
        carContext.getCarService(ConstraintManager::class.java)
          .getContentLimit(ConstraintManager.CONTENT_LIMIT_TYPE_GRID)
      } else 6
    } catch (e: Exception) { 6 }
    return limite.coerceIn(2, 40)
  }

  /** Ícone branco gerado pelo plugin (res/drawable). */
  private fun icone(nome: String): CarIcon? {
    val id = carContext.resources.getIdentifier(nome, "drawable", carContext.packageName)
    return if (id == 0) null else CarIcon.Builder(IconCompat.createWithResource(carContext, id)).build()
  }

  /** Última página vista no carro, para o cartão "Continuar assistindo". */
  private fun lerUltimo(): Pair<String, String>? {
    val json = carContext.getSharedPreferences("carfree", Context.MODE_PRIVATE)
      .getString(CHAVE_ULTIMO, null) ?: return null
    return try {
      val item = org.json.JSONObject(json)
      val url = item.optString("url")
      if (!url.startsWith("http")) null
      else url to item.optString("titulo").ifBlank { url }
    } catch (e: Exception) {
      null
    }
  }

  override fun onGetTemplate(): Template {
    val atalhos = lerAtalhos().take(40)
    val limite = limiteDoHost()
    val inicioSeguro = inicio.coerceAtMost(atalhos.size)
    val restantes = atalhos.drop(inicioSeguro)

    val lista = ItemList.Builder()
    // Primeira página: atalho para a barra "Site ou busca" e, se houver, o
    // cartão "Continuar assistindo" (mesma página e mesmo ponto de antes).
    var fixos = 0
    if (inicioSeguro == 0) {
      lerUltimo()?.let { (url, titulo) ->
        val curto = if (titulo.length > 34) titulo.take(33).trimEnd() + "…" else titulo
        val item = GridItem.Builder()
          .setTitle("Continuar: $curto")
          .setOnClickListener { screenManager.push(NavegadorScreen(carContext, url)) }
        icone("car_ic_continuar")?.let { item.setImage(it, GridItem.IMAGE_TYPE_LARGE) }
        lista.addItem(item.build())
        fixos++
      }
      val busca = GridItem.Builder()
        .setTitle("Site ou busca")
        .setOnClickListener { screenManager.push(NavegadorScreen(carContext, URL_INICIO)) }
      icone("car_ic_busca")?.let { busca.setImage(it, GridItem.IMAGE_TYPE_LARGE) }
      lista.addItem(busca.build())
      fixos++
    }

    val espaco = (limite - fixos).coerceAtLeast(1)
    val temProxima = restantes.size > espaco
    val visiveis = if (temProxima) restantes.take(espaco - 1) else restantes

    visiveis.forEach { atalho ->
      garantirIcone(atalho)
      val item = GridItem.Builder().setTitle(atalho.nome).setOnClickListener { abrir(atalho) }
      val host = try { Uri.parse(atalho.url).host } catch (e: Exception) { null }
      val icone = synchronized(buscando) { if (host != null) icones[host] else null } ?: iconePadrao
      item.setImage(icone, GridItem.IMAGE_TYPE_LARGE)
      lista.addItem(item.build())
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

    return GridTemplate.Builder()
      .setTitle(if (inicio == 0) "CarFree — grátis, sem mensalidade" else "CarFree — mais atalhos")
      .setHeaderAction(if (inicio == 0) Action.APP_ICON else Action.BACK)
      .setSingleList(lista.build())
      .build()
  }

  private fun abrir(atalho: Atalho) {
    screenManager.push(NavegadorScreen(carContext, atalho.url))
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
