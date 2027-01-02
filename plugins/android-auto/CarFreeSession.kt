package br.com.rmscorretora.carfree.car

import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner

class CarFreeSession : Session() {
  /** Só desta conexão: religar o carro é abertura, não troca de app. */
  private var saiu = false

  init {
    NavegadorScreen.jaAbriuAtalho = false
    lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onStart(owner: LifecycleOwner) {
        // Depois que as telas terminam de voltar.
        Handler(Looper.getMainLooper()).post {
          if (saiu && lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            publicarNoRetorno(carContext)
          }
        }
      }

      override fun onStop(owner: LifecycleOwner) {
        saiu = true
      }
    })
  }

  override fun onCreateScreen(intent: Intent): Screen = BibliotecaScreen(carContext)
}
