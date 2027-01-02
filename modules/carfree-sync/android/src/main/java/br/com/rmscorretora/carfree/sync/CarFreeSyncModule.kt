package br.com.rmscorretora.carfree.sync

import android.content.Context
import android.os.Build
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

    // "Permitir desta fonte" ligado? Sem isso o instalador perde a atualização.
    Function("canInstall") {
      val context = appContext.reactContext ?: return@Function true
      Build.VERSION.SDK_INT < 26 || context.packageManager.canRequestPackageInstalls()
    }

    // Diagnóstico para o teste no carro: quem o Android registrou como
    // instalador. O Android Auto só lista app templated cuja origem é
    // confiável; mostrar isso na tela evita chute quando não aparece.
    Function("installSource") {
      val context = appContext.reactContext ?: return@Function "desconhecida"
      try {
        if (Build.VERSION.SDK_INT >= 30) {
          val info = context.packageManager.getInstallSourceInfo(context.packageName)
          "instalador=${info.installingPackageName ?: "-"}; origem=${info.initiatingPackageName ?: "-"}"
        } else {
          @Suppress("DEPRECATION")
          "instalador=${context.packageManager.getInstallerPackageName(context.packageName) ?: "-"}"
        }
      } catch (e: Exception) {
        "desconhecida"
      }
    }
  }
}
