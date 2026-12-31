package tr.butce.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.webkit.*;
import android.widget.FrameLayout;
import android.widget.Toast;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/** Bütçe sayfasını uygulama içinde, internet izni olmadan gösterir. */
public class MainActivity extends Activity {
    // Kayıtlar bu adrese bağlı saklanır; değiştirilirse eski kayıtlar görünmez.
    private static final String ADRES = "https://butce.invalid/index.html";
    private static final int YEDEKLE = 1, SEC = 2;
    private WebView web;
    private ValueCallback<Uri[]> secim;
    private String yedek;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) yedek = b.getString("yedek");
        FrameLayout kok = new FrameLayout(this);
        kok.setBackgroundColor(getColor(R.color.yesil));
        View alt = new View(this);
        alt.setBackgroundColor(Color.WHITE);
        kok.addView(alt, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, Gravity.BOTTOM));
        web = new WebView(this);
        FrameLayout.LayoutParams yer = new FrameLayout.LayoutParams(-1, -1);
        kok.addView(web, yer);
        // Çentik, gezinme çubuğu ve klavye sayfanın üstünü kapatmasın.
        if (Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            kok.setOnApplyWindowInsetsListener((v, i) -> {
                Insets c = i.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                yer.setMargins(c.left, c.top, c.right, c.bottom);
                web.setLayoutParams(yer);
                alt.getLayoutParams().height = c.bottom;
                alt.requestLayout();
                return WindowInsets.CONSUMED;
            });
        }
        // Alt gezinme çubuğu beyaz, simgeleri koyu.
        getWindow().setNavigationBarColor(Color.WHITE);
        kok.setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        setContentView(kok);

        WebSettings a = web.getSettings();
        a.setJavaScriptEnabled(true);
        a.setDomStorageEnabled(true);
        a.setAllowFileAccess(false);
        a.setAllowContentAccess(true);
        web.addJavascriptInterface(new Kopru(), "Telefon");
        web.setWebViewClient(new WebViewClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                try {
                    if (ADRES.equals(r.getUrl().toString()))
                        return new WebResourceResponse("text/html", "utf-8", getAssets().open("index.html"));
                } catch (IOException e) { /* aşağıda boş yanıt döner */ }
                return new WebResourceResponse("text/plain", "utf-8", 404, "Yok", null, new ByteArrayInputStream(new byte[0]));
            }
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onJsAlert(WebView v, String u, String m, JsResult r) {
                new AlertDialog.Builder(MainActivity.this).setMessage(m)
                    .setPositiveButton("Tamam", (d, w) -> r.confirm()).setOnCancelListener(d -> r.cancel()).show();
                return true;
            }
            @Override public boolean onJsConfirm(WebView v, String u, String m, JsResult r) {
                new AlertDialog.Builder(MainActivity.this).setMessage(m)
                    .setPositiveButton("Evet", (d, w) -> r.confirm()).setNegativeButton("Vazgeç", (d, w) -> r.cancel())
                    .setOnCancelListener(d -> r.cancel()).show();
                return true;
            }
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> c, FileChooserParams p) {
                if (secim != null) secim.onReceiveValue(null);
                secim = c;
                // Bazı telefonlar .json dosyasını tanımadığı için bütün dosyalar gösterilir.
                if (!ac(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), SEC)) {
                    secim = null;
                    return false;
                }
                return true;
            }
        });
        web.loadUrl(ADRES);
    }

    private boolean ac(Intent i, int kod) {
        try { startActivityForResult(i, kod); return true; }
        catch (ActivityNotFoundException e) { yaz("Telefonda dosya seçme ekranı bulunamadı."); return false; }
    }

    private void yaz(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private class Kopru {
        @JavascriptInterface public void yedek(String ad, String icerik) {
            runOnUiThread(() -> {
                yedek = icerik;
                ac(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType("application/json").putExtra(Intent.EXTRA_TITLE, ad), YEDEKLE);
            });
        }
    }

    @Override protected void onActivityResult(int kod, int sonuc, Intent veri) {
        Uri u = sonuc == RESULT_OK && veri != null ? veri.getData() : null;
        if (kod == SEC && secim != null) {
            secim.onReceiveValue(u == null ? null : new Uri[]{u});
            secim = null;
        } else if (kod == YEDEKLE) {
            if (u != null && yedek != null) {
                try (OutputStream o = getContentResolver().openOutputStream(u, "wt")) {
                    o.write(yedek.getBytes(StandardCharsets.UTF_8));
                    o.flush();
                    yaz("Yedek kaydedildi.");
                } catch (Exception e) { yaz("Yedek kaydedilemedi. Başka bir klasör dene."); }
            }
            yedek = null;
        }
    }

    @Override protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        if (yedek != null) b.putString("yedek", yedek);
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("geri()", s -> { if (!"true".equals(s)) moveTaskToBack(true); });
    }

    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
}
