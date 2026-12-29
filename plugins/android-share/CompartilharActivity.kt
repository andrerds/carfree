package br.com.rmscorretora.carfree.car

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast

/** "Compartilhar > CarFree": repassa o link ao app, que pergunta antes de adicionar. */
class CompartilharActivity : Activity() {
  override fun onCreate(estado: Bundle?) {
    super.onCreate(estado)
    val texto = intent?.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
    val link = Regex("https?://\\S+").find(texto)?.value
    if (link == null) {
      Toast.makeText(this, "Não achei um link para adicionar.", Toast.LENGTH_LONG).show()
    } else {
      val destino = Uri.Builder().scheme("carfree").authority("adicionar")
        .appendQueryParameter("url", link)
        .appendQueryParameter("nome", intent.getStringExtra(Intent.EXTRA_SUBJECT).orEmpty())
        .build()
      startActivity(
        Intent(Intent.ACTION_VIEW, destino).setPackage(packageName)
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
      )
    }
    finish()
  }
}
