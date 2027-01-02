package br.com.rmscorretora.carfree.car

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

/** Tela inicial do carro: os atalhos, desenhados como página dentro do cockpit. */
const val URL_CASA = "https://casa.carfree/"

private data class Atalho(val nome: String, val url: String)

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

/** A lista que o celular gravou em "atalhos_json"; sem ela, os de fábrica. */
private fun lerAtalhos(context: Context): List<Atalho> {
  val json = context.getSharedPreferences("carfree", Context.MODE_PRIVATE)
    .getString("atalhos_json", null) ?: return PADRAO
  return try {
    val array = JSONArray(json)
    (0 until array.length()).map { array.getJSONObject(it) }
      .map { Atalho(it.optString("name"), it.optString("url")) }
      .filter { it.nome.isNotBlank() && (it.url.startsWith("https://") || it.url.startsWith("http://")) }
      .ifEmpty { PADRAO }
  } catch (e: Exception) {
    PADRAO
  }
}

/** Última página vista, para o cartão "Continuar". */
private fun lerUltimo(context: Context): Atalho? = try {
  val item = JSONObject(
    context.getSharedPreferences("carfree", Context.MODE_PRIVATE).getString(CHAVE_ULTIMO, null) ?: "{}",
  )
  val url = item.optString("url")
  if (url.startsWith("http")) Atalho(item.optString("titulo").ifBlank { url }, url) else null
} catch (e: Exception) {
  null
}

private fun esc(texto: String) = texto.replace("&", "&amp;").replace("<", "&lt;")
  .replace(">", "&gt;").replace("\"", "&quot;")

private fun cartao(url: String, nome: String, icone: String, rotulo: String = "") =
  "<button data-url=\"${esc(url)}\">$icone<span>${rotulo}${esc(nome)}</span></button>"

private fun favicon(url: String): String {
  val dominio = Uri.encode(Uri.parse(url).host ?: "")
  return "<img src=\"https://www.google.com/s2/favicons?domain=$dominio&sz=128\" alt=\"\">"
}

fun htmlCasa(context: Context): String {
  val itens = StringBuilder()
  lerUltimo(context)?.let {
    itens.append(cartao(it.url, it.nome, "<i>▶</i>", "<b>CONTINUAR</b>"))
  }
  itens.append(cartao(URL_INICIO, "Site ou busca", "<i>⌕</i>"))
  lerAtalhos(context).forEach { itens.append(cartao(it.url, it.nome, favicon(it.url))) }
  return """
<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  *{box-sizing:border-box;margin:0;padding:0}
  body{background:#05060B radial-gradient(60% 70% at 90% 0,rgba(91,60,196,.30),transparent) fixed;
       color:#F5F6FA;font-family:sans-serif;padding:16px 84px 12px 12px}
  main{display:grid;grid-template-columns:repeat(auto-fill,minmax(132px,1fr));gap:18px 8px}
  button{display:flex;flex-direction:column;align-items:center;gap:8px;border:0;background:none;
         color:inherit;font:inherit;font-size:20px;padding:8px 4px;border-radius:18px}
  button:active{background:rgba(255,255,255,.09)}
  img,i{width:68px;height:68px;border-radius:18px;background:#fff;padding:8px}
  i{display:grid;place-items:center;font-style:normal;font-size:30px;background:#FFB801;color:#17102E}
  span{max-width:100%;overflow:hidden;text-align:center;
       display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical}
  b{display:block;font-size:13px;letter-spacing:1px;color:#FFB801}
</style></head><body><main>$itens</main>
<script>
  document.addEventListener('click', function (e) {
    var b = e.target.closest('button');
    if (b) CarFreeCasa.abrir(b.dataset.url);
  });
</script></body></html>
"""
}
