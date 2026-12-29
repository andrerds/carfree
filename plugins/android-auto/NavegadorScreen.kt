package br.com.rmscorretora.carfree.car

import android.annotation.SuppressLint
import android.app.Presentation
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.car.app.AppManager
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.SurfaceCallback
import androidx.car.app.SurfaceContainer
import androidx.car.app.hardware.CarHardwareManager
import androidx.car.app.hardware.common.CarValue
import androidx.car.app.hardware.common.OnCarDataAvailableListener
import androidx.car.app.hardware.info.Speed
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.CarIcon
import androidx.car.app.model.Template
import androidx.car.app.navigation.model.NavigationTemplate
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.IconCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import org.json.JSONObject

private const val PERMISSAO_VELOCIDADE = "com.google.android.gms.permission.CAR_SPEED"

/** Texto do aviso e do botão que libera o vídeo. */
private const val AVISO_MOVIMENTO =
  "Carro em movimento.\n\nO vídeo é para os passageiros. Dirigir exige atenção total."
private const val LIBERAR = "Liberar vídeo"

/** Pausa o que está tocando e marca para retomar quando a pessoa liberar. */
private const val PAUSAR_VIDEO = """
(function () {
  document.querySelectorAll('video,audio').forEach(function (m) {
    if (!m.paused) { m.__carfreeRetomar = true; m.pause(); }
  });
})();
"""

private const val RETOMAR_VIDEO = """
(function () {
  document.querySelectorAll('video,audio').forEach(function (m) {
    if (m.__carfreeRetomar) { m.__carfreeRetomar = false; m.play().catch(function () {}); }
  });
})();
"""

/** Avisa o app quando a pessoa toca num campo de texto da página. */
private const val OUVIR_CAMPOS = """
(function () {
  if (window.__carfreeCampos) return;
  window.__carfreeCampos = true;
  function ver(e) {
    var el = e.target;
    var tipo = (el.type || 'text').toLowerCase();
    if (el.isContentEditable || el.tagName === 'TEXTAREA' || (el.tagName === 'INPUT' &&
        /^(text|search|email|password|url|tel|number)$/.test(tipo))) CarFreeTeclado.abrir();
  }
  document.addEventListener('focusin', ver, true);
  document.addEventListener('click', ver, true);
})();
"""

/**
 * Navegador na tela do carro: o host entrega uma Surface (template de
 * navegação), criamos um display virtual sobre ela e desenhamos um WebView
 * comum dentro de uma Presentation. Toques do carro viram MotionEvents.
 *
 * Com o carro em movimento (quando o veículo informa a velocidade) o app só
 * avisa e pede a liberação. Quem libera é o passageiro, no botão da tela;
 * depois disso o vídeo toca normalmente. O app nunca bloqueia o vídeo.
 */
class NavegadorScreen(carContext: CarContext, private val url: String) :
  Screen(carContext), SurfaceCallback {

  private val main = Handler(Looper.getMainLooper())
  private var tela: VirtualDisplay? = null
  private var apresentacao: Presentation? = null
  private var raiz: FrameLayout? = null
  private var web: WebView? = null
  private var aviso: View? = null
  /** Passageiro já liberou o vídeo nesta tela: o aviso não volta. */
  private var liberado = false
  private var teclado: View? = null
  private var areaVisivel: Rect? = null
  private var largura = 0
  private var altura = 0
  private var telaCheia: View? = null
  private var movendo = false
  private var semPermissao =
    carContext.checkSelfPermission(PERMISSAO_VELOCIDADE) != PackageManager.PERMISSION_GRANTED

  private var arrastoInicio = 0L
  private var arrastoX = 0f
  private var arrastoY = 0f
  private val soltar = Runnable { finalizarArrasto() }

  private val velocidade = OnCarDataAvailableListener<Speed> { dado ->
    val valor = dado.displaySpeedMetersPerSecond
    val ms = if (valor.status == CarValue.STATUS_SUCCESS) valor.value else null
    // Carro que não informa velocidade não gera aviso; limiar de 1 m/s ignora ruído.
    movendo = ms != null && Math.abs(ms) > 1f
    atualizarAviso()
  }

  init {
    carContext.getCarService(AppManager::class.java).setSurfaceCallback(this)
    lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onDestroy(owner: LifecycleOwner) {
        carContext.getCarService(AppManager::class.java).setSurfaceCallback(null)
        if (!semPermissao) {
          try {
            carContext.getCarService(CarHardwareManager::class.java).carInfo
              .removeSpeedListener(velocidade)
          } catch (e: Exception) {}
        }
        desmontar()
      }
    })
    if (semPermissao) {
      // O pedido aparece no celular.
      carContext.requestPermissions(listOf(PERMISSAO_VELOCIDADE)) { concedidas, _ ->
        if (concedidas.contains(PERMISSAO_VELOCIDADE)) {
          semPermissao = false
          ouvirVelocidade()
          atualizarAviso()
        }
      }
    } else {
      ouvirVelocidade()
    }
  }

  private fun ouvirVelocidade() {
    try {
      carContext.getCarService(CarHardwareManager::class.java).carInfo
        .addSpeedListener(ContextCompat.getMainExecutor(carContext), velocidade)
    } catch (e: Exception) {
      // Host antigo sem CarHardwareManager: mesmo caso de carro sem sensor.
    }
  }

  override fun onGetTemplate(): Template {
    val voltar = Action.Builder().setTitle("Voltar").setOnClickListener {
      val w = web
      when {
        telaCheia != null -> w?.webChromeClient?.onHideCustomView()
        w != null && w.canGoBack() -> w.goBack()
        else -> screenManager.pop()
      }
    }.build()
    // "Voltar" anda no histórico do site; este vai direto para a biblioteca.
    val atalhos = Action.Builder()
      .setIcon(
        CarIcon.Builder(
          IconCompat.createWithResource(
            carContext,
            carContext.resources.getIdentifier("car_ic_atalhos", "drawable", carContext.packageName),
          ),
        ).build(),
      )
      .setOnClickListener { screenManager.pop() }
      .build()
    return NavigationTemplate.Builder()
      .setActionStrip(ActionStrip.Builder().addAction(voltar).addAction(atalhos).build())
      // PAN é o que faz o host entregar os gestos de rolagem.
      .setMapActionStrip(ActionStrip.Builder().addAction(Action.PAN).build())
      .build()
  }

  @SuppressLint("SetJavaScriptEnabled")
  override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
    val surface = surfaceContainer.surface ?: return
    desmontar()
    val virtual = carContext.getSystemService(DisplayManager::class.java).createVirtualDisplay(
      "carfree-carro",
      surfaceContainer.width,
      surfaceContainer.height,
      surfaceContainer.dpi,
      surface,
      0,
    )
    tela = virtual
    largura = surfaceContainer.width
    altura = surfaceContainer.height
    val p = Presentation(carContext, virtual.display)
    val frame = FrameLayout(p.context).apply { setBackgroundColor(Color.BLACK) }
    val w = WebView(p.context)
    w.settings.javaScriptEnabled = true
    w.settings.domStorageEnabled = true
    w.settings.mediaPlaybackRequiresUserGesture = false
    w.settings.useWideViewPort = true
    w.settings.loadWithOverviewMode = true
    // Sem o "; wv" os sites tratam como Chrome do celular.
    w.settings.userAgentString = w.settings.userAgentString.replace("; wv", "")
    CookieManager.getInstance().setAcceptThirdPartyCookies(w, true)
    w.webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
        request.url.scheme != "http" && request.url.scheme != "https"

      override fun onPageFinished(view: WebView, endereco: String) {
        view.evaluateJavascript(OUVIR_CAMPOS, null)
        atualizarAviso()
      }
    }
    // Expõe às páginas só "abrir o teclado", sem argumentos nem retorno.
    w.addJavascriptInterface(object {
      @JavascriptInterface
      fun abrir() {
        main.post { teclado?.visibility = View.VISIBLE }
      }
    }, "CarFreeTeclado")
    w.webChromeClient = object : WebChromeClient() {
      private var fechar: CustomViewCallback? = null

      override fun onShowCustomView(view: View, callback: CustomViewCallback) {
        telaCheia = view
        fechar = callback
        frame.addView(view, 1)
      }

      override fun onHideCustomView() {
        telaCheia?.let { frame.removeView(it) }
        telaCheia = null
        fechar?.onCustomViewHidden()
        fechar = null
      }
    }
    // Aviso de vídeo em movimento: só avisa e pede a liberação. O botão é de
    // quem está na tela (o passageiro). Sem botão tocado, o vídeo fica pausado.
    val texto = TextView(p.context).apply {
      setTextColor(Color.WHITE)
      textSize = 22f
      gravity = Gravity.CENTER
      text = AVISO_MOVIMENTO
    }
    val painel = LinearLayout(p.context).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER
      setBackgroundColor(Color.argb(230, 0, 0, 0))
      setPadding(56, 56, 56, 56)
      isClickable = true
      visibility = View.GONE
      addView(texto, LinearLayout.LayoutParams(-1, -2))
      addView(
        Button(p.context).apply {
          text = LIBERAR
          setOnClickListener { liberarVideo() }
        },
        LinearLayout.LayoutParams(-2, -2).apply {
          topMargin = 32
          gravity = Gravity.CENTER_HORIZONTAL
        },
      )
    }
    val teclas = criarTeclado(p.context, ::digitar).apply { visibility = View.GONE }
    frame.addView(w)
    frame.addView(teclas, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
    frame.addView(painel, FrameLayout.LayoutParams(-1, -1))
    p.setContentView(frame)
    p.show()
    apresentacao = p
    raiz = frame
    web = w
    aviso = painel
    teclado = teclas
    aplicarAreaVisivel()
    w.loadUrl(url)
    atualizarAviso()
  }

  /** A Surface é maior que o que aparece: o host cobre parte dela com a interface dele. */
  override fun onVisibleAreaChanged(visibleArea: Rect) {
    areaVisivel = Rect(visibleArea)
    aplicarAreaVisivel()
  }

  private fun aplicarAreaVisivel() {
    val area = areaVisivel ?: return
    if (area.isEmpty) return
    raiz?.setPadding(area.left, area.top, largura - area.right, altura - area.bottom)
  }

  override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) = desmontar()

  private fun digitar(tecla: String) {
    val w = web ?: return
    when (tecla) {
      FECHAR -> teclado?.visibility = View.GONE
      APAGAR -> apertar(w, KeyEvent.KEYCODE_DEL)
      LIMPAR -> w.evaluateJavascript(
        "document.execCommand('selectAll'); document.execCommand('delete')",
        null,
      )
      ENVIAR -> {
        apertar(w, KeyEvent.KEYCODE_ENTER)
        teclado?.visibility = View.GONE
      }
      // execCommand dispara os eventos "input" que os sites esperam.
      else -> w.evaluateJavascript(
        "document.execCommand('insertText', false, ${JSONObject.quote(tecla)})",
        null,
      )
    }
  }

  private fun apertar(w: WebView, codigo: Int) {
    w.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, codigo))
    w.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, codigo))
  }

  /** Mostra o aviso só enquanto o carro anda e o passageiro não liberou. */
  private fun atualizarAviso() {
    val mostrar = movendo && !liberado
    val painel = aviso ?: return
    painel.visibility = if (mostrar) View.VISIBLE else View.GONE
    if (!mostrar) return
    painel.bringToFront()
    teclado?.visibility = View.GONE
    web?.evaluateJavascript(PAUSAR_VIDEO, null)
  }

  /** Toque do botão: libera o vídeo até sair desta tela. */
  private fun liberarVideo() {
    liberado = true
    aviso?.visibility = View.GONE
    web?.evaluateJavascript(RETOMAR_VIDEO, null)
  }

  private fun desmontar() {
    main.removeCallbacks(soltar)
    arrastoInicio = 0L
    web?.destroy()
    web = null
    aviso = null
    teclado = null
    telaCheia = null
    raiz = null
    apresentacao?.dismiss()
    apresentacao = null
    tela?.release()
    tela = null
  }

  override fun onClick(x: Float, y: Float) {
    val agora = SystemClock.uptimeMillis()
    tocar(agora, agora, MotionEvent.ACTION_DOWN, x, y)
    // No teclado o toque termina na hora: com atraso, digitar rápido embola os toques.
    val t = teclado
    if (t != null && t.visibility == View.VISIBLE && y >= t.top && y < t.bottom) {
      tocar(agora, agora, MotionEvent.ACTION_UP, x, y)
      return
    }
    main.postDelayed(
      { tocar(agora, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, x, y) },
      50,
    )
  }

  /** O carro só informa a distância: simulamos um dedo arrastando a partir do centro. */
  override fun onScroll(distanceX: Float, distanceY: Float) {
    val frame = raiz ?: return
    val agora = SystemClock.uptimeMillis()
    if (arrastoInicio == 0L) {
      arrastoInicio = agora
      arrastoX = frame.width / 2f
      arrastoY = frame.height / 2f
      tocar(agora, agora, MotionEvent.ACTION_DOWN, arrastoX, arrastoY)
    }
    arrastoX -= distanceX
    arrastoY -= distanceY
    tocar(arrastoInicio, agora, MotionEvent.ACTION_MOVE, arrastoX, arrastoY)
    main.removeCallbacks(soltar)
    main.postDelayed(soltar, 120)
  }

  override fun onFling(velocityX: Float, velocityY: Float) {
    finalizarArrasto()
    web?.flingScroll(-velocityX.toInt(), -velocityY.toInt())
  }

  private fun finalizarArrasto() {
    main.removeCallbacks(soltar)
    if (arrastoInicio == 0L) return
    tocar(arrastoInicio, SystemClock.uptimeMillis(), MotionEvent.ACTION_UP, arrastoX, arrastoY)
    arrastoInicio = 0L
  }

  private fun tocar(inicio: Long, agora: Long, acao: Int, x: Float, y: Float) {
    val evento = MotionEvent.obtain(inicio, agora, acao, x, y, 0)
    evento.source = InputDevice.SOURCE_TOUCHSCREEN
    raiz?.dispatchTouchEvent(evento)
    evento.recycle()
  }
}
