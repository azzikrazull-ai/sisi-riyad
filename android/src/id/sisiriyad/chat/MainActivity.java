package id.sisiriyad.chat;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

/**
 * Sisi Riyad — chat berdua lewat SMS, tanpa internet.
 * Tampilan aplikasi ada di assets/index.html; kelas ini yang mengirim SMS
 * langsung dari dalam aplikasi (tanpa pindah ke aplikasi pesan bawaan)
 * dan yang membaca SMS masuk supaya balasan pasangan masuk ke chat.
 */
public class MainActivity extends Activity {

    private static final int REQ_SMS = 1107;
    private WebView web;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setSupportZoom(false);

        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new SmsBridge(), "SisiSms");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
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

    private void js(final String code) {
        if (web == null) return;
        web.post(new Runnable() {
            @Override
            public void run() {
                try {
                    web.evaluateJavascript(code, null);
                } catch (Exception ignored) {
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
                requestPermissions(
                        new String[]{Manifest.permission.SEND_SMS, Manifest.permission.READ_SMS},
                        REQ_SMS);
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
            } catch (Exception err) {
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
                    if (want.length() >= 6) {
                        String from = tail(digits(address), 9);
                        if (from.isEmpty()) continue;
                        if (!from.endsWith(want) && !want.endsWith(from)) continue;
                    }
                    JSONObject row = new JSONObject();
                    row.put("body", body);
                    row.put("date", date);
                    row.put("address", address == null ? "" : address);
                    out.put(row);
                    found++;
                }
            } catch (Exception err) {
                return "error";
            } finally {
                if (c != null) c.close();
            }
            return out.toString();
        }
    }
}
