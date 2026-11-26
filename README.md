# Midterm · Sơ đồ phòng chiếu tương tác

Ứng dụng Android viết bằng Java và XML. Sơ đồ phòng chiếu có 154 đối tượng ghế trên một Canvas, gồm ghế thường, VIP và ghế đôi. App dùng dữ liệu và giá vé giả lập, lưu lựa chọn trong phiên sử dụng và giữ danh sách ghế khi xoay màn hình.

## Cài đặt lại trên Windows

### 1. Chuẩn bị môi trường

- Cài **Android Studio**. Dự án đã được chạy bằng Android Studio Rabbit 1 (2026.2.1) với Android Gradle Plugin 9.4.1. [Tải Android Studio](https://developer.android.com/studio)
- Vào **Tools → SDK Manager**. Trong **SDK Platforms**, cài **Android SDK Platform 17 (API 37)**. Trong **SDK Tools**, cài **Android SDK Platform-Tools** và **Android SDK Build-Tools**. Nếu dùng máy ảo, cài thêm **Android Emulator**. [Hướng dẫn cài Android SDK](https://developer.android.com/studio/intro/update.html)
- Dự án dùng **Gradle Wrapper 9.6.0** và yêu cầu **JetBrains JDK 25** để chạy Gradle. Dùng bộ JDK đầy đủ có `bin/jlink.exe`. Trong lần đồng bộ đầu tiên, Gradle có thể cần tải JDK và các thư viện qua mạng. [Cách Android Studio chọn JDK cho Gradle](https://developer.android.com/build/jdks)
- Cài **Git** nếu bạn lấy mã nguồn từ GitHub. [Tải Git cho Windows](https://git-scm.com/install/windows)

### 2. Lấy và mở mã nguồn

Nếu bạn đã có bản sao của dự án, mở trực tiếp thư mục **Midterm** chứa `settings.gradle.kts`.

Nếu nhánh `main` đã được đẩy lên GitHub, chạy lệnh sau trong PowerShell để tạo bản sao mới.

```powershell
git clone --branch main https://github.com/meoden2k/Mobile.git Midterm
```

Nếu GitHub vẫn hiển thị repo trống, dùng bản sao mã nguồn từ máy đang làm đồ án. Chép thư mục `app/`, `gradle/` và các tệp `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradlew` và `gradlew.bat`. Các tệp Markdown đi kèm chứa hướng dẫn và nhật ký của dự án.

Trong Android Studio, chọn **File → Open**, chọn thư mục gốc **Midterm** và chờ Gradle Sync hoàn tất. Android Studio tạo `local.properties` theo vị trí SDK trên máy mới.

### 3. Chạy ứng dụng

1. Trong **Device Manager**, tạo và mở một máy ảo. Đề xuất dùng ảnh hệ thống **API 37** để tái hiện môi trường đã kiểm thử. Thiết bị chạy app cần **API 24 trở lên**.
2. Chọn cấu hình **app** và thiết bị trên thanh công cụ, rồi bấm **Run**. Bạn cũng có thể dùng điện thoại Android đã bật **USB debugging**.
3. Khi app mở, chụm hoặc tách hai ngón để zoom, kéo sơ đồ sau khi phóng to và chạm ghế trống để chọn. Chạm **Mở danh sách** để xem tổng tiền, **Định vị** để đưa ghế vào vùng nhìn hoặc **Bỏ** để bỏ chọn.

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

### Lỗi thường gặp

- **SDK location not found.** Kiểm tra **Android SDK Location** trong SDK Manager rồi đồng bộ Gradle. Nếu chạy bằng PowerShell, tạo `local.properties` ở thư mục gốc với dòng `sdk.dir=C:/duong-dan-den/Android/Sdk` và thay bằng đường dẫn SDK thực tế.
- **Thiếu `jlink.exe` hoặc Gradle chọn JRE của VS Code.** Kiểm tra JetBrains JDK 25 trong `gradle/gradle-daemon-jvm.properties`. Trong Android Studio, vào **File → Settings → Build, Execution, Deployment → Build Tools → Gradle**, kiểm tra JDK rồi đồng bộ lại dự án. [Hướng dẫn cấu hình Gradle JDK](https://developer.android.com/build/jdks)
- **No connected devices.** Mở emulator hoặc kết nối điện thoại rồi thử lại.

## Cấu trúc và xử lý tương tác

- `Seat` lưu mã, loại, giá, trạng thái đặt và hình học ghế. `CinemaLayout` tạo 10 hàng ghế đơn và 2 hàng ghế đôi; mỗi ghế đôi là một đối tượng có thể chọn.
- `CinemaMapView` vẽ toàn bộ sơ đồ trên một Canvas. `MapGestures` phân biệt thao tác kéo, zoom và chạm. `MapViewport` giới hạn tỉ lệ zoom từ 1× đến 4× và giữ sơ đồ trong vùng nhìn khi kéo.
- `MainActivity` quản lý tập mã ghế đã chọn, lưu trong `Bundle` và cập nhật Canvas cùng `SelectedSeatsSheet`. Bottom Sheet hiển thị số ghế, giá và danh sách cuộn được.

Điểm chạm trong View được đổi về tọa độ bố cục, sau đó về tọa độ sơ đồ. Phép đổi áp dụng giống nhau cho trục X và Y.

```text
frame = world * zoom + panOffset
view  = frame * frameScale + frameOffset

frame = (view - frameOffset) / frameScale
world = (frame - panOffset) / zoom
```

Khi zoom, app giữ điểm trên sơ đồ dưới tâm hai ngón tay trong giới hạn kéo. Sau khi đổi tọa độ, app kiểm tra điểm chạm với hình chữ nhật bo góc của ghế. Khoảng cách giữa các ghế và lối đi nằm ngoài vùng chọn. Canvas tái sử dụng `Paint`, `Path` và hình học ghế để hạn chế cấp phát khi vẽ. Bottom Sheet dùng `RecyclerView` để tái sử dụng các hàng.

## Tiến độ và tài liệu

- Đã thực hiện sơ đồ Canvas, kéo và zoom, chạm chọn ghế và Bottom Sheet.
- Bộ lọc, Reset View và video minh họa sẽ được cập nhật ở các giai đoạn tiếp theo.
- Codex đã hỗ trợ phân tích đề, chọn màu ghế, xử lý lỗi JDK và kiểm tra tương tác trên emulator. Các mốc và kết quả được ghi trong [nhật ký sử dụng AI](AI-USAGE.md).
