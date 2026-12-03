# HƯỚNG DẪN & MINH CHỨNG Y6 – Kiểm thử nâng cao (Java)
Dự án: Website bán thức ăn nhanh – FPT Polytechnic – IDE Eclipse

---

## 0. Tình trạng kiểm chứng (đọc trước)

| Hạng mục | Đã kiểm chứng? |
|---|---|
| Code Controller (`controller-junit5/src/main`) | Biên dịch được bằng `javac` (Java 17) và đã chạy thử các quy tắc validate (email, mật khẩu) |
| Các class JUnit test | **Chưa chạy** (môi trường tạo code bị chặn Maven Central). Hãy chạy trên Eclipse và chụp ảnh kết quả làm minh chứng |
| Trang demo `demo-site/` | Đã chạy thử bằng Chrome headless: Đăng ký, Đăng nhập, CRUD loại món đều đúng, thông báo khớp với assert trong test |
| Selenium/TestNG tests | **Chưa chạy** bằng Selenium (cùng lý do). Locator đã đối chiếu với trang demo |
| `maven.yml` | Đã kiểm tra cú pháp YAML; chưa chạy trên GitHub |

Hai điểm cần bạn tự đối chiếu:
1. **Controller trong `controller-junit5/src/main` là bản mô phỏng**, viết theo các Test Case của bạn (vì tôi không có mã nguồn website thật). Nếu nhóm bạn đã có Controller thật (Spring/Servlet), giữ nguyên cấu trúc test (Mock Service → gọi Controller → assert), chỉ đổi tên lớp/phương thức. Quy tắc nghiệp vụ giả định (mật khẩu ≥ 8 ký tự có chữ + số, SĐT 10 số bắt đầu bằng 0, thứ tự trạng thái đơn Chưa giao → Đang giao → Đã giao) cần sửa theo đặc tả thật.
2. **Selenium mặc định chạy trên trang demo** để chạy được ngay. Muốn test website thật: sửa `config.properties` (baseUrl, đường dẫn trang) và các `By` locator trong 3 Page Class (mục 5).

---

## 1. Cấu trúc dự án

```
fastfood-testing/
├── pom.xml                         <- POM cha (gom 2 module)
├── .github/workflows/maven.yml     <- CI/CD (mục 7)
├── controller-junit5/              <- Y: Unit Test Controller (JUnit 5 + Mockito)
│   └── src/main/java/com/fastfood/{model,service,controller}
│   └── src/test/java/com/fastfood/controller/*Test.java
└── selenium-testng/                <- Y: UI Automation (Selenium + TestNG + POM)
    ├── testng.xml                  <- chạy trong Eclipse
    └── src/test
        ├── java/com/fastfood/{base,pages,tests,utils}
        └── resources/{config.properties, demo-site/}
```

### Ánh xạ Test Case (file Excel) → test tự động

| Test Case | Nơi tự động hóa |
|---|---|
| TC_001–005 Đăng ký | `AuthControllerTest` + `RegisterTest` (Selenium) |
| TC_006, 008, 010–015 Xem/tìm món | `ProductControllerTest` |
| TC_016–018 Đăng nhập Customer; TC_031–032 Admin | `AuthControllerTest` + `LoginTest` |
| TC_020–021 (và TC_033) Cập nhật hồ sơ | `CustomerControllerTest` |
| TC_022–024, 027–030 Đặt món, lịch sử, phân quyền xem đơn | `OrderControllerTest` |
| TC_037–038 Xóa người dùng / không xóa Admin đang dùng | `AdminControllerTest` |
| TC_039–042 CRUD loại món | `AdminControllerTest` + `CategoryCrudTest` (Selenium) |
| TC_048–051 Trạng thái đơn | `AdminControllerTest` |
| **Chưa tự động hóa** | TC_007, 009, 043–047 (combo, cùng mẫu với loại món), TC_034–036 (danh sách/thêm/sửa người dùng), TC_019 (Google OAuth – `@Disabled`), TC_025–026 (thanh toán sandbox cần môi trường thật) |

Mỗi test method ghi mã TC trong `@DisplayName`/`description` để truy vết ngược về file Excel. **Chỉ cập nhật cột Status/Actual Result trong Excel sau khi đã chạy thật.**

---

## 2. Cấu hình JUnit 5 trong Eclipse

Yêu cầu: Eclipse 2022+ và JDK 17+ (Window → Preferences → Java → Installed JREs, chọn JDK 17).

### Cách A – Maven Project (khuyến nghị, tự tải thư viện)

1. **File → Import → Maven → Existing Maven Projects** → chọn thư mục `fastfood-testing` → Finish (Eclipse nhận 3 project: cha + 2 module).
2. Mở `controller-junit5/pom.xml`, kiểm tra 2 dependency (đã có sẵn):
   ```xml
   <dependency>
     <groupId>org.junit.jupiter</groupId><artifactId>junit-jupiter</artifactId>
     <version>5.11.4</version><scope>test</scope>
   </dependency>
   <dependency>
     <groupId>org.mockito</groupId><artifactId>mockito-junit-jupiter</artifactId>
     <version>5.14.2</version><scope>test</scope>
   </dependency>
   ```
   `junit-jupiter` là gói tổng hợp: gồm API (`@Test`...), `junit-jupiter-params` (`@ParameterizedTest`) và engine.
3. Chuột phải project → **Maven → Update Project…** (Alt+F5) → tick *Force Update of Snapshots/Releases* → OK.
4. Chạy: chuột phải `controller-junit5` (hoặc 1 class test) → **Run As → JUnit Test**. Kết quả hiện ở tab *JUnit* (thanh xanh = đạt).
5. Chạy theo nhóm: **Run → Run Configurations → JUnit → Test** → *Include tags* nhập `smoke`.
6. Chạy bằng Maven: chuột phải → **Run As → Maven build…** → Goals: `test`.

### Cách B – Java Project thông thường (không Maven)

1. **File → New → Java Project**, tạo thư mục `src`, copy code vào.
2. Chuột phải project → **Build Path → Add Libraries… → JUnit → Next → JUnit 5 → Finish**.
3. JUnit 5 trong Eclipse chỉ có sẵn API/engine. `Mockito` phải thêm thủ công: tải 5 file `.jar` từ Maven Central (`mockito-core`, `mockito-junit-jupiter`, `byte-buddy`, `byte-buddy-agent`, `objenesis`) → chuột phải project → **Build Path → Configure Build Path → Libraries → Classpath → Add External JARs…**.
4. Chạy: **Run As → JUnit Test**.
5. Nếu thấy lỗi *"JUnit 5 not found"*: đảm bảo thư mục chứa test đã được đặt là *Source Folder* (chuột phải → Build Path → Use as Source Folder).

> Nếu đã có Java Project, có thể chuyển nhanh sang Maven: chuột phải project → **Configure → Convert to Maven Project**, rồi dán dependency ở trên vào `pom.xml`.

### Giải thích các annotation JUnit trong code (dùng cho báo cáo)

| Annotation | Ý nghĩa | Ví dụ trong code |
|---|---|---|
| `@Test` | Đánh dấu một phương thức là test case | `register_validData_createsAccount()` |
| `@BeforeEach` | Chạy trước **mỗi** test: khởi tạo controller mới, các test độc lập nhau | `setUp()` |
| `@AfterEach` | Chạy sau **mỗi** test: dọn dẹp / `verifyNoMoreInteractions` | `tearDown()` |
| `@BeforeAll` / `@AfterAll` | Chạy 1 lần trước / sau cả lớp (phải `static`) | `beforeAll()`, `afterAll()` |
| `@DisplayName` | Tên dễ đọc kèm mã TC | `"TC_030 - Xem đơn của tài khoản khác -> 403"` |
| `@Tag("smoke")` | Gắn nhóm để lọc khi chạy | `-Dgroups=smoke` |
| `@ParameterizedTest` + `@ValueSource/@CsvSource` | Chạy 1 test với nhiều bộ dữ liệu | TC_003, TC_005, TC_051 |
| `@Disabled` | Bỏ qua test, ghi lý do | TC_019 |
| `@ExtendWith(MockitoExtension.class)` + `@Mock` | Tạo Service giả để test Controller độc lập, không cần DB | tất cả class test |

Các Assertions dùng: `assertEquals`, `assertTrue/False`, `assertNull/NotNull`, `assertSame`, `assertAll` (gom nhiều kiểm tra), `assertThrows` (kiểm tra ngoại lệ). Mockito: `when(...).thenReturn(...)`, `verify(...)`, `never()`, `verifyNoInteractions`, `ArgumentCaptor`.

---

## 3. Cấu hình Selenium WebDriver + TestNG trong Eclipse

### Cách A – Maven (khuyến nghị)

`selenium-testng/pom.xml` đã có sẵn:
```xml
<dependency><groupId>org.seleniumhq.selenium</groupId><artifactId>selenium-java</artifactId><version>4.27.0</version></dependency>
<dependency><groupId>org.testng</groupId><artifactId>testng</artifactId><version>7.10.2</version><scope>test</scope></dependency>
```
Selenium 4.6+ có **Selenium Manager**: tự tải đúng `chromedriver` cho bản Chrome đang cài → **không cần** tải driver thủ công hay thêm WebDriverManager. Chỉ cần máy đã cài Google Chrome và có Internet lần đầu.

Cài plugin TestNG cho Eclipse: **Help → Eclipse Marketplace → tìm "TestNG for Eclipse" → Install → Restart**. Sau đó chuột phải class/`testng.xml` sẽ có **Run As → TestNG Test / TestNG Suite**.

### Cách B – Java Project thường

1. Tải **Selenium Java** (zip) từ selenium.dev/downloads → giải nén → **Build Path → Add External JARs** chọn `selenium-java-*.jar` và **toàn bộ** jar trong thư mục `lib/`.
2. **Build Path → Add Libraries → TestNG** (có sau khi cài plugin).
3. Copy `src/test/resources/config.properties` và thư mục `demo-site` vào source folder (cùng cấp với package) để chương trình tìm thấy.

### Chạy test

- Eclipse: chuột phải `testng.xml` → **Run As → TestNG Suite** (hoặc một class → **Run As → TestNG Test**). Báo cáo ở `test-output/index.html` (F5 refresh project).
- Maven: `mvn test -pl selenium-testng` hoặc thêm `-Dgroups=smoke -Dheadless=true`.
- Test website thật: `mvn test -pl selenium-testng -DbaseUrl=http://localhost:8080/`.

### Vai trò từng class (Page Object Model)

| Class | Vai trò |
|---|---|
| `BaseTest` | `@BeforeClass` mở `ChromeDriver` (options, headless), `@AfterMethod` chụp ảnh khi test fail, `@AfterClass` `driver.quit()` |
| `BasePage` | Các thao tác dùng chung đều có **chờ** (`WebDriverWait`): `click`, `type`, `getText`, `acceptAlert` |
| `RegisterPage`, `LoginPage`, `CategoryPage` | Chứa **locator** + **action method** (không chứa assert) |
| `RegisterTest`, `LoginTest`, `CategoryCrudTest` | Chứa kịch bản và **assert** (`@Test`, `groups`, `@DataProvider`, `dependsOnMethods`) |
| `ConfigReader` | Đọc `config.properties`, cho phép ghi đè bằng `-D` |

---

## 4. Chạy toàn bộ bằng Maven

```
mvn test                                   # tất cả
mvn test -Dgroups=smoke                    # chỉ nhóm smoke (cả JUnit @Tag và TestNG groups)
mvn test -pl controller-junit5             # chỉ module JUnit
mvn test -pl selenium-testng -Dheadless=true
```
Báo cáo: `*/target/surefire-reports/` (JUnit: file XML/TXT; TestNG: `index.html`, `emailable-report.html`). Ảnh lỗi Selenium: `selenium-testng/target/screenshots/`.

---

## 5. Chuyển sang test website thật

1. `config.properties`: đặt `baseUrl=http://.../` (có dấu `/` cuối); sửa `registerPath`, `loginPath`, `categoryPath` (ví dụ `register`, `login`, `admin/categories`); sửa tài khoản test.
2. Mở trang thật → F12 → chuột phải phần tử → *Copy → Copy selector/XPath* → thay vào các hằng số `By` ở đầu `RegisterPage`, `LoginPage`, `CategoryPage`. Ưu tiên theo thứ tự: `id` → `name` → `cssSelector` → `xpath`.
3. Sửa chuỗi thông báo kỳ vọng trong các `Assert` (ví dụ `"thành công"`, `"Email không hợp lệ"`) cho khớp thông báo thật của website.
4. Nếu website dùng modal xóa thay vì `confirm()` của trình duyệt, đổi `acceptAlert()` trong `CategoryPage.deleteCategory` thành `click(By...)` nút xác nhận trên modal.

---

## 6. Xử lý lỗi thường gặp khi chạy Selenium

| Lỗi | Nguyên nhân gốc | Cách khắc phục (đã áp dụng trong code) |
|---|---|---|
| `NoSuchElementException` | Tìm phần tử khi trang chưa tải xong, hoặc locator sai | Dùng `WebDriverWait` + `visibilityOfElementLocated` (`BasePage.waitVisible`); kiểm tra lại locator trong F12 |
| `ElementNotInteractableException` (tên cũ `ElementNotVisibleException`) | Phần tử có trong DOM nhưng đang ẩn / chưa hiện / bị `disabled` | Chờ `elementToBeClickable` trước khi click; cuộn tới phần tử nếu cần |
| `ElementClickInterceptedException` | Có popup/overlay/header cố định che phần tử | `BasePage.click` bắt lỗi rồi click bằng JavaScript; tốt hơn là chờ overlay biến mất (`invisibilityOfElementLocated`) |
| `StaleElementReferenceException` | DOM render lại sau khi bạn lấy `WebElement` | **Không lưu** `WebElement` làm biến; lưu `By` và tìm lại mỗi lần (code POM đã làm vậy) |
| `TimeoutException` | Quá thời gian chờ: điều kiện không bao giờ đúng | Kiểm tra điều kiện chờ có đúng không; tăng `explicitWaitSeconds`; xem ảnh trong `target/screenshots` |
| `UnhandledAlertException` | Có hộp thoại `alert/confirm` chưa xử lý | `alertIsPresent()` rồi `accept()` (`BasePage.acceptAlert`) |
| `SessionNotCreatedException` / `This version of ChromeDriver only supports Chrome version X` | Chrome và chromedriver lệch phiên bản | Dùng Selenium ≥ 4.6 (tự khớp); cập nhật Chrome; xóa cache `~/.cache/selenium` |
| `WebDriverException: ... 403 / remote-allow-origins` | Chrome mới chặn kết nối WebSocket | Đã thêm `--remote-allow-origins=*` |
| `NullPointerException` ở `driver` khi chạy theo nhóm | `@BeforeClass` bị bỏ qua vì không thuộc nhóm | Đã dùng `alwaysRun = true` trên các hook `@BeforeClass/@AfterClass/@BeforeMethod/@AfterMethod` |
| Chạy trên CI báo `DevToolsActivePort file doesn't exist` | Chrome trong container thiếu quyền/bộ nhớ chia sẻ | Đã thêm `--headless=new`, `--no-sandbox`, `--disable-dev-shm-usage` |
| Thông báo cũ còn hiển thị nên assert đọc nhầm | Test đọc text ngay khi thông báo *cũ* còn trên trang | Mở lại trang trước mỗi test (`@BeforeMethod`), hoặc chờ nội dung đổi (`textToBePresentInElementLocated`) |

**Nguyên tắc vàng:** dùng **explicit wait** (`WebDriverWait`), tránh `Thread.sleep()`, và **không trộn** `implicitlyWait` với explicit wait (thời gian chờ cộng dồn khó đoán).

---

## 7. GitHub Actions – `.github/workflows/maven.yml` (giải thích)

File đã có chú thích từng dòng. Tóm tắt để đưa vào báo cáo:

| Dòng / khối | Giải thích |
|---|---|
| `name: Java CI - Automation Tests` | Tên workflow hiển thị ở tab **Actions** |
| `on: push / pull_request: branches: [main, master]` | Tự chạy khi push hoặc mở/cập nhật Pull Request nhắm vào `main`/`master` |
| `workflow_dispatch` + `inputs.test_group` | Cho phép bấm *Run workflow* thủ công và chọn nhóm `smoke` / `regression` / `all` |
| `runs-on: ubuntu-latest` | Máy ảo Ubuntu của GitHub (có sẵn Google Chrome) |
| `timeout-minutes: 20` | Tự hủy job nếu treo quá 20 phút, tránh tốn tài nguyên |
| `env.TEST_GROUP: ${{ github.event.inputs.test_group \|\| 'smoke' }}` | Lấy nhóm từ ô nhập khi chạy tay; push/PR không có ô nhập nên mặc định `smoke` |
| `actions/checkout@v4` | Tải mã nguồn repo vào máy ảo |
| `actions/setup-java@v4` (`17`, `temurin`, `cache: maven`) | Cài JDK 17; cache thư mục `~/.m2` để các lần sau nhanh hơn |
| Bước *Prepare group filter* | Nếu `all` → không lọc; ngược lại tạo `-Dgroups=<nhóm>` rồi lưu vào `$GITHUB_ENV` cho các bước sau |
| `mvn -B -pl controller-junit5 test $GROUP_ARG` | Chạy JUnit 5. `-B` = batch mode (log gọn), `-pl` = chỉ chạy module chỉ định. `-Dgroups` lọc theo `@Tag` |
| `mvn -B -pl selenium-testng test $GROUP_ARG -Dheadless=true` | Chạy Selenium; `headless=true` vì máy ảo không có màn hình. `-Dgroups` lọc theo TestNG groups |
| `actions/upload-artifact@v4` + `if: always()` | Đóng gói và tải báo cáo lên **Artifacts**, **kể cả khi test fail** |
| `path:` (3 thư mục) | Báo cáo JUnit, báo cáo TestNG (`index.html`, `emailable-report.html`), ảnh chụp lỗi |
| `if-no-files-found: warn`, `retention-days: 14` | Thiếu file chỉ cảnh báo; Artifact tự xóa sau 14 ngày |

**Cách dùng:** tạo repo GitHub → đẩy toàn bộ thư mục `fastfood-testing` lên (file workflow phải nằm đúng `.github/workflows/`) → mở tab **Actions** để xem chạy → vào lần chạy → mục **Artifacts** ở cuối trang → tải `test-reports-<số>.zip` → mở `index.html`. Chụp ảnh các màn hình này làm minh chứng.

Lưu ý: workflow mặc định chạy Selenium trên **trang demo** (không cần mạng). Test website thật trên CI chỉ làm được nếu website truy cập được từ Internet (không phải `localhost` của máy bạn); khi đó thêm secret `BASE_URL` và `-DbaseUrl=${{ secrets.BASE_URL }}`. Workflow dùng báo cáo mặc định của TestNG/Surefire; chưa tích hợp Extent Report (cần thêm thư viện `extentreports` và listener).

---

## 8. Debug (Y6): bạn chưa dán stack trace

Prompt gốc của bạn còn nguyên chỗ trống `[DÁN STACK TRACE HOẶC ĐOẠN CODE LỖI VÀO ĐÂY]` nên chưa có lỗi cụ thể để phân tích. Mục 6 là các lỗi hay gặp nhất. Khi gặp lỗi thật, hãy gửi lại prompt này (đã điền):

```
Tôi đang gặp lỗi khi chạy test trên Eclipse (Java, [JUnit 5 | Selenium + TestNG]).
Stack trace đầy đủ:
<dán toàn bộ từ dòng "java.lang..." / "org.openqa..." đến hết, kể cả "Caused by:">
Đoạn code liên quan (test method + Page Class tương ứng):
<dán code>
Bối cảnh: phiên bản Eclipse/JDK/Chrome, chạy bằng Run As nào, lỗi có xảy ra mọi lần không.
Hãy: 1) phân tích nguyên nhân gốc; 2) đưa code đã sửa + giải thích ngắn; 3) đề xuất cải tiến.
```

Khuôn ghi minh chứng giai đoạn Debug (mỗi lỗi một bảng): **Lỗi gặp** (ảnh chụp console) → **Nguyên nhân gốc** → **Code trước khi sửa** → **Code sau khi sửa** → **Kết quả chạy lại** (ảnh chụp) → **Cải tiến thêm**.

---

## 9. Prompt gốc lưu minh chứng + giải thích ngắn

> Lưu ý trung thực: Prompt 1 và Prompt 4 trong bản gốc còn nguyên placeholder `[DÁN ...]`. Phần Test Plan/Test Case thực tế được cung cấp qua hai file đính kèm (`TestPlan_Website_Ban_ThucAnNhanh.docx`, `TestCase_Website_Ban_ThucAnNhanh.xlsx`) và được dùng thay cho placeholder.

### Prompt 1 – JUnit 5 + Unit Test Controller

```
Tôi đang làm Assignment môn Kiểm thử nâng cao (Java) tại FPT Polytechnic. Tôi sử dụng IDE Eclipse.
Dưới đây là Test Plan và Test Case mà tôi đã chuẩn bị:
[DÁN TEST CASE / TEST PLAN CỦA BẠN VÀO ĐÂY]

Yêu cầu bạn giúp tôi:
1. Hướng dẫn các bước cấu hình thư viện JUnit (JUnit 5) vào một Java Project thông thường hoặc Maven Project trong Eclipse.
2. Viết các Unit Test script bằng JUnit dựa trên các Test Case đã cung cấp (tập trung vào các phương thức trong Controller).
3. Đảm bảo code rõ ràng, có chú thích (comment) giải thích từng test method (như @Test, @BeforeEach, @AfterEach, @Assertions).
4. Cung cấp cả nội dung Prompt gốc và phần giải thích ngắn gọn để tôi lưu lại làm minh chứng báo cáo (Y6).
```
**Giải thích:** Prompt nêu rõ môi trường (Eclipse, JUnit 5), nguồn yêu cầu (Test Case), phạm vi (Controller) và định dạng đầu ra (có comment, có minh chứng). AI trả về: hướng dẫn cấu hình (mục 2), 5 class test (`AuthControllerTest`, `ProductControllerTest`, `CustomerControllerTest`, `OrderControllerTest`, `AdminControllerTest`) dùng Mockito để cô lập Controller khỏi DB, mỗi test gắn mã TC. Cần làm thêm: đối chiếu với Controller thật của nhóm, chạy test và chụp kết quả.

### Prompt 2 – Selenium WebDriver + TestNG + POM

```
Tôi cần viết automation test bằng Selenium WebDriver cho dự án Java trên Eclipse.
Chức năng cần kiểm thử gồm: Đăng ký (Register), Đăng nhập (Login), và các thao tác CRUD (Create, Read, Update, Delete) trên giao diện web tự chọn.

Yêu cầu bạn hỗ trợ:
1. Hướng dẫn cách add Selenium WebDriver và TestNG vào project trong Eclipse (hoặc qua Maven pom.xml).
2. Áp dụng mô hình thiết kế Page Object Model (POM):
   - Tạo Base class cấu hình Driver (ChromeDriver).
   - Tạo các Page Class cho từng giao diện (LoginPage, RegisterPage, CRUDPage) chứa các WebElement và Action methods.
   - Tạo Test Class (sử dụng TestNG @Test, @BeforeClass, @AfterClass) để chạy các kịch bản kiểm thử.
3. Cung cấp mã nguồn Java chi tiết, dễ hiểu, phù hợp để chạy trực tiếp trên Eclipse.
4. Ghi chú rõ các bước xử lý lỗi thường gặp khi chạy Selenium (như WebDriverWait, ElementNotVisibleException).
```
**Giải thích:** "Giao diện web tự chọn" được chọn là chính chức năng Đăng ký / Đăng nhập / CRUD Loại món của website bán thức ăn nhanh (khớp TC_001–005, 016–018, 031, 039–042). Kết quả: `BaseTest`, `BasePage`, 3 Page Class (`RegisterPage`, `LoginPage`, `CategoryPage` đóng vai CRUDPage), 3 Test Class, kèm trang demo chạy được ngay. Lỗi thường gặp ở mục 6.

### Prompt 3 – GitHub Actions

```
Tôi cần cấu hình GitHub Actions workflow cho dự án Java (Maven) kiểm thử tự động của tôi.
Yêu cầu của workflow:
1. Tự động chạy test (JUnit/TestNG) mỗi khi có lệnh Push hoặc Pull Request lên nhánh main/master.
2. Hỗ trợ chạy theo group test (ví dụ: nhóm smoke test).
3. Tự động đóng gói và Upload Test Report (TestNG Report hoặc Extent Report) lên GitHub Actions Artifacts sau khi build xong.

Hãy sinh ra file cấu hình `.github/workflows/maven.yml` hoàn chỉnh và giải thích chi tiết từng dòng lệnh để tôi đưa vào báo cáo minh chứng (Y6).
```
**Giải thích:** Ba yêu cầu tương ứng ba phần của file: trigger `push`/`pull_request` (+ chạy tay), lọc nhóm bằng `-Dgroups` (dùng chung cho JUnit `@Tag` và TestNG `groups`), và `upload-artifact` với `if: always()`. Giải thích từng dòng ở mục 7.

### Prompt 4 – Debug

```
Tôi đang gặp lỗi khi chạy code test trên Eclipse. Dưới đây là thông báo lỗi (stack trace) hoặc đoạn code đang bị lỗi của tôi:
[DÁN STACK TRACE HOẶC ĐOẠN CODE LỖI VÀO ĐÂY]

Hãy giúp tôi:
1. Phân tích nguyên nhân gốc rễ của lỗi.
2. Cung cấp đoạn code đã sửa kèm theo giải thích ngắn gọn cách khắc phục (để tôi làm minh chứng giai đoạn Debug theo yêu cầu Y6).
3. Đề xuất các cải tiến để tối ưu hóa đoạn code test này.
```
**Giải thích:** Chưa có lỗi thực tế nên chưa phân tích được lỗi cụ thể. Mục 6 và 8 chuẩn bị sẵn các lỗi phổ biến và khuôn minh chứng. Hãy dán lỗi thật bạn gặp khi chạy để được phân tích.

---

## 10. Website bán thức ăn nhanh tự làm (`fastfood-web`)

Thư mục `fastfood-web` (Spring Boot 3 + Thymeleaf + H2) là website có đủ chức năng Guest / Customer / Admin theo Test Case. Chi tiết chạy, tài khoản mẫu và bản đồ TC ↔ trang web nằm trong `fastfood-web/README.md`.

**Chạy web:** Import Maven project `fastfood-web` → chuột phải `FastFoodApplication.java` → Run As → Java Application → mở http://localhost:8080.

**Chạy Selenium trên web này:**
1. Chạy web trước (giữ cho nó đang chạy).
2. Mở `selenium-testng/src/test/resources/config.properties`, kéo xuống cuối file, bỏ dấu `#` ở 6 dòng cuối.
3. Chuột phải `testng.xml` → Run As → TestNG Suite.

**Lưu ý trung thực khi viết báo cáo:** web này do công cụ AI sinh ra theo Test Case để phục vụ thực hành. Hãy ghi rõ nguồn gốc nếu báo cáo yêu cầu, và đối chiếu lại với đặc tả/website của giảng viên nếu có. Web chưa được chạy thử trên Spring lúc tạo; nếu gặp lỗi khi chạy, đó là tư liệu tốt cho phần Debug (mục 8).

---

## 11. Cải tiến nên làm tiếp
- Thay bản Controller mô phỏng bằng Controller thật; bổ sung test cho combo, người dùng (TC_034–036, 043–047).
- Thêm `@Tag`/`groups` thống nhất: `smoke` (luồng chính), `regression` (đầy đủ).
- Tích hợp Extent Report hoặc Allure để có báo cáo đẹp hơn trên Artifacts.
- Tách dữ liệu test ra file CSV/Excel và dùng `@DataProvider` / `@CsvFileSource`.
- Thêm `retryAnalyzer` của TestNG cho test UI hay chập chờn (flaky), và job chạy theo lịch (`schedule`) cho bộ regression.
