package br.com.rmscorretora.carfree.car

import android.annotation.SuppressLint
import android.app.Presentation
import android.content.Context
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
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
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

/** Texto enquanto a página carrega, para o toque não virar tela preta. */
private const val ABRINDO = "Abrindo…"

/**
 * Sem a permissão de velocidade o carro não sabe que está andando: o aviso de
 * movimento não aparece. É só um lembrete, com botão; o vídeo continua.
 */
private const val SEM_PERMISSAO =
  "Sem permissão de velocidade: o aviso de movimento não aparece. Toque em Permitir."
private const val PERMITIR = "Permitir"

/** Página inicial "Site ou busca" (a biblioteca não tem campo de texto). */
const val URL_INICIO = "https://inicio.carfree/"

/** Preferências do app no celular; o carro lê e grava aqui. */
private const val PREFS = "carfree"
private const val CHAVE_DESKTOP = "modo_desktop"
private const val CHAVE_PREENCHER = "preencher_video"
/** Última página vista no carro, para o cartão "Continuar assistindo". */
const val CHAVE_ULTIMO = "ultimo_json"

/** Página desenhada na tela do carro: digita o endereço ou a busca. */
private val HTML_INICIO = """
<!doctype html><html><head><meta name="viewport" content="width=device-width,initial-scale=1">
<style>
  html,body{margin:0;height:100%;background:#0f1118;color:#fff;font-family:sans-serif}
  body{display:flex;flex-direction:column;align-items:center;justify-content:center;gap:18px}
  h1{font-size:26px;font-weight:600;margin:0}
  p{font-size:15px;color:#9aa0b4;margin:0;max-width:70%;text-align:center}
  input{width:70%;max-width:640px;font-size:22px;padding:14px 18px;border-radius:10px;
        border:2px solid #3a6edc;background:#1b1e2a;color:#fff;outline:none}
</style></head><body>
<h1>Site ou busca</h1>
<p>Toque no campo para abrir o teclado. Endereço (pluto.tv) ou o que quer ver
(jogo do flamengo). Depois toque em Buscar.</p>
<input id="q" type="search" placeholder="pluto.tv" autocomplete="off">
<script>
  function ir() {
    var campo = document.getElementById('q');
    if (campo.value.trim()) CarFreeBusca.ir(campo.value);
  }
  document.getElementById('q').addEventListener('keydown', function (e) {
    if (e.key === 'Enter') { e.preventDefault(); ir(); }
  });
  window.__carfreeBusca = ir;
</script></body></html>
""".trimIndent()

/** Navegador de computador: os sites abrem no layout largo. */
private const val UA_COMPUTADOR =
  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) " +
    "Chrome/120.0.0.0 Safari/537.36"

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

/**
 * Liga ou desliga o "Preencher": o vídeo em tela cheia cobre a área toda,
 * cortando as bordas. Vídeo dentro de iframe de outro site não é alcançado.
 */
private fun jsPreencher(ligado: Boolean) = """
(function () {
  var s = document.getElementById('carfree-preencher');
  if (!$ligado) { if (s) s.remove(); return; }
  if (s) return;
  s = document.createElement('style');
  s.id = 'carfree-preencher';
  s.textContent = ':fullscreen video, video:fullscreen { position: fixed !important;' +
    'left: 0 !important; top: 0 !important; width: 100vw !important;' +
    'height: 100vh !important; transform: none !important; object-fit: cover !important }';
  document.head.appendChild(s);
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
  private var carregando: View? = null
  private var permissao: View? = null
  private var modoDesktop = false
  private var uaMovel = ""
  private var superficie: SurfaceContainer? = null
  private var teclado: View? = null
  private var areaVisivel: Rect? = null
  private var largura = 0
  private var altura = 0
  private var telaCheia: View? = null
  private var botaoPreencher: Button? = null
  private var movendo = false
  private var banner: View? = null
  /** Até quando o banner fica; sobrevive à Surface ser recriada no retorno. */
  private var bannerAte = 0L
  private val esconderBanner = Runnable { fecharPublicidade() }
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
    modoDesktop = carContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
      .getBoolean(CHAVE_DESKTOP, false)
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
    if (semPermissao) pedirPermissao() else ouvirVelocidade()
    // Trocou de atalho: o primeiro da conexão abre direto.
    if (jaAbriuAtalho) mostrarPublicidade()
    jaAbriuAtalho = true
  }

  /** Pede a permissão de novo; o pedido aparece no celular. Não trava nada. */
  private fun pedirPermissao() {
    carContext.requestPermissions(listOf(PERMISSAO_VELOCIDADE)) { concedidas, _ ->
      if (concedidas.contains(PERMISSAO_VELOCIDADE)) {
        semPermissao = false
        permissao?.visibility = View.GONE
        ouvirVelocidade()
        atualizarAviso()
      }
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
    // "Voltar" anda no histórico do site.
    val recarregar = Action.Builder()
      .setIcon(icone("car_ic_recarregar"))
      .setOnClickListener { recarregarPagina() }
      .build()
    val versao = Action.Builder()
      .setIcon(icone("car_ic_computador"))
      .setOnClickListener { alternarVersao() }
      .build()
    // Este vai direto para a biblioteca.
    val atalhos = Action.Builder()
      .setIcon(icone("car_ic_atalhos"))
      .setOnClickListener { screenManager.pop() }
      .build()
    return NavigationTemplate.Builder()
      .setActionStrip(
        ActionStrip.Builder()
          .addAction(voltar)
          .addAction(recarregar)
          .addAction(versao)
          .addAction(atalhos)
          .build(),
      )
      // PAN é o que faz o host entregar os gestos de rolagem.
      .setMapActionStrip(ActionStrip.Builder().addAction(Action.PAN).build())
      .build()
  }

  private fun icone(nome: String): CarIcon = CarIcon.Builder(
    IconCompat.createWithResource(
      carContext,
      carContext.resources.getIdentifier(nome, "drawable", carContext.packageName),
    ),
  ).build()

  /** A página inicial é desenhada aqui; o resto é site de verdade. */
  private fun carregar(w: WebView, destino: String) {
    if (destino == URL_INICIO) {
      w.loadDataWithBaseURL(destino, HTML_INICIO, "text/html", "utf-8", null)
    } else {
      w.loadUrl(destino)
    }
  }

  /**
   * Guarda a página para o cartão "Continuar assistindo" da biblioteca.
   * O título vem do próprio site; se não vier, fica o endereço.
   */
  private fun salvarUltimoLugar(endereco: String, w: WebView) {
    if (endereco == URL_INICIO || !endereco.startsWith("http")) return
    w.evaluateJavascript("document.title") { valor ->
      val titulo = try {
        org.json.JSONArray("[$valor]").optString(0)
      } catch (e: Exception) {
        ""
      }
      val prefs = carContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
      prefs.edit().putString(
        CHAVE_ULTIMO,
        JSONObject()
          .put("url", endereco)
          .put("titulo", titulo.ifBlank { endereco }.take(120))
          .put("quando", System.currentTimeMillis())
          .toString(),
      ).apply()
    }
  }

  /** Recarrega a página atual sem perder a tela. */
  private fun recarregarPagina() {
    carregando?.visibility = View.VISIBLE
    web?.reload()
  }

  /** Troca entre o site de computador e o de celular, e guarda a escolha. */
  private fun alternarVersao() {
    modoDesktop = !modoDesktop
    carContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
      .edit().putBoolean(CHAVE_DESKTOP, modoDesktop).apply()
    web?.let { w ->
      w.settings.userAgentString = if (modoDesktop) UA_COMPUTADOR else uaMovel
      carregando?.visibility = View.VISIBLE
      w.reload()
    }
  }

  private fun preenchendo() =
    carContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(CHAVE_PREENCHER, false)

  /** O rótulo do botão diz o que o toque vai fazer. */
  private fun aplicarPreencher() {
    val ligado = preenchendo()
    botaoPreencher?.text = if (ligado) "Ajustar" else "Preencher"
    web?.evaluateJavascript(jsPreencher(ligado), null)
  }

  private fun alternarPreencher() {
    carContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
      .edit().putBoolean(CHAVE_PREENCHER, !preenchendo()).apply()
    aplicarPreencher()
  }

  @SuppressLint("SetJavaScriptEnabled")
  override fun onSurfaceAvailable(surfaceContainer: SurfaceContainer) {
    val surface = surfaceContainer.surface ?: return
    superficie = surfaceContainer
    desmontar()
    // Tela nova (expandir ou mudar de layout): a área visível antiga não vale
    // mais para o novo tamanho; o host manda outra em seguida.
    if (largura != surfaceContainer.width || altura != surfaceContainer.height) {
      areaVisivel = null
    }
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
    uaMovel = w.settings.userAgentString.replace("; wv", "")
    w.settings.userAgentString = if (modoDesktop) UA_COMPUTADOR else uaMovel
    CookieManager.getInstance().setAcceptThirdPartyCookies(w, true)
    w.webViewClient = object : WebViewClient() {
      override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
        request.url.scheme != "http" && request.url.scheme != "https"

      override fun onPageStarted(view: WebView, endereco: String, favicon: android.graphics.Bitmap?) {
        carregando?.visibility = View.VISIBLE
      }

      override fun onPageCommitVisible(view: WebView, endereco: String) {
        carregando?.visibility = View.GONE
        atualizarAviso()
      }

      override fun onPageFinished(view: WebView, endereco: String) {
        carregando?.visibility = View.GONE
        paginaAtual = url to endereco
        view.evaluateJavascript(OUVIR_CAMPOS, null)
        salvarUltimoLugar(endereco, view)
        atualizarAviso()
      }

      // Se o motor da página cair, recria a tela em vez de derrubar o app.
      override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        main.post { recriarNavegador() }
        return true
      }
    }
    // Expõe às páginas só "abrir o teclado", sem argumentos nem retorno.
    w.addJavascriptInterface(object {
      @JavascriptInterface
      fun abrir() {
        main.post { teclado?.visibility = View.VISIBLE }
      }
    }, "CarFreeTeclado")
    // A página inicial="Site ou busca" manda o texto digitado por aqui.
    w.addJavascriptInterface(object {
      @JavascriptInterface
      fun ir(texto: String) {
        val destino = urlOuBusca(texto)
        if (destino.isEmpty()) return
        main.post {
          teclado?.visibility = View.GONE
          carregando?.visibility = View.VISIBLE
          web?.loadUrl(destino)
        }
      }
    }, "CarFreeBusca")
    w.webChromeClient = object : WebChromeClient() {
      private var fechar: CustomViewCallback? = null

      override fun onShowCustomView(view: View, callback: CustomViewCallback) {
        telaCheia?.let { frame.removeView(it) }
        telaCheia = view
        fechar?.onCustomViewHidden()
        fechar = callback
        teclado?.visibility = View.GONE
        // Ocupa toda a área desenhável, acima do WebView.
        frame.addView(view, 1, FrameLayout.LayoutParams(-1, -1))
        botaoPreencher?.visibility = View.VISIBLE
        aplicarPreencher()
      }

      override fun onHideCustomView() {
        telaCheia?.let { frame.removeView(it) }
        telaCheia = null
        fechar?.onCustomViewHidden()
        fechar = null
        botaoPreencher?.visibility = View.GONE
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
      // Acima do banner: "Liberar vídeo" nunca fica coberto.
      elevation = 48f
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
    // Só aparece na tela cheia (a barra do carro já tem o máximo de botões).
    val preencher = Button(p.context).apply {
      alpha = 0.6f
      visibility = View.GONE
      setOnClickListener { alternarPreencher() }
    }
    // Barra de carregamento: mostra que o toque funcionou, em vez de tela preta.
    val carregandoPainel = LinearLayout(p.context).apply {
      orientation = LinearLayout.VERTICAL
      gravity = Gravity.CENTER
      setBackgroundColor(Color.BLACK)
      setPadding(72, 72, 72, 72)
      addView(
        TextView(p.context).apply {
          setTextColor(Color.WHITE)
          textSize = 20f
          text = ABRINDO
        },
        LinearLayout.LayoutParams(-2, -2),
      )
      addView(
        ProgressBar(p.context, null, android.R.attr.progressBarStyleHorizontal).apply {
          isIndeterminate = true
        },
        LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24 },
      )
    }
    // Lembrete de permissão: fica no topo, discreto, e não interrompe o vídeo.
    val avisoPermissao = LinearLayout(p.context).apply {
      orientation = LinearLayout.HORIZONTAL
      gravity = Gravity.CENTER_VERTICAL
      setBackgroundColor(Color.argb(220, 20, 22, 30))
      setPadding(24, 8, 24, 8)
      addView(
        TextView(p.context).apply {
          setTextColor(Color.WHITE)
          textSize = 15f
          text = SEM_PERMISSAO
        },
        LinearLayout.LayoutParams(0, -2, 1f),
      )
      addView(
        Button(p.context).apply {
          text = PERMITIR
          setOnClickListener { pedirPermissao() }
        },
        LinearLayout.LayoutParams(-2, -2),
      )
      visibility = if (semPermissao) View.VISIBLE else View.GONE
    }
    val teclas = criarTeclado(p.context, ::digitar).apply { visibility = View.GONE }
    frame.addView(w)
    frame.addView(teclas, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
    frame.addView(avisoPermissao, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
    frame.addView(preencher, FrameLayout.LayoutParams(-2, -2, Gravity.START or Gravity.CENTER_VERTICAL))
    frame.addView(carregandoPainel, FrameLayout.LayoutParams(-1, -1))
    frame.addView(painel, FrameLayout.LayoutParams(-1, -1))
    p.setContentView(frame)
    p.show()
    apresentacao = p
    raiz = frame
    web = w
    aviso = painel
    teclado = teclas
    carregando = carregandoPainel
    botaoPreencher = preencher
    permissao = avisoPermissao
    aplicarAreaVisivel()
    // Se o carro recriou a tela, a página continua onde estava. A tela de
    // busca sempre abre limpa, com o campo vazio.
    carregar(w, if (url == URL_INICIO) URL_INICIO else paginaAtual?.takeIf { it.first == url }?.second ?: url)
    atualizarAviso()
    desenharPublicidade()
  }

  fun mostrarPublicidade() {
    bannerAte = SystemClock.uptimeMillis() + PUBLICIDADE_MS
    desenharPublicidade()
  }

  private fun desenharPublicidade() {
    val frame = raiz ?: return
    val resta = bannerAte - SystemClock.uptimeMillis()
    if (resta <= 0) return
    banner?.let { frame.removeView(it) }
    banner = criarBanner(frame.context, ::fecharPublicidade).also {
      frame.addView(it, FrameLayout.LayoutParams(-1, -1))
    }
    main.removeCallbacks(esconderBanner)
    main.postDelayed(esconderBanner, resta)
  }

  private fun fecharPublicidade() {
    bannerAte = 0L
    main.removeCallbacks(esconderBanner)
    banner?.let { raiz?.removeView(it) }
    banner = null
  }

  /** A Surface é maior que o que aparece: o host cobre parte dela com a interface dele. */
  override fun onVisibleAreaChanged(visibleArea: Rect) {
    areaVisivel = Rect(visibleArea)
    // O host pode aumentar a área sem recriar a Surface: cresce a tela virtual.
    val nl = maxOf(largura, visibleArea.right)
    val na = maxOf(altura, visibleArea.bottom)
    if (nl > largura || na > altura) {
      largura = nl
      altura = na
      tela?.resize(largura, altura, superficie?.dpi ?: 160)
      apresentacao?.window?.setLayout(largura, altura)
    }
    aplicarAreaVisivel()
  }

  private fun aplicarAreaVisivel() {
    val frame = raiz ?: return
    val area = areaVisivel
    // Área de um tamanho antigo não vale: sem padding, ocupa a tela toda.
    if (area == null || area.isEmpty || area.right > largura || area.bottom > altura) {
      frame.setPadding(0, 0, 0, 0)
      return
    }
    frame.setPadding(area.left, area.top, largura - area.right, altura - area.bottom)
  }

  override fun onSurfaceDestroyed(surfaceContainer: SurfaceContainer) {
    superficie = null
    desmontar()
  }

  /** O motor da página caiu: desenha o navegador de novo, na mesma página. */
  private fun recriarNavegador() {
    val s = superficie ?: return
    onSurfaceAvailable(s)
  }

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
        // Na tela de busca quem decide o destino é a própria página.
        if (w.url == URL_INICIO) {
          w.evaluateJavascript("window.__carfreeBusca && window.__carfreeBusca()", null)
        } else {
          apertar(w, KeyEvent.KEYCODE_ENTER)
        }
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
    main.removeCallbacks(esconderBanner)
    banner = null
    arrastoInicio = 0L
    web?.destroy()
    web = null
    aviso = null
    teclado = null
    carregando = null
    permissao = null
    telaCheia = null
    botaoPreencher = null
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

  companion object {
    /**
     * Última página vista, por URL de origem. O carro às vezes recria a tela
     * (mudança de layout); com isto ela volta na mesma página do site.
     */
    private var paginaAtual: Pair<String, String>? = null

    /** Zerado a cada conexão com o carro (CarFreeSession). */
    var jaAbriuAtalho = false
  }
}
