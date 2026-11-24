# Hướng dẫn làm đồ án Midterm

## Phạm vi

- Đề tài đã chọn là **sơ đồ phòng chiếu rạp phim tương tác**. Đối chiếu yêu cầu và tiêu chí chấm với [đề bài](docs/De_thi_giua_ky_CNTN2024.pdf).
- Dự án Android native dùng Java và XML, module `app`, package `com.example.midterm`. Màn hình hiện tại bắt đầu từ `MainActivity.java` và `activity_main.xml`. Dùng Gradle Wrapper và các thư viện sẵn có của dự án.
- Dùng dữ liệu giả lập chạy cục bộ. API, cơ sở dữ liệu, đăng nhập và thanh toán nằm ngoài phạm vi đồ án hiện tại.
- Làm từng mốc có thể build và kiểm tra. Nếu phát hiện điểm chưa rõ trong đề, ghi lại cách hiểu và giả định có ảnh hưởng đến kết quả.

## Các giai đoạn

1. **Dữ liệu và Canvas.** Dựng 10 hàng, mỗi hàng 14 ghế đơn, và 2 hàng, mỗi hàng 7 ghế đôi, tổng cộng **154 đối tượng**. Mỗi ghế đôi được tính là một đối tượng có thể chọn. Bố trí ghế thường, VIP, ghế đôi, màn chiếu, lối đi và nhãn hàng sao cho nhận ra toàn cảnh ở góc nhìn mặc định.
2. **Kéo, zoom và chạm chọn.** Làm kéo một ngón có giới hạn, zoom hai ngón quanh tâm chạm và xác định ghế được chạm sau khi kéo hoặc zoom. Kiểm tra ghế sát lối đi, sát mép và ghế đôi trước khi làm các công cụ phụ.
3. **Bottom Sheet.** Chế độ thu gọn hiển thị số ghế đã chọn và tổng giá giả lập. Chế độ mở rộng có danh sách cuộn được, cho phép định vị hoặc làm nổi bật ghế trên Canvas và bỏ từng ghế. Giữ một phần sơ đồ nhìn thấy khi mở rộng.
4. **Chú thích, bộ lọc và Reset View.** Thêm chú thích dễ mở, chọn ít nhất một tiêu chí lọc, hiển thị điều kiện hiện tại và cho phép xóa lọc. Hiện thông báo rõ khi không có kết quả. Reset View có hoạt ảnh và giữ bộ lọc cùng lựa chọn. Kiểm tra bố cục và trạng thái ở cả chế độ dọc và ngang.
5. **Kiểm thử và hồ sơ nộp.** Sửa lỗi, xác minh bản build, hoàn tất README, quay video và kiểm tra quyền truy cập đường dẫn GitHub và video.

## Yêu cầu triển khai

- Vẽ toàn bộ sơ đồ trong một `Custom View` trên một Canvas. Mỗi ghế là dữ liệu và hình học trong sơ đồ. Các nút điều khiển, chú thích và Bottom Sheet dùng thành phần giao diện Android phù hợp.
- Dùng mã ghế ổn định và duy nhất. Tách dữ liệu ghế, trạng thái tương tác và lớp vẽ. Dùng ít nhất ba trạng thái hiển thị rõ ràng gồm trống, đang chọn và đã đặt. Khi bỏ chọn, ghế trở về trạng thái gốc của chính nó.
- Dùng chung một nguồn trạng thái cho Canvas, bộ lọc và Bottom Sheet. Canvas và Bottom Sheet cập nhật lẫn nhau ngay khi thao tác. Giữ lựa chọn khi lọc và khi xoay màn hình. Nếu ghế đã chọn nằm ngoài bộ lọc, giữ ghế trong danh sách và cho người dùng biết khi cần xóa lọc để định vị ghế.
- Dùng cùng một phép biến đổi khi vẽ và xác định điểm chạm. Với `screen = world * scale + offset`, phép đổi ngược là `world = (screen - offset) / scale`. Tọa độ chạm và tọa độ vẽ phải dùng cùng gốc của View. Khi zoom, giữ điểm trên sơ đồ dưới tâm hai ngón tay ổn định trong giới hạn dịch chuyển và tỉ lệ.
- Phân biệt thao tác chạm với kéo và zoom để tránh chọn nhầm. Dùng hình học của ghế để xử lý điểm chạm sát mép và giữ lối đi ngoài vùng chọn.
- Tái sử dụng `Paint`, `Path`, `RectF` và hình học ghế. Tránh cấp phát đối tượng đồ họa nặng trong `onDraw()` và yêu cầu vẽ lại khi dữ liệu, trạng thái hiển thị hoặc góc nhìn thay đổi.

## Kiểm tra trước khi chốt một mốc

Trong PowerShell, chạy các lệnh phù hợp từ thư mục gốc dự án:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

- Chạy app trên máy thật hoặc emulator để kiểm tra tương tác. Ghi rõ phần nào đã build, đã chạy và phần nào còn cần kiểm tra.
- Xác nhận có 154 ghế với mã duy nhất, các phân khu và lối đi đọc được ở góc nhìn mặc định.
- Thử kéo tới biên, zoom tới giới hạn và chạm lại cùng một ghế. Thử ghế thường, VIP, ghế đôi, ghế đã đặt, mép ghế và lối đi.
- Thử lọc, xóa lọc và trường hợp không có kết quả. Thử chọn trên Canvas, định vị và bỏ ghế trong Bottom Sheet. Kiểm tra tổng giá và số ghế sau mỗi thay đổi.
- Khi đang có lựa chọn và bộ lọc, thử Reset View và xoay ngang rồi xoay dọc. Kiểm tra lựa chọn còn đúng, danh sách không trùng mục và Bottom Sheet vẫn cuộn được.

## Git và hồ sơ nộp

- Chia khoảng **6 commit có ý nghĩa** theo tiến độ thực tế, phù hợp yêu cầu lịch sử Git của đề. Các mốc gợi ý gồm dữ liệu và Canvas, kéo và zoom, chạm chọn, Bottom Sheet, bộ lọc và xoay màn hình, kiểm thử và tài liệu.
- Giữ lịch sử Git theo đúng quá trình làm. Khi chuẩn bị commit, rà soát các tệp sẽ đưa lên `meoden2k/Mobile`. Giữ `local.properties`, tệp build sinh tự động và thông tin xác thực ngoài repo.
- README cần có mô tả đề tài, hướng dẫn chạy, kiến trúc, tổ chức dữ liệu, công thức tọa độ, cách xác định ghế được chạm, quản lý trạng thái, tối ưu hiệu năng, link video và nhật ký AI.
- Video dài **1–5 phút**, trình bày kéo, zoom, chọn và bỏ chọn, lọc, Bottom Sheet và đồng bộ hai chiều, Reset View và giữ lựa chọn khi xoay màn hình.

## Cập nhật nhật ký AI

- Sau mỗi yêu cầu có kết quả liên quan đến đồ án, thêm một dòng vào cuối bảng trong [AI-USAGE.md](AI-USAGE.md). Giữ ba cột `date | prompt | result` và thứ tự các mục đã ghi.
- Dùng ngày thực hiện theo định dạng `DD/MM/YYYY`. Ghi nguyên văn yêu cầu hoặc tóm tắt sát ý nếu dài. Viết kết quả thực tế trong một câu ngắn, ưu tiên tên tệp, tính năng hoặc kết quả kiểm tra. Nếu bước kiểm tra còn dang dở, ghi rõ phần đó.
- Nếu yêu cầu có nhiều dòng, gộp vào một dòng. Dùng `&#124;` cho dấu gạch đứng xuất hiện trong nội dung ô để bảng hiển thị đúng.
- Khi chuẩn bị nộp bài, tóm tắt các mốc sử dụng AI trong `README.md` và dẫn đến `AI-USAGE.md`. Bổ sung công cụ đã dùng, phần mã AI tạo hoặc sửa, hạn chế và cách người làm kiểm tra hoặc điều chỉnh theo yêu cầu của đề.
