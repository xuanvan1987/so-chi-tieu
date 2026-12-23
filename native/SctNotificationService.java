package com.example.sochitieu;

import android.app.Notification;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

public class SctNotificationService extends NotificationListenerService {
    private static final Pattern P = Pattern.compile(
            "([+-])\\s*([0-9][0-9.,]*)\\s*(?:VND|VNĐ|đ)", Pattern.CASE_INSENSITIVE);
    private static String last = "";

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            String pkg = sbn.getPackageName();
            if (pkg.equals(getPackageName())) return;
            Bundle e = sbn.getNotification().extras;
            CharSequence title = e.getCharSequence(Notification.EXTRA_TITLE);
            CharSequence body = e.getCharSequence(Notification.EXTRA_BIG_TEXT);
            if (body == null) body = e.getCharSequence(Notification.EXTRA_TEXT);
            String all = (title == null ? "" : title + " ") + (body == null ? "" : body);
            Matcher m = P.matcher(all);
            if (!m.find()) return;

            String key = pkg + "|" + all;
            if (key.equals(last)) return;
            last = key;

            boolean in = m.group(1).equals("+");
            long amt = Long.parseLong(m.group(2).replaceAll("[^0-9]", ""));

            PackageManager pm = getPackageManager();
            String label = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();

            SharedPreferences sp = getSharedPreferences("sct", 0);
            JSONObject s = new JSONObject(sp.getString("json", "{}"));
            if (!s.optBoolean("on", true)) return;
            String type = s.optString("type", "all");
            if (type.equals("in") && !in) return;
            if (type.equals("out") && in) return;
            boolean listed = false;
            JSONArray bk = s.optJSONArray("banks");
            if (bk != null) for (int i = 0; i < bk.length(); i++)
                if (label.equalsIgnoreCase(bk.optString(i))) listed = true;
            if (!listed && !BankDetector.isBank(pkg, label)) return;
            JSONArray ig = s.optJSONArray("ignore");
            if (ig != null) for (int i = 0; i < ig.length(); i++)
                if (label.equalsIgnoreCase(ig.optString(i))) return;

            JSONArray tx = new JSONArray(sp.getString("tx", "[]"));
            JSONObject t = new JSONObject();
            t.put("t", in ? "in" : "out");
            t.put("a", amt);
            t.put("b", label);
            t.put("ts", System.currentTimeMillis());
            tx.put(t);
            if (tx.length() > 500) {
                JSONArray cut = new JSONArray();
                for (int i = tx.length() - 500; i < tx.length(); i++) cut.put(tx.get(i));
                tx = cut;
            }
            sp.edit().putString("tx", tx.toString()).apply();

            String verb = in ? "được nhận" : "bị trừ";
            String money = amt + " VND";
            String fmt = s.optString("fmt", "compact");
            String text;
            if (fmt.equals("amount")) text = Character.toUpperCase(verb.charAt(0)) + verb.substring(1) + " " + money;
            else if (fmt.equals("full")) text = all;
            else text = "Tài khoản của quý khách " + verb + " " + money;
            Speaker.speak(this, s, text);
        } catch (Exception ignored) {}
    }
}
