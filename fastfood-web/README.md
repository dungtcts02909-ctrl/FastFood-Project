# FastFood Web – Website bán thức ăn nhanh (Spring Boot + Thymeleaf + H2)

Website mẫu để thực hiện Test Case / Selenium / JUnit. Java 17, Spring Boot 3.3.5, CSDL H2 chạy trong bộ nhớ (không cần cài database).

## Chạy trên Eclipse
1. **File → Import → Maven → Existing Maven Projects** → chọn thư mục `fastfood-web` → Finish. Chờ Eclipse tải thư viện (góc dưới phải).
2. JDK phải từ 17 trở lên (Window → Preferences → Java → Installed JREs).
3. Chuột phải `src/main/java/com/fastfood/web/FastFoodApplication.java` → **Run As → Java Application**.
4. Thấy dòng `Started FastFoodApplication` trong Console là chạy xong. Mở trình duyệt: **http://localhost:8080**
5. Dừng app: nút đỏ ở tab Console. Mỗi lần chạy lại, dữ liệu được nạp lại từ đầu.

Chạy bằng dòng lệnh: `mvn spring-boot:run`. Nếu cổng 8080 bị chiếm: đổi `server.port` trong `application.properties`.
Xem CSDL: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:fastfood`, user `sa`, mật khẩu để trống).

## Tài khoản mẫu
| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin | admin@fastfood.test | Admin@123 |
| Customer 1 (có 3 đơn: #1 Đã giao, #2 Chưa giao, #3 Đang giao) | customer@fastfood.test | Customer@123 |
| Customer 2 (có đơn #4) | customer2@fastfood.test | Customer@123 |

## Bản đồ chức năng ↔ Test Case
| Test Case | Địa chỉ / thao tác |
|---|---|
| TC_001–005 Đăng ký | `/register` |
| TC_006, 007 Danh sách món / combo | `/menu`, `/combos` |
| TC_008, 009 Chi tiết món / combo | `/products/{id}`, `/combos/{id}` |
| TC_010–015 Tìm kiếm thường + nâng cao (tên, giá, loại; Min > Max báo lỗi) | form trên `/menu` |
| TC_016–018 Đăng nhập | `/login` |
| TC_019 Đăng nhập Google | Nút giữ chỗ (vô hiệu), cần cấu hình OAuth nên chưa làm |
| TC_020–021 Hồ sơ Customer | `/profile` (SĐT: 10 số, bắt đầu bằng 0) |
| TC_022–023 Đặt món, số lượng không hợp lệ | nút "Thêm vào giỏ" (số lượng 1–99) |
| TC_024 Kiểm tra đơn trước khi xác nhận | `/cart` |
| TC_025–026 Thanh toán thử nghiệm thành công / bị từ chối | chọn phương thức ở `/cart` (mô phỏng, không có giao dịch thật) |
| TC_027–029 Lịch sử, hóa đơn, trạng thái đơn | `/orders`, `/orders/{id}` |
| TC_030 Không xem được đơn người khác | Đăng nhập customer 1, mở `/orders/4` → 403 |
| TC_031–032 Admin đăng nhập | `/admin/login` (hoặc `/login`) |
| TC_033 Hồ sơ Admin | `/admin/profile` |
| TC_034–038 Quản lý tài khoản (Admin tự xóa mình bị chặn; user đã có đơn không xóa được) | `/admin/users` |
| TC_039–042 Quản lý loại món | `/admin/categories` |
| TC_043–046 Quản lý combo | `/admin/combos` |
| TC_047–051 Danh sách đơn, cập nhật trạng thái | `/admin/orders` |

Quy tắc chuyển trạng thái đơn (TC_051): Chưa giao → Đang giao → Đã giao. Không chuyển ngược hoặc nhảy bước.
Với TC_048–050 hãy chọn đơn phù hợp: ví dụ đơn #2 (Chưa giao) → Đang giao; đơn #3 (Đang giao) → Đã giao.

## Cấu trúc mã nguồn
```
src/main/java/com/fastfood/web
├── model/       Entity (User, Category, Product, Combo, CustomerOrder, OrderItem) + enum
├── repo/        Spring Data JPA repository
├── service/     Nghiệp vụ (UserService, CatalogService, OrderService, Cart) + lỗi nghiệp vụ
├── controller/  Auth, Menu, Cart, Order, Profile, Admin* + xử lý lỗi 403/404
└── config/      Chặn truy cập (AuthInterceptor), BCrypt, dữ liệu mẫu (DataInitializer)
src/main/resources/templates   Giao diện Thymeleaf
```

## Chạy Selenium trên web này
Xem phần cuối file `selenium-testng/src/test/resources/config.properties`: bỏ dấu `#` ở 6 dòng cuối, chạy web trước rồi chạy `testng.xml`.
Các `id` trên giao diện (`fullName`, `email`, `password`, `btnRegister`, `btnLogin`, `categoryName`, `btnSave`, `searchBox`, `categoryTable`, `message`) đã khớp với Page Object.

## Giới hạn
- Mã nguồn **chưa được chạy thử trên Spring** khi tạo (môi trường tạo không tải được thư viện). Nếu gặp lỗi khi chạy, gửi toàn bộ stack trace để sửa.
- Không có trang quản lý món ăn (chỉ loại món, combo, tài khoản, đơn); món ăn lấy từ dữ liệu mẫu.
- Không dùng CSRF token, không có Spring Security đầy đủ: phù hợp để học kiểm thử, không dùng cho sản phẩm thật.
- Dữ liệu mất khi tắt app (H2 in-memory).
