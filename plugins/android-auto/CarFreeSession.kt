package br.com.rmscorretora.carfree.car

import android.content.Intent
import androidx.car.app.Screen
import androidx.car.app.Session

class CarFreeSession : Session() {
  override fun onCreateScreen(intent: Intent): Screen = BibliotecaScreen(carContext)
}
