package br.com.rmscorretora.carfree.car

import androidx.car.app.CarAppService
import androidx.car.app.Session
import androidx.car.app.validation.HostValidator

/**
 * Entrada do CarFree no Android Auto.
 * Código original do projeto (licença MIT).
 */
class CarFreeCarAppService : CarAppService() {

  override fun createHostValidator(): HostValidator {
    // App distribuído fora da Play Store (APK direto): aceita qualquer host,
    // inclusive o Desktop Head Unit usado em desenvolvimento.
    return HostValidator.ALLOW_ALL_HOSTS_VALIDATOR
  }

  override fun onCreateSession(): Session = CarFreeSession()

}
