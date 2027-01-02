const fs = require('fs');
const path = require('path');
const { withAndroidManifest, withAppBuildGradle, withDangerousMod } = require('@expo/config-plugins');

const PACOTE = 'br.com.rmscorretora.carfree.car';
const ARQUIVOS_KOTLIN = [
  'CarFreeCarAppService.kt',
  'CarFreeSession.kt',
  'Casa.kt',
  'Painel.kt',
  'NavegadorScreen.kt',
  'Busca.kt',
  'Teclado.kt',
  'Publicidade.kt',
];

/** Copia o módulo Android Auto (Kotlin) para o projeto Android gerado pelo prebuild. */
function withArquivosCar(config) {
  return withDangerousMod(config, [
    'android',
    async (cfg) => {
      const destino = path.join(
        cfg.modRequest.platformProjectRoot,
        'app/src/main/java/br/com/rmscorretora/carfree/car',
      );
      // Sem sobras de arquivos que saíram do módulo.
      fs.rmSync(destino, { recursive: true, force: true });
      fs.mkdirSync(destino, { recursive: true });
      for (const arquivo of ARQUIVOS_KOTLIN) {
        fs.copyFileSync(path.join(__dirname, 'android-auto', arquivo), path.join(destino, arquivo));
      }
      fs.copyFileSync(
        path.join(__dirname, 'android-share', 'CompartilharActivity.kt'),
        path.join(destino, 'CompartilharActivity.kt'),
      );
      const resXml = path.join(cfg.modRequest.platformProjectRoot, 'app/src/main/res/xml');
      fs.mkdirSync(resXml, { recursive: true });
      fs.writeFileSync(
        path.join(resXml, 'automotive_app_desc.xml'),
        '<?xml version="1.0" encoding="utf-8"?>\n<automotiveApp>\n  <uses name="template" />\n</automotiveApp>\n',
      );
      const resDrawable = path.join(cfg.modRequest.platformProjectRoot, 'app/src/main/res/drawable');
      fs.mkdirSync(resDrawable, { recursive: true });
      // Logo do banner da RMS na tela do carro.
      fs.copyFileSync(
        path.join(__dirname, '..', 'assets', 'rms-logo-claro.png'),
        path.join(resDrawable, 'car_rms_logo.png'),
      );
      // Versão de assinatura escura, para o letreiro amarelo.
      fs.copyFileSync(
        path.join(__dirname, '..', 'assets', 'rms-logo.png'),
        path.join(resDrawable, 'car_rms_logo_escuro.png'),
      );
      // Ícones brancos da ActionStrip (o host só aceita ícone, exceto um botão de texto).
      const ICONES = {
        car_ic_atalhos: 'M10,20v-6h4v6h5v-8h3L12,3 2,12h3v8z',
        car_ic_recarregar:
          'M17.65,6.35C16.2,4.9 14.21,4 12,4c-4.42,0 -7.99,3.58 -7.99,8s3.57,8 7.99,8c3.73,0 6.84,-2.55 7.73,-6h-2.08c-0.82,2.33 -3.04,4 -5.65,4 -3.31,0 -6,-2.69 -6,-6s2.69,-6 6,-6c1.66,0 3.14,0.69 4.22,1.78L13,11h7V4l-2.35,2.35z',
        car_ic_computador:
          'M21,2H3c-1.1,0 -2,0.9 -2,2v12c0,1.1 0.9,2 2,2h7v2H8v2h8v-2h-2v-2h7c1.1,0 2,-0.9 2,-2V4c0,-1.1 -0.9,-2 -2,-2zM21,16H3V4h18v12z',
        car_ic_busca:
          'M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5zM9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z',
        car_ic_continuar: 'M8,5v14l11,-7z',
      };
      for (const [nome, caminho] of Object.entries(ICONES)) {
        fs.writeFileSync(
          path.join(resDrawable, `${nome}.xml`),
          `<vector xmlns:android="http://schemas.android.com/apk/res/android" android:width="24dp" android:height="24dp" android:viewportWidth="24" android:viewportHeight="24">\n  <path android:fillColor="#FFFFFF" android:pathData="${caminho}" />\n</vector>\n`,
        );
      }
      return cfg;
    },
  ]);
}

function withManifestCar(config) {
  return withAndroidManifest(config, (cfg) => {
    const app = cfg.modResults.manifest.application[0];

    // "Parked apps": mecanismo oficial que deixa uma Activity de verdade
    // (com WebView) rodar na tela do carro, com o carro parado.
    // https://developer.android.com/training/cars/parked/auto
    app.$['android:appCategory'] = 'video';
    const principal = app.activity.find((a) =>
      (a['intent-filter'] ?? []).some((f) =>
        (f.category ?? []).some((c) => c.$['android:name'] === 'android.intent.category.LAUNCHER')));
    if (principal) {
      const filtroLauncher = principal['intent-filter'].find((f) =>
        (f.category ?? []).some((c) => c.$['android:name'] === 'android.intent.category.LAUNCHER'));
      if (!filtroLauncher.category.some((c) => c.$['android:name'] === 'android.intent.category.CAR_LAUNCHER')) {
        filtroLauncher.category.push({ $: { 'android:name': 'android.intent.category.CAR_LAUNCHER' } });
      }
    }

    app['meta-data'] = app['meta-data'] ?? [];
    if (!app['meta-data'].some((m) => m.$['android:name'] === 'com.google.android.gms.car.application')) {
      app['meta-data'].push({
        $: {
          'android:name': 'com.google.android.gms.car.application',
          'android:resource': '@xml/automotive_app_desc',
        },
      });
    }
    // Obrigatório para a Car App Library: sem isto o serviço do carro quebra ao abrir.
    if (!app['meta-data'].some((m) => m.$['android:name'] === 'androidx.car.app.minCarApiLevel')) {
      app['meta-data'].push({
        $: { 'android:name': 'androidx.car.app.minCarApiLevel', 'android:value': '2' },
      });
    }
    // Surface do carro (template de navegação) + leitura de velocidade.
    const manifest = cfg.modResults.manifest;
    manifest['uses-permission'] = manifest['uses-permission'] ?? [];
    for (const nome of [
      'androidx.car.app.NAVIGATION_TEMPLATES',
      'androidx.car.app.ACCESS_SURFACE',
      'com.google.android.gms.permission.CAR_SPEED',
    ]) {
      if (!manifest['uses-permission'].some((p) => p.$['android:name'] === nome)) {
        manifest['uses-permission'].push({ $: { 'android:name': nome } });
      }
    }

    // Recria o serviço para um prebuild sem --clean não manter a categoria antiga.
    app.service = (app.service ?? []).filter(
      (s) => s.$['android:name'] !== `${PACOTE}.CarFreeCarAppService`);
    {
      app.service.push({
        $: {
          'android:name': `${PACOTE}.CarFreeCarAppService`,
          'android:exported': 'true',
          'android:label': 'CarFree',
          'android:icon': '@mipmap/ic_launcher',
        },
        // A categoria vai no intent-filter: é por ele que o Android Auto lista o app.
        'intent-filter': [{
          action: [{ $: { 'android:name': 'androidx.car.app.CarAppService' } }],
          category: [{ $: { 'android:name': 'androidx.car.app.category.NAVIGATION' } }],
        }],
      });
    }
    app.activity = app.activity ?? [];
    if (!app.activity.some((a) => a.$['android:name'] === `${PACOTE}.CompartilharActivity`)) {
      app.activity.push({
        $: {
          'android:name': `${PACOTE}.CompartilharActivity`,
          'android:exported': 'true',
          'android:theme': '@android:style/Theme.NoDisplay',
        },
        'intent-filter': [{
          action: [{ $: { 'android:name': 'android.intent.action.SEND' } }],
          category: [{ $: { 'android:name': 'android.intent.category.DEFAULT' } }],
          data: [{ $: { 'android:mimeType': 'text/plain' } }],
        }],
      });
    }
    return cfg;
  });
}

function withDependenciaCar(config) {
  return withAppBuildGradle(config, (cfg) => {
    if (!cfg.modResults.contents.includes('androidx.car.app:app-projected')) {
      cfg.modResults.contents = cfg.modResults.contents.replace(
        /dependencies\s*{/,
        "dependencies {\n    implementation 'androidx.car.app:app:1.7.0'\n    implementation 'androidx.car.app:app-projected:1.7.0'",
      );
    }
    return cfg;
  });
}

module.exports = (config) => withDependenciaCar(withManifestCar(withArquivosCar(config)));
