package br.com.rmscorretora.carfree.car

import java.net.URLEncoder

/**
 * Barra "Site ou busca" da tela do carro.
 *
 * Texto sem espaço e com ponto vira endereço (`https://<texto>`); o resto vira
 * busca do Google. Só `http` e `https` passam.
 *
 * Mesma regra do teste em `src/data/busca.ts` (node --test).
 */
fun urlOuBusca(texto: String): String {
  val t = texto.trim()
  if (t.isEmpty()) return ""
  if (t.startsWith("http://", true) || t.startsWith("https://", true)) return t
  // Outro esquema (ftp:, javascript:) não é site nem busca: fica de fora.
  if (Regex("^[a-z][a-z0-9+.-]*:", RegexOption.IGNORE_CASE).containsMatchIn(t)) return ""
  val pareceSite = t.none { it.isWhitespace() } &&
    Regex("\\.[a-z]{2,}([/:?#]|$)", RegexOption.IGNORE_CASE).containsMatchIn(t)
  return if (pareceSite) {
    "https://$t"
  } else {
    "https://www.google.com/search?q=${URLEncoder.encode(t, "UTF-8")}"
  }
}
