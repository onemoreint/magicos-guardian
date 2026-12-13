<img src="docs/guardian.svg" width="88" alt="Guardian">

# MagicOS Guardian

**¿Qué ocurre al bloquear la pantalla de tu HONOR?** Compara el pulso del proceso y el retraso de una tarea de Android con y sin ahorro de energía.

[![Android CI](https://github.com/onemoreint/magicos-guardian/actions/workflows/android.yml/badge.svg)](https://github.com/onemoreint/magicos-guardian/actions/workflows/android.yml)

Android 8+ · Kotlin · Jetpack Compose · Español / English / Português / 简体中文

[Versiones](https://github.com/onemoreint/magicos-guardian/releases) · [Pruebas](TESTING.md) · [Privacidad](SECURITY.md) · [Distribución](distribution/README.md)

## [Descargar Preview 2 para Android](https://github.com/onemoreint/magicos-guardian/releases/download/v0.1.0-preview.2/MagicOS-Guardian-0.1.0-preview.2.apk)

[Certificado y SHA-256](https://github.com/onemoreint/magicos-guardian/releases/tag/v0.1.0-preview.2) · Paquete separado `.preview` con clave desechable. Sin actualización directa. Conserva tus resultados antes de desinstalar. Pendiente de pruebas en un HONOR físico. El código de main puede incluir cambios posteriores a esta descarga.

<img src="docs/dashboard.png" alt="MagicOS Guardian en un emulador Android 15" width="300">

[Informe de verificación](VALIDATION.md)

## Dos pruebas complementarias

| Prueba | Qué mide | Cómo interpretarla |
| --- | --- | --- |
| Pulso de 60 s | Intervalos de 5 s con al menos una muestra, incluido el inicial | El reposo, la carga del hilo principal y el cierre del proceso afectan el resultado. |
| JobScheduler | Tiempo adicional después del mínimo de 15 min | Android puede agrupar tareas o aplazarlas. No existe una hora máxima garantizada. |

Inicia una prueba, bloquea la pantalla y vuelve al terminar. Guarda tus cifras antes de repetirla, porque se conserva el último resultado de cada tipo. Compara tres intentos cambiando un único ajuste. Guardian solo observa su propia actividad. No modifica políticas de otras apps.

## Build and verify

Independent offline diagnostic for HONOR MagicOS and other Android phones. No ads, root, analytics or account. Use JDK 17, Gradle 8.9, Android SDK 35 and Build Tools 35.0.0.

```sh
gradle :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintDebug
```

CI artifacts are for development. Install public releases only after checking the signature and checksum as described in [RELEASE.md](RELEASE.md).

## Contribuye con tu modelo

[Abre un informe](https://github.com/onemoreint/magicos-guardian/issues/new) con modelo, versión de Android y MagicOS, estado de carga, ahorro de energía y tres mediciones. Omite identificadores privados. También puedes revisar traducciones y enviar cambios con pruebas. Si el diagnóstico te fue útil, una estrella ayuda a otros usuarios a encontrarlo.

## Credits

Created by **José Lugo**. Independent of HONOR. Inspired by [DontKillMyApp](https://github.com/urbandroid-team/dontkillmy-app). This implementation uses passive sampling and JobScheduler. Scores are not comparable. [Apache 2.0](LICENSE) · [NOTICE](NOTICE).
