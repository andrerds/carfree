const fs = require('fs');
const path = require('path');
const { withAndroidManifest, withAppBuildGradle, withDangerousMod } = require('@expo/config-plugins');

const PACOTE = 'br.com.rmscorretora.carfree.car';
const ARQUIVOS_KOTLIN = ['CarFreeCarAppService.kt', 'CarFreeSession.kt', 'BibliotecaScreen.kt'];

/** Copia o módulo Android Auto (Kotlin) para o projeto Android gerado pelo prebuild. */
function withArquivosCar(config) {
  return withDangerousMod(config, [
    'android',
    async (cfg) => {
      const destino = path.join(
        cfg.modRequest.platformProjectRoot,
        'app/src/main/java/br/com/rmscorretora/carfree/car',
      );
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
      return cfg;
    },
  ]);
}

function withManifestCar(config) {
  return withAndroidManifest(config, (cfg) => {
    const app = cfg.modResults.manifest.application[0];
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
        $: { 'android:name': 'androidx.car.app.minCarApiLevel', 'android:value': '1' },
      });
    }
    app.service = app.service ?? [];
    if (!app.service.some((s) => s.$['android:name'] === `${PACOTE}.CarFreeCarAppService`)) {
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
          category: [{ $: { 'android:name': 'androidx.car.app.category.POI' } }],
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
    if (!cfg.modResults.contents.includes('androidx.car.app:app')) {
      cfg.modResults.contents = cfg.modResults.contents.replace(
        /dependencies\s*{/,
        "dependencies {\n    implementation 'androidx.car.app:app:1.7.0'",
      );
    }
    return cfg;
  });
}

module.exports = (config) => withDependenciaCar(withManifestCar(withArquivosCar(config)));
