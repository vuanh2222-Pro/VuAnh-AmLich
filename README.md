# Widget Lịch Âm & Thời Tiết Trong Suốt (HyperOS 4 - Xiaomi 17T)

Gói dự án Android hoàn chỉnh gồm đầy đủ mã nguồn Kotlin, tài nguyên XML, cấu hình Gradle và kịch bản GitHub Actions tự động đóng gói file `.apk`.

## Cách 1: Xuất file `.apk` tự động trên mây (Không cần cài Android Studio)
1. Giải nén file `LunarWeatherHyperOS4.zip`.
2. Tạo một kho lưu trữ (Repository) mới trên [GitHub](https://github.com) và tải toàn bộ thư mục/tệp bên trong lên (bao gồm cả thư mục `.github/workflows/build-apk.yml`).
3. Vào tab **Actions** trên GitHub -> chọn **Build HyperOS 4 APK** -> bấm **Run workflow**.
4. Sau khoảng 2 phút, tải tệp **LichAmThoiTiet-HyperOS4-APK** ở mục **Artifacts**, giải nén lấy `app-debug.apk` và cài trực tiếp lên **Xiaomi 17T**.

## Cách 2: Biên dịch trực tiếp trên máy tính Windows (Android Studio)
1. Giải nén `LunarWeatherHyperOS4.zip`.
2. Mở **Android Studio** -> **Open** -> chọn thư mục `LunarWeatherHyperOS4`.
3. Chờ Gradle đồng bộ xong, chọn menu **Build > Build Bundle(s) / APK(s) > Build APK(s)** để xuất file `app-debug.apk`.
