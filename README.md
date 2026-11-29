# Midterm · Sơ đồ phòng chiếu tương tác

Đồ án giữa kỳ phát triển ứng dụng Android bằng Java và XML. Ứng dụng vẽ sơ đồ phòng chiếu gồm **154 đối tượng ghế** trên một Canvas, dùng dữ liệu và giá vé giả lập cục bộ.

## Tính năng

- Kéo sơ đồ sau khi phóng to, zoom hai ngón quanh tâm chạm từ **1× đến 4×**, và chạm để chọn hoặc bỏ chọn ghế thường, VIP hoặc ghế đôi.
- Mở Bottom Sheet để xem số ghế, tổng tiền và danh sách cuộn được. Dùng **Định vị** để làm nổi bật ghế trên Canvas hoặc **Bỏ** để bỏ chọn và cập nhật tổng tiền.
- Lọc theo **Tất cả**, **Trống**, **Đã đặt** hoặc **Đang chọn**. Ghế đã chọn vẫn nằm trong Bottom Sheet và được tính tiền khi bộ lọc ẩn ghế đó. Khi định vị ghế bị ẩn, app hiển thị nút **Xóa lọc**.
- Nút **Chú thích** giải thích loại ghế và ký hiệu trạng thái. Nút **Về toàn cảnh** đưa sơ đồ về **1×** bằng hoạt ảnh và giữ nguyên lựa chọn cùng bộ lọc.
- Khi xoay ngang, sơ đồ tự phóng to đồng đều **tối đa 3×** theo chiều rộng khả dụng. Kéo lên xuống để xem các hàng ngoài vùng nhìn hoặc bấm **Về toàn cảnh** để thấy đủ 154 ghế. Bộ lọc, lựa chọn và tổng tiền được giữ khi xoay màn hình.

## Cài đặt trên Windows

### 1. Chuẩn bị môi trường

- Cài **Android Studio**. Dự án đã được chạy bằng Android Studio Rabbit 1 (2026.2.1) với Android Gradle Plugin 9.4.1. [Tải Android Studio](https://developer.android.com/studio)
- Vào **Tools → SDK Manager**. Trong **SDK Platforms**, cài **Android SDK Platform 17 (API 37)**. Trong **SDK Tools**, cài **Android SDK Platform-Tools** và **Android SDK Build-Tools**. Nếu dùng máy ảo, cài thêm **Android Emulator**. [Hướng dẫn cài Android SDK](https://developer.android.com/studio/intro/update.html)
- Dự án dùng **Gradle Wrapper 9.6.0** và yêu cầu **JetBrains JDK 25** để chạy Gradle. Dùng bộ JDK đầy đủ có `bin/jlink.exe`. Trong lần đồng bộ đầu tiên, Gradle có thể cần tải JDK và các thư viện qua mạng. [Cách Android Studio chọn JDK cho Gradle](https://developer.android.com/build/jdks)
- Cài **Git** nếu bạn lấy mã nguồn từ GitHub. [Tải Git cho Windows](https://git-scm.com/install/windows)

### 2. Lấy và mở mã nguồn

Clone dự án bằng PowerShell.

```powershell
git clone --branch main https://github.com/meoden2k/Mobile.git Midterm
Set-Location Midterm
```

Trong Android Studio, chọn **File → Open** và mở thư mục gốc chứa `settings.gradle.kts`. Chờ Gradle Sync hoàn tất. Android Studio tạo `local.properties` theo vị trí SDK trên máy.

### 3. Chạy ứng dụng

1. Trong **Device Manager**, tạo và mở một máy ảo. Đề xuất dùng ảnh hệ thống **API 37** để tái hiện môi trường đã kiểm thử. Thiết bị chạy app cần **API 24 trở lên**.
2. Chọn cấu hình **app** và thiết bị trên thanh công cụ, rồi bấm **Run**. Bạn cũng có thể dùng điện thoại Android đã bật **USB debugging**.
3. Khi app mở, thử chọn một ghế trống rồi bấm **Mở danh sách** để xem mã ghế và tổng tiền.

## Build và kiểm thử bằng PowerShell

Chạy từ thư mục gốc của dự án.

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

APK debug được tạo ở `app/build/outputs/apk/debug/app-debug.apk`. Khi đã mở emulator hoặc kết nối điện thoại, dùng các lệnh sau để chạy kiểm thử thiết bị hoặc cài APK debug.

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
.\gradlew.bat :app:installDebug
```

Ở bản sửa zoom ngang, bản debug build thành công. **6 kiểm thử đơn vị** và **3 ca kiểm thử liên quan trên emulator Medium Phone API 37** đều đạt. Các ca chạy trên emulator kiểm tra kéo và zoom, nhận điểm chạm, giữ lựa chọn và định vị ghế sau khi xoay ngang.

### Lỗi thường gặp

- **SDK location not found.** Kiểm tra **Android SDK Location** trong SDK Manager rồi đồng bộ Gradle. Nếu chạy bằng PowerShell, tạo `local.properties` ở thư mục gốc với dòng `sdk.dir=C:/duong-dan-den/Android/Sdk` và thay bằng đường dẫn SDK thực tế.
- **Thiếu `jlink.exe` hoặc Gradle chọn JRE của VS Code.** Kiểm tra JetBrains JDK 25 trong `gradle/gradle-daemon-jvm.properties`. Trong Android Studio, vào **File → Settings → Build, Execution, Deployment → Build Tools → Gradle**, kiểm tra JDK rồi đồng bộ lại dự án. [Hướng dẫn cấu hình Gradle JDK](https://developer.android.com/build/jdks)
- **No connected devices.** Mở emulator hoặc kết nối điện thoại rồi thử lại.

## Cấu trúc và xử lý tương tác

- `Seat` lưu mã, loại, giá, trạng thái đặt và hình học ghế. `CinemaLayout` tạo 10 hàng gồm 14 ghế đơn mỗi hàng và 2 hàng gồm 7 ghế đôi mỗi hàng. Ghế đôi được xử lý như một đối tượng có thể chọn.
- `CinemaMapView` vẽ toàn bộ sơ đồ trên một Canvas. `MapGestures` phân biệt thao tác kéo, zoom và chạm. `MapViewport` giới hạn tỉ lệ zoom từ 1× đến 4× và giữ sơ đồ trong vùng nhìn khi kéo.
- `MainActivity` quản lý tập mã ghế đã chọn và bộ lọc hiện tại, lưu cả hai trong `Bundle` và đồng bộ Canvas với `SelectedSeatsSheet`. `SeatFilter` dùng chung một điều kiện khi vẽ, nhận chạm và định vị ghế.

Điểm chạm trong View được đổi về tọa độ bố cục, sau đó về tọa độ sơ đồ. Phép đổi áp dụng giống nhau cho trục X và Y.

```text
frame = world * zoom + panOffset
view  = frame * frameScale + frameOffset

frame = (view - frameOffset) / frameScale
world = (frame - panOffset) / zoom
```

Khi zoom, app giữ điểm trên sơ đồ dưới tâm hai ngón tay trong giới hạn kéo. Sau khi đổi tọa độ, app kiểm tra điểm chạm với hình chữ nhật bo góc của ghế. Khoảng cách giữa các ghế và lối đi nằm ngoài vùng chọn. Chế độ ngang mở rộng vùng nhìn và thay đổi mức zoom ban đầu, giữ nguyên tọa độ và hình dáng ghế.

Canvas tái sử dụng `Paint`, `Path` và hình học ghế. Danh sách ghế hiển thị được tính lại khi bộ lọc hoặc lựa chọn thay đổi. Bottom Sheet dùng `RecyclerView` và `DiffUtil` để cập nhật các hàng thay đổi.

## Video minh họa

[Xem video minh họa trên Google Drive](https://drive.google.com/file/d/1zUt-E8TwM-thDTV34n1RfGgE5Z4NyWo2/view?usp=sharing)

## Sử dụng AI

Codex hỗ trợ phân tích đề, chọn màu ghế, triển khai tương tác và viết kiểm thử. Trong quá trình phát triển, lỗi thiếu `jlink.exe` được xử lý bằng JetBrains JDK 25. Bố cục ngang được điều chỉnh sang phóng to đồng đều sau khi xem bản thử. Các yêu cầu và kết quả kiểm tra được ghi trong [nhật ký sử dụng AI](AI-USAGE.md).
