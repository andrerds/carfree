package br.com.rmscorretora.carfree.sync

import android.content.Context
import expo.modules.kotlin.modules.Module
import expo.modules.kotlin.modules.ModuleDefinition

/**
 * Ponte React Native -> SharedPreferences.
 * O módulo Android Auto (Kotlin, no app) lê a mesma chave "atalhos_json",
 * então a biblioteca da tela do carro é sempre a mesma do celular.
 */
class CarFreeSyncModule : Module() {
  override fun definition() = ModuleDefinition {
    Name("CarFreeSync")

    Function("setShortcutsJson") { json: String ->
      val context = appContext.reactContext ?: return@Function
      context
        .getSharedPreferences("carfree", Context.MODE_PRIVATE)
        .edit()
        .putString("atalhos_json", json)
        .apply()
    }
  }
}
