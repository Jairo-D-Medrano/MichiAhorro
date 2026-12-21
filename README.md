# MichiAhorro 🐱🪙

Controla tu dinero desde el teléfono: anota lo que entra y lo que sale, mira en qué se va y junta para tus metas de ahorro.
De la familia de [MichiBook](https://github.com/Jairo-D-Medrano/MichiBook) y MichiClip. Funciona sin internet y tus datos se quedan solo en tu teléfono.

## Qué hace (versión 1.0)

- **Movimientos:** gastos, ingresos y «pasar» dinero entre cuentas, con categoría, fecha y nota.
- **¿Dónde está tu dinero?** Cuentas (efectivo, tarjeta, banco o las que crees) con su saldo.
- **Metas de ahorro:** como alcancías. Abonas desde una cuenta y ves la barra de avance y cuándo llegarías a tu ritmo.
- **¿Qué pasa si lo sacas?** Antes de sacar dinero de una meta, la app te muestra cuánto baja y cuánto se retrasa; te pide el motivo y lo guarda en el historial.
- **Resumen del mes:** dona por categoría, comparación con el mes anterior y de qué cuenta salió el dinero.
- **Presupuestos:** un tope al mes por categoría, con aviso al pasarte.
- **Copias:** guardar y restaurar copia (.json) y exportar los movimientos a Excel (CSV).
- Moneda a elegir (pesos, dólar, euro, sol, quetzal…), tema claro u oscuro.

## Instalar

Descarga **MichiAhorro.apk** de la página de [Releases](../../releases), ábrelo en tu teléfono y acepta «Instalar».

## Cómo está hecha

- `src/index.html`: toda la app (un solo archivo HTML, CSS y JavaScript).
- `android/`: proyecto de Android Studio. Un WebView (Java) abre `assets/index.html`. Paquete `com.michiahorro.app`, sin permiso de internet.
- `tools/build.sh`: genera `web/` y `android/app/src/main/assets/` desde `src/`.
- `.github/workflows/publicar-apk.yml`: al subir una etiqueta `vX.Y.Z`, GitHub compila el APK, lo firma con la llave del secreto `DEBUG_KEYSTORE_B64` y lo publica en Releases.

Para sacar una versión nueva: cambia `VERSION` en `src/index.html` y `versionCode`/`versionName` en `android/app/build.gradle.kts`, corre `bash tools/build.sh` y sube la etiqueta.

## Apoyar el proyecto
MichiAhorro es gratis y de código libre. Si te sirve y quieres ayudarme a seguir desarrollando proyectos de código libre, puedes apoyar con una donación voluntaria. ¡Muchas gracias! 💜

### Desde cualquier país: USDT (dólar digital)
- **Red:** Polygon POS (no uses otra red, si no los fondos se pierden)
- **Moneda:** USDT
- **Dirección:** `0x4C430F7Ab9A28C26e2d52F1bbFBbde8913AD73D3`
- **Mínimo:** 1 USDT (es el mínimo que acepta la wallet)

Antes de enviar, comprueba que la dirección empieza con `0x4C430F` y termina con `D73D3`.

<img src="assets/usdt-qr.png" alt="QR para donar USDT en la red Polygon POS" width="220">

<!-- Donaciones desde Bolivia con Yape: cuando tengas el QR, guárdalo como assets/yape-qr.png y quita las marcas de comentario de esta línea:
### En Bolivia: Yape
![QR de Yape](assets/yape-qr.png)
-->

## Licencia

MIT. La fuente Outfit va con su licencia OFL (`tools/fonts/Outfit-OFL.txt`).
