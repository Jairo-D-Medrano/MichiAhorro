# Notas para Claude Code — MichiAhorro

- La fuente es `src/index.html` (un solo archivo). `web/` y `android/app/src/main/assets/` se generan con `bash tools/build.sh`; no los edites a mano.
- Familia Michi (MichiBook, MichiClip): mismo gatito carey, morado #8358DD, Outfit. El usuario habla español y no quiere rojo ni naranja en la interfaz: los gastos van en tinta normal con «−» y los avisos en rosa/magenta (`--warn`).
- Datos en localStorage `michiahorro.v1`: `{v,settings:{cur,theme},accounts[],cats[],tx[],goals[]}`. Movimiento `{id,ts,type:'gasto'|'ingreso'|'mover',amt,cat?,acc,to?,date:'AAAA-MM-DD',note}`. Meta `{id,name,emoji,target,due,created,moves:[{id,amt(+abono/−retiro),date,acc,reason,ts}]}`. Datos viejos deben seguir abriendo: normalizar en `clean()`.
- El saldo de cada cuenta se calcula (inicial + ingresos − gastos ± pasar − abonos + retiros); no se guarda.
- Puente con Android (`AndroidBridge`): `saveBackup`, `pendingBackup`, `exportStart/exportFile/exportDone`, `setTheme`. La página expone `michiBack`, `michiToast`, `michiFlush`, `michiRestorePending`.
- No hay SDK de Android en la nube: se prueba la parte web con Playwright + Chrome a 390×800. El APK lo compila la Action al subir una etiqueta `vX.Y.Z`.
- Nunca subir copias de seguridad (`*.json`) ni llaves.
