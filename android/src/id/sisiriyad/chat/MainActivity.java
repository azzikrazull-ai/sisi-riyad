package id.sisiriyad.chat;

import android.Manifest;
import android.app.Activity;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.TypedValue;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Sisi Riyad — chat berdua lewat SMS, tanpa internet.
 *
 * Tampilan aplikasi ada di assets/index.html. Kelas ini yang mengirim SMS
 * langsung dari dalam aplikasi (tanpa pindah ke aplikasi pesan bawaan),
 * yang membaca SMS masuk supaya balasan pasangan masuk ke chat, dan yang
 * menyimpan chat di SharedPreferences (localStorage di WebView file://
 * ditolak di sebagian HP).
 *
 * Kalau ada yang gagal saat menyiapkan tampilan, aplikasi menampilkan
 * pesan galat di layar, bukan layar kosong atau langsung tertutup.
 */
public class MainActivity extends Activity {

    private static final int REQ_SMS = 1107;
    private static final String STORE = "sisi-riyad-store";

    private WebView web;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        try {
            prefs = getSharedPreferences(STORE, MODE_PRIVATE);
            web = new WebView(this);
            WebSettings s = web.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setDatabaseEnabled(true);
            s.setAllowFileAccess(true);
            s.setLoadWithOverviewMode(true);
            s.setUseWideViewPort(true);
            s.setSupportZoom(false);
            s.setBuiltInZoomControls(false);

            web.setWebViewClient(new WebViewClient() {
                @Override
                public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                    if (request != null && request.isForMainFrame()) {
                        showProblem("Tampilan aplikasi gagal dimuat.\n\n"
                                + (error == null ? "" : error.getDescription())
                                + "\n\nCoba tutup lalu buka lagi aplikasi ini.");
                    }
                }

                @Override
                @SuppressWarnings("deprecation")
                public void onReceivedError(WebView view, int code, String description, String failingUrl) {
                    showProblem("Tampilan aplikasi gagal dimuat.\n\n" + description);
                }
            });
            web.addJavascriptInterface(new SmsBridge(), "SisiSms");
            setContentView(web);
            web.loadUrl("file:///android_asset/index.html");
        } catch (Throwable err) {
            showProblem("Aplikasi gagal dibuka di HP ini.\n\n"
                    + err.getClass().getSimpleName() + ": " + err.getMessage()
                    + "\n\nKirimkan tulisan ini supaya bisa diperbaiki.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web == null) return;
        // Setiap kali aplikasi dibuka kembali, ambil SMS baru dari pasangan.
        web.postDelayed(new Runnable() {
            @Override
            public void run() {
                js("window.SisiInboxResume && window.SisiInboxResume()");
            }
        }, 500);
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            try {
                web.destroy();
            } catch (Throwable ignored) {
            }
            web = null;
        }
        super.onDestroy();
    }

    /** Tampilkan pesan galat yang bisa dibaca (di HP tanpa log). */
    private void showProblem(String message) {
        try {
            web = null;
            TextView text = new TextView(this);
            text.setText(message);
            text.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            text.setTextColor(Color.WHITE);
            text.setBackgroundColor(Color.rgb(20, 13, 18));
            int pad = (int) (20 * getResources().getDisplayMetrics().density);
            text.setPadding(pad, pad, pad, pad);
            text.setTextIsSelectable(true);

            ScrollView scroll = new ScrollView(this);
            scroll.setBackgroundColor(Color.rgb(20, 13, 18));
            scroll.addView(text, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            setContentView(scroll);
        } catch (Throwable ignored) {
        }
    }

    private void js(final String code) {
        if (web == null) return;
        web.post(new Runnable() {
            @Override
            public void run() {
                try {
                    if (web != null) web.evaluateJavascript(code, null);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        if (code == REQ_SMS) {
            boolean send = canSend();
            js("window.SisiPermResult && window.SisiPermResult(" + (send ? "true" : "false") + ")");
            if (send) js("window.SisiInboxResume && window.SisiInboxResume()");
        }
    }

    private boolean canSend() {
        return checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private boolean canRead() {
        return checkSelfPermission(Manifest.permission.READ_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    private void askPermissions() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    requestPermissions(
                            new String[]{Manifest.permission.SEND_SMS, Manifest.permission.READ_SMS},
                            REQ_SMS);
                } catch (Throwable ignored) {
                }
            }
        });
    }

    private static String digits(String raw) {
        if (raw == null) return "";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if (Character.isDigit(c)) out.append(c);
        }
        return out.toString();
    }

    private static String tail(String text, int count) {
        if (text == null) return "";
        return text.length() <= count ? text : text.substring(text.length() - count);
    }

    /** Jembatan yang dipanggil dari JavaScript di index.html. */
    private class SmsBridge {

        @JavascriptInterface
        public boolean isNative() {
            return true;
        }

        @JavascriptInterface
        public boolean canSend() {
            return MainActivity.this.canSend();
        }

        @JavascriptInterface
        public boolean canRead() {
            return MainActivity.this.canRead();
        }

        @JavascriptInterface
        public void ask() {
            askPermissions();
        }

        /** Chat tersimpan di SharedPreferences; "" kalau belum ada. */
        @JavascriptInterface
        public String readStore() {
            try {
                String value = prefs == null ? "" : prefs.getString("data", "");
                return value == null ? "" : value;
            } catch (Throwable err) {
                return "";
            }
        }

        @JavascriptInterface
        public void writeStore(String json) {
            try {
                if (prefs != null) {
                    prefs.edit().putString("data", json == null ? "" : json).apply();
                }
            } catch (Throwable ignored) {
            }
        }

        /** Kirim SMS langsung dari aplikasi. Balasan: ok | noperm | nonumber | error */
        @JavascriptInterface
        public String send(String number, String body) {
            final String text = body == null ? "" : body.trim();
            if (text.isEmpty()) return "error";
            String target = digits(number);
            if (target.length() < 5) return "nonumber";
            if (!canSend()) {
                askPermissions();
                return "noperm";
            }
            try {
                SmsManager manager = SmsManager.getDefault();
                ArrayList<String> parts = manager.divideMessage(text);
                if (parts != null && parts.size() > 1) {
                    manager.sendMultipartTextMessage(target, null, parts, null, null);
                } else {
                    manager.sendTextMessage(target, null, text, null, null);
                }
                return "ok";
            } catch (Throwable err) {
                return "error";
            }
        }

        /** Ambil SMS masuk dari nomor pasangan sebagai JSON: [{body,date,address}]. */
        @JavascriptInterface
        public String inbox(String number, int limit) {
            if (!canRead()) {
                askPermissions();
                return "noperm";
            }
            String want = tail(digits(number), 9);
            if (want.length() < 6) return "nonumber";
            int max = limit < 1 ? 1 : (limit > 80 ? 80 : limit);
            JSONArray out = new JSONArray();
            Cursor c = null;
            try {
                c = getContentResolver().query(
                        Uri.parse("content://sms/inbox"),
                        new String[]{"body", "date", "address"},
                        null, null, "date DESC");
                int found = 0;
                while (c != null && c.moveToNext() && found < max) {
                    String body = c.getString(0);
                    long date = c.getLong(1);
                    String address = c.getString(2);
                    if (body == null || body.trim().isEmpty()) continue;
                    String from = tail(digits(address), 9);
                    if (from.isEmpty()) continue;
                    if (!from.endsWith(want) && !want.endsWith(from)) continue;
                    JSONObject row = new JSONObject();
                    row.put("body", body);
                    row.put("date", date);
                    row.put("address", address == null ? "" : address);
                    out.put(row);
                    found++;
                }
            } catch (Throwable err) {
                return "error";
            } finally {
                if (c != null) c.close();
            }
            return out.toString();
        }
    }
}
