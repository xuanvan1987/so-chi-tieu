# Sổ chi tiêu - đóng gói APK (Capacitor)

## Cần cài trước
- Node.js 18 trở lên
- JDK 17
- Android SDK (cài cùng Android Studio là đơn giản nhất)

## Build APK debug (để cài thử)
```
npm install
npx cap add android
npx cap sync android
node patch-android.js     # chép mã Android gốc + khai báo service
cd android
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```
File APK nằm ở: android/app/build/outputs/apk/debug/app-debug.apk

Chép file này sang điện thoại, bật "Cài ứng dụng không rõ nguồn gốc" rồi mở để cài.

## Hoặc dùng Android Studio
```
npx cap open android
```
Sau đó chọn Build > Build Bundle(s) / APK(s) > Build APK(s).

## Sửa giao diện
Sửa www/index.html, rồi chạy `npx cap sync android` và build lại.

## Lưu ý
- Giọng đọc (speechSynthesis) trong WebView Android phụ thuộc vào máy, có thể không đọc được tiếng Việt.
- Bản này chưa tự đọc thông báo ngân hàng thật; việc đó cần mã Android gốc.
- Đổi appId trong capacitor.config.json trước khi phát hành.

## Mã Android gốc (thư mục native/)
- SctNotificationService: đọc thông báo ngân hàng (cần cấp quyền Truy cập thông báo), lọc theo loại/ngân hàng, lưu giao dịch và đọc thành tiếng.
- Speaker: TingTing, đọc lặp lại, giảm âm lượng app khác, tăng âm lượng tối đa, phát khi Im lặng (dùng luồng báo thức), chọn luồng Media/Thông báo/Nhạc chuông.
- SctPlugin: cầu nối giữa giao diện web và Android (cấp quyền, bỏ tối ưu pin, danh sách ứng dụng, giao dịch).
- Chưa làm: chọn Loa ngoài/Tai nghe và chọn giọng đọc (đang dùng giọng tiếng Việt mặc định của máy).
- Giao dịch được nhận diện bằng mẫu "+/- số tiền VND". Nếu thông báo ngân hàng của bạn khác, sửa biểu thức trong SctNotificationService.java.

## Build APK trên đám mây (không cần cài gì)
1. Tạo tài khoản GitHub, tạo kho (repository) mới.
2. Tải toàn bộ nội dung thư mục này lên kho (kể cả thư mục .github).
3. Vào tab Actions, chọn "Build APK", bấm Run workflow (hoặc đợi chạy tự động sau khi tải lên).
4. Khi chạy xong (khoảng 5 đến 10 phút), mở lần chạy đó, kéo xuống mục Artifacts và tải so-chi-tieu-apk. Giải nén được app-debug.apk.

## Cập nhật
- Mục "Cài đặt giọng nói" có nút mở thẳng màn hình "Cài đặt chuyển văn bản sang lời nói" của Android (chọn công cụ, ngôn ngữ, tốc độ, độ cao).
- Danh sách ứng dụng trong máy lấy qua SctPlugin.getInstalledApps (cần QUERY_ALL_PACKAGES, đã khai báo).
- Đã khai báo <queries> cho TTS để Android 11 trở lên tìm được công cụ đọc.

## Tự nhận diện ngân hàng
- BankDetector.java nhận diện app ngân hàng và ví điện tử trong máy theo tên gói và tên hiển thị (Vietcombank, BIDV, VietinBank, Techcombank, MB, ACB, TPBank, VPBank, Agribank, MoMo, ZaloPay...).
- Danh sách được điền tự động vào mục "Bỏ qua thông báo từ ngân hàng" mỗi lần mở app.
- Service chỉ đọc thông báo từ app ngân hàng nhận diện được hoặc app bạn đã thêm tay.
- Ngân hàng nào chưa nhận diện được: gõ tên ứng dụng vào ô để thêm, hoặc bổ sung từ khóa trong BankDetector.java.
