package com.michiahorro.app;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.webkit.WebViewAssetLoader;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * MichiAhorro: la app web va dentro del APK (assets/index.html) y se abre en un WebView.
 * Los datos se guardan en el teléfono (almacenamiento del WebView). No usa internet.
 * Hecha igual que MichiBook (misma forma de guardar copias, compartir y el botón atrás).
 */
public class MainActivity extends AppCompatActivity {

    private static final String START_URL = "https://appassets.androidplatform.net/assets/index.html";
    private static final String HOST = "appassets.androidplatform.net";

    private WebView web;
    private ValueCallback<Uri[]> fileCallback;
    private String restoreText;
    private volatile boolean pageReady;
    private File exportFile;
    private String exportType = "text/csv";

    // Restaurar copia: la lee Android (no la página), así funciona aunque Android diga que pesa 0 B.
    private final ActivityResultLauncher<String[]> pickBackup = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                deliverFile(null);
                if (uri != null) readBackup(uri);
            });

    // Guardar copia donde el usuario elija; se revisa que quede completa.
    private final ActivityResultLauncher<String> createBackup = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("application/json"), uri -> {
                final File src = backupTmp();
                if (uri == null || !src.exists()) {
                    showToast("No se guardó la copia.");
                    return;
                }
                new Thread(() -> {
                    try {
                        try (InputStream in = new FileInputStream(src);
                             OutputStream out = getContentResolver().openOutputStream(uri, "wt")) {
                            if (out == null) throw new IOException("sin salida");
                            copy(in, out);
                        }
                        long n = 0;
                        try (InputStream in = getContentResolver().openInputStream(uri)) {
                            if (in == null) throw new IOException("sin lectura");
                            byte[] b = new byte[65536];
                            int r;
                            while ((r = in.read(b)) > 0) n += r;
                        }
                        if (n != src.length()) throw new IOException("incompleta");
                        showToast("Copia guardada.");
                        //noinspection ResultOfMethodCallIgnored
                        src.delete();
                    } catch (Exception e) {
                        showToast("No se pudo guardar la copia. Prueba en otra carpeta.");
                    }
                }, "michiahorro-copia").start();
            });

    private File backupTmp() {
        return new File(getNoBackupFilesDir(), "copia-pendiente.json");
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] b = new byte[65536];
        int n;
        while ((n = in.read(b)) > 0) out.write(b, 0, n);
        out.flush();
    }

    private void readBackup(final Uri uri) {
        new Thread(() -> {
            String text = null;
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                if (in != null) {
                    ByteArrayOutputStream bo = new ByteArrayOutputStream(1 << 16);
                    copy(in, bo);
                    if (bo.size() > 0) text = bo.toString("UTF-8");
                }
            } catch (Exception | OutOfMemoryError ignored) {
            }
            if (text == null) {
                showToast("No se pudo leer ese archivo.");
                return;
            }
            synchronized (MainActivity.this) {
                restoreText = text;
            }
            runOnUiThread(this::tellRestore);
        }, "michiahorro-leer-copia").start();
    }

    private void tellRestore() {
        if (web != null && pageReady) {
            web.evaluateJavascript("window.michiRestorePending&&window.michiRestorePending()", null);
        }
    }

    private void handleOpen(Intent i) {
        if (i == null || (i.getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0) return;
        Uri uri = null;
        if (Intent.ACTION_VIEW.equals(i.getAction())) uri = i.getData();
        else if (Intent.ACTION_SEND.equals(i.getAction()))
            uri = IntentCompat.getParcelableExtra(i, Intent.EXTRA_STREAM, Uri.class);
        if (uri != null) readBackup(uri);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleOpen(intent);
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // De borde a borde (Android 15+ lo obliga). La barra de estado queda visible:
        // la página recibe su alto como --sat para no tapar nada.
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        web = new WebView(this);
        FrameLayout root = new FrameLayout(this);
        root.addView(web, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView()).setAppearanceLightStatusBars(false);

        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            float d = getResources().getDisplayMetrics().density;
            final float top = bars.top / d;
            final float bottom = (ime.bottom > 0 ? 0 : bars.bottom) / d;
            if (web != null) {
                web.evaluateJavascript("(function(){var s=document.documentElement.style;s.setProperty('--sat','" + top
                        + "px');s.setProperty('--sab','" + bottom + "px');})()", null);
            }
            v.setPadding(bars.left, 0, bars.right, ime.bottom);
            return WindowInsetsCompat.CONSUMED;
        });

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);

        final WebViewAssetLoader loader = new WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(this))
                .build();

        web.setWebViewClient(new WebViewClient() {
            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                return loader.shouldInterceptRequest(request.getUrl());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                pageReady = true;
                ViewCompat.requestApplyInsets(view);
                tellRestore();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri u = request.getUrl();
                if (HOST.equals(u.getHost())) return false;
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (ActivityNotFoundException ignored) {
                }
                return true;
            }
        });

        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                // El único archivo que la página pide es la copia de seguridad: la lee Android.
                if (fileCallback != null) fileCallback.onReceiveValue(null);
                fileCallback = callback;
                try {
                    pickBackup.launch(new String[]{"*/*"});
                } catch (Exception e) {
                    deliverFile(null);
                }
                return true;
            }
        });

        web.addJavascriptInterface(new Bridge(), "AndroidBridge");

        // Botón atrás: primero cierra la hoja abierta o vuelve a Inicio; si no hay nada, sale.
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                web.evaluateJavascript("(window.michiBack&&window.michiBack())?'1':'0'", result -> {
                    if (!"\"1\"".equals(result)) {
                        setEnabled(false);
                        getOnBackPressedDispatcher().onBackPressed();
                        setEnabled(true);
                    }
                });
            }
        });

        if (savedInstanceState == null || web.restoreState(savedInstanceState) == null) {
            web.loadUrl(START_URL);
        }
        if (savedInstanceState == null) handleOpen(getIntent());
    }

    private void deliverFile(Uri uri) {
        if (fileCallback != null) {
            fileCallback.onReceiveValue(uri != null ? new Uri[]{uri} : null);
            fileCallback = null;
        }
    }

    private void showToast(String message) {
        runOnUiThread(() -> {
            if (web != null) {
                web.evaluateJavascript("window.michiToast&&window.michiToast(" + JSONObject.quote(message) + ")", null);
            }
        });
    }

    private File exportDir() {
        File d = new File(getCacheDir(), "exports");
        //noinspection ResultOfMethodCallIgnored
        d.mkdirs();
        return d;
    }

    private void shareFile(File f, String type) {
        Uri u = FileProvider.getUriForFile(this, getPackageName() + ".files", f);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.putExtra(Intent.EXTRA_STREAM, u);
        send.setType(type);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        final Intent chooser = Intent.createChooser(send, "Compartir");
        runOnUiThread(() -> {
            try {
                startActivity(chooser);
            } catch (Exception e) {
                showToast("No hay apps para compartir.");
            }
        });
    }

    /** Guarda el archivo en Descargas/MichiAhorro (Android 10 o más nuevo). */
    private void saveToDownloads(File f, String type) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            showToast("Elige dónde guardarlo (por ejemplo, Drive o Archivos).");
            shareFile(f, type);
            return;
        }
        ContentResolver cr = getContentResolver();
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.MediaColumns.DISPLAY_NAME, f.getName());
            v.put(MediaStore.MediaColumns.MIME_TYPE, type);
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/MichiAhorro");
            v.put(MediaStore.MediaColumns.IS_PENDING, 1);
            Uri u = cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
            if (u == null) throw new IOException("sin destino");
            try (OutputStream out = cr.openOutputStream(u); InputStream in = new FileInputStream(f)) {
                if (out == null) throw new IOException("sin salida");
                copy(in, out);
            }
            v.clear();
            v.put(MediaStore.MediaColumns.IS_PENDING, 0);
            cr.update(u, v, null, null);
            showToast("Guardado en Descargas › MichiAhorro");
        } catch (Exception e) {
            showToast("No se pudo guardar.");
        }
    }

    /** Lo que la página puede pedirle a Android. */
    private class Bridge {
        @JavascriptInterface
        public void exportStart() {
            File[] old = exportDir().listFiles();
            if (old != null) for (File f : old) //noinspection ResultOfMethodCallIgnored
                f.delete();
            exportFile = null;
        }

        @JavascriptInterface
        public boolean exportFile(String name, String mime, String base64) {
            try {
                String safe = name.replaceAll("[\\\\/:*?\"<>|\\x00-\\x1f]", "_");
                File f = new File(exportDir(), safe);
                try (FileOutputStream out = new FileOutputStream(f)) {
                    out.write(Base64.decode(base64, Base64.DEFAULT));
                }
                exportFile = f;
                exportType = mime;
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public void exportDone(String mode) {
            File f = exportFile;
            if (f == null) return;
            if ("save".equals(mode)) saveToDownloads(f, exportType);
            else shareFile(f, exportType);
        }

        @JavascriptInterface
        public void setTheme(String theme) {
            runOnUiThread(() -> {
                boolean dark = "dark".equals(theme);
                getWindow().setNavigationBarColor(dark ? Color.parseColor("#131316") : Color.WHITE);
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView())
                        .setAppearanceLightNavigationBars(!dark);
            });
        }

        @JavascriptInterface
        public void saveBackup(String name, String json) {
            try (OutputStream out = new FileOutputStream(backupTmp())) {
                out.write(json.getBytes(StandardCharsets.UTF_8));
            } catch (Exception e) {
                showToast("No se pudo guardar la copia. Revisa si queda espacio.");
                return;
            }
            runOnUiThread(() -> {
                try {
                    createBackup.launch(name);
                } catch (Exception e) {
                    showToast("No se pudo guardar la copia.");
                }
            });
        }

        /** Entrega la copia leída, una sola vez (null si no hay). */
        @JavascriptInterface
        public String pendingBackup() {
            synchronized (MainActivity.this) {
                String t = restoreText;
                restoreText = null;
                return t;
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (web != null) web.saveState(outState);
    }

    @Override
    protected void onPause() {
        if (web != null) web.evaluateJavascript("window.michiFlush&&window.michiFlush()", null);
        super.onPause();
        if (web != null) web.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) web.onResume();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
