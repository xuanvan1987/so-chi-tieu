// Chạy sau `npx cap add android`: chép mã Android gốc và khai báo trong AndroidManifest.
const fs = require("fs"), path = require("path");
const src = path.join(__dirname, "native");
const dst = path.join(__dirname, "android/app/src/main/java/com/example/sochitieu");
if (!fs.existsSync(dst)) { console.error("Chưa có thư mục android. Hãy chạy: npx cap add android"); process.exit(1); }
fs.readdirSync(src).forEach(f => fs.copyFileSync(path.join(src, f), path.join(dst, f)));
const mp = path.join(__dirname, "android/app/src/main/AndroidManifest.xml");
let m = fs.readFileSync(mp, "utf8");
if (!m.includes("SctNotificationService")) {
  const svc = `        <service android:name=".SctNotificationService" android:exported="true" android:label="Sổ chi tiêu" android:permission="android.permission.BIND_NOTIFICATION_LISTENER_SERVICE">
            <intent-filter>
                <action android:name="android.service.notification.NotificationListenerService"/>
            </intent-filter>
        </service>
`;
  const perms = `    <uses-permission android:name="android.permission.REQUEST_IGNORE_BATTERY_OPTIMIZATIONS"/>
    <uses-permission android:name="android.permission.QUERY_ALL_PACKAGES"/>
    <queries><intent><action android:name="android.intent.action.TTS_SERVICE"/></intent></queries>
`;
  m = m.replace("</application>", svc + "    </application>");
  m = m.replace("<application", perms + "    <application");
  fs.writeFileSync(mp, m);
}
console.log("Đã chép mã Android và cập nhật AndroidManifest.xml.");
