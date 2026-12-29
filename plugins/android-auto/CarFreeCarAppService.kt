package br.com.rmscorretora.carfree.car

import android.content.pm.ApplicationInfo
import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

/**
 * Entrada do CarFree no Android Auto.
 * Código original do projeto (licença MIT).
 */
class CarFreeCarAppService : CarAppService() {

  override fun createHostValidator(): HostValidator {
    // APK de teste (debug): aceita qualquer host, inclusive o Desktop Head Unit.
    // APK de release: só os hosts conhecidos da biblioteca (Android Auto e
    // multimídias Google). Outro app não consegue abrir o CarFree.
    val debugavel = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    return if (debugavel) {
      HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
    } else {
      // Lista de hosts conhecidos que vem na própria biblioteca (Android Auto e
      // multimídias Google), conferida pela assinatura do app do host.
      HostValidator.Builder(applicationContext)
        .addAllowedHosts(androidx.car.app.R.array.hosts_allowlist_sample)
        .build()
    }
  }

  override fun onCreateSession(): Session = CarFreeSession()

}
