package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Role;
import com.fastfood.model.Models.User;
import com.fastfood.service.UserService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Test cho AuthController: Đăng ký (TC_001-005) và Đăng nhập (TC_016-018, TC_031-032).
 *
 * @ExtendWith(MockitoExtension.class): bật Mockito cho JUnit 5, tự khởi tạo các biến @Mock
 *                                      và báo lỗi nếu có stub thừa (strict stubs).
 * @DisplayName: tên hiển thị trong cửa sổ JUnit của Eclipse / báo cáo - ghi kèm mã Test Case để truy vết.
 * @Tag: gắn nhãn nhóm test; chạy riêng nhóm bằng "mvn test -Dgroups=smoke".
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController - Đăng ký / Đăng nhập")
class AuthControllerTest {

    @Mock
    private UserService userService;      // Service giả: không cần DB thật

    private AuthController controller;    // Đối tượng cần kiểm thử (SUT - System Under Test)

    /** @BeforeAll: chạy 1 LẦN trước tất cả test trong lớp (bắt buộc static). Dùng cho khởi tạo tốn kém. */
    @BeforeAll
    static void beforeAll() {
        System.out.println(">>> Bắt đầu AuthControllerTest");
    }

    /** @BeforeEach: chạy TRƯỚC MỖI test -> mỗi test có controller mới, độc lập nhau. */
    @BeforeEach
    void setUp() {
        controller = new AuthController(userService);
    }

    /** @AfterEach: chạy SAU MỖI test -> kiểm tra không có lời gọi Service ngoài dự kiến. */
    @AfterEach
    void tearDown() {
        verifyNoMoreInteractions(userService);
    }

    /** @AfterAll: chạy 1 LẦN sau tất cả test (static). Dùng để dọn tài nguyên dùng chung. */
    @AfterAll
    static void afterAll() {
        System.out.println(">>> Kết thúc AuthControllerTest");
    }

    // ====================== ĐĂNG KÝ ======================

    /** TC_001: Dữ liệu hợp lệ -> tạo tài khoản. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_001 - Đăng ký hợp lệ -> 201 và lưu tài khoản")
    void register_validData_createsAccount() {
        // Arrange: email chưa tồn tại; create() trả về user đã có id
        when(userService.findByEmail("new@mail.com")).thenReturn(Optional.empty());
        when(userService.create(any(User.class)))
                .thenReturn(new User(1, "new@mail.com", "Abcd1234", "Nguyen Van A", null, Role.CUSTOMER));

        // Act
        ApiResponse<User> res = controller.register("new@mail.com", "Abcd1234", "Nguyen Van A");

        // Assert: assertAll kiểm tra nhiều điều kiện, báo cáo tất cả điều kiện sai (không dừng ở điều kiện đầu)
        assertAll("Đăng ký thành công",
                () -> assertEquals(201, res.status()),
                () -> assertTrue(res.isSuccess()),
                () -> assertEquals(1, res.data().id()),
                () -> assertEquals(Role.CUSTOMER, res.data().role()));

        // ArgumentCaptor: bắt đối số thực tế controller truyền cho Service để kiểm tra
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).create(captor.capture());
        assertEquals("new@mail.com", captor.getValue().email());
    }

    /** TC_002: Bỏ trống trường bắt buộc. @ParameterizedTest chạy lại cùng 1 test với nhiều dữ liệu. */
    @ParameterizedTest(name = "TC_002 - email=''{0}'' bị từ chối")
    @NullAndEmptySource                 // thử cả null và ""
    @ValueSource(strings = {"   "})     // và chuỗi toàn khoảng trắng
    @Tag("regression")
    void register_blankEmail_rejected(String blankEmail) {
        ApiResponse<User> res = controller.register(blankEmail, "Abcd1234", "Nguyen Van A");

        assertEquals(400, res.status());
        assertNull(res.data(), "Không được tạo tài khoản");
        verifyNoInteractions(userService);   // không được gọi xuống Service
    }

    /** TC_003: Email sai định dạng. */
    @ParameterizedTest(name = "TC_003 - email sai định dạng: {0}")
    @ValueSource(strings = {"abc", "abc@", "@mail.com", "abc@mail", "a b@mail.com"})
    @Tag("regression")
    void register_invalidEmailFormat_rejected(String badEmail) {
        ApiResponse<User> res = controller.register(badEmail, "Abcd1234", "Nguyen Van A");

        assertEquals(400, res.status());
        assertEquals("Email không hợp lệ", res.message());
        verifyNoInteractions(userService);
    }

    /** TC_004: Email đã tồn tại -> 409, không gọi create(). */
    @Test
    @Tag("regression")
    @DisplayName("TC_004 - Đăng ký email đã tồn tại -> 409, không tạo trùng")
    void register_duplicateEmail_conflict() {
        when(userService.findByEmail("dup@mail.com")).thenReturn(
                Optional.of(new User(5, "dup@mail.com", "x", "Old", null, Role.CUSTOMER)));

        ApiResponse<User> res = controller.register("dup@mail.com", "Abcd1234", "Nguyen Van B");

        assertEquals(409, res.status());
        verify(userService, never()).create(any());   // never(): khẳng định KHÔNG được gọi
    }

    /** TC_005: Mật khẩu yếu (ngắn / không có số / không có chữ). */
    @ParameterizedTest(name = "TC_005 - mật khẩu yếu: {0}")
    @ValueSource(strings = {"1234567", "abcdefgh", "12345678", "Ab1"})
    @Tag("regression")
    void register_weakPassword_rejected(String weak) {
        ApiResponse<User> res = controller.register("ok@mail.com", weak, "Nguyen Van A");

        assertEquals(400, res.status());
        assertTrue(res.message().contains("Mật khẩu"));
        verifyNoInteractions(userService);
    }

    // ====================== ĐĂNG NHẬP ======================

    /** TC_016: Đăng nhập thành công. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_016 - Đăng nhập đúng -> 200 và trả về user")
    void login_validCredentials_success() {
        User u = new User(2, "cus@mail.com", "Abcd1234", "Khach", null, Role.CUSTOMER);
        when(userService.findByEmail("cus@mail.com")).thenReturn(Optional.of(u));

        ApiResponse<User> res = controller.login("cus@mail.com", "Abcd1234");

        assertEquals(200, res.status());
        assertSame(u, res.data());      // assertSame: cùng một đối tượng
    }

    /** TC_017: Sai mật khẩu. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_017 - Sai mật khẩu -> 401")
    void login_wrongPassword_unauthorized() {
        when(userService.findByEmail("cus@mail.com")).thenReturn(
                Optional.of(new User(2, "cus@mail.com", "Abcd1234", "Khach", null, Role.CUSTOMER)));

        ApiResponse<User> res = controller.login("cus@mail.com", "SaiMatKhau1");

        assertEquals(401, res.status());
        assertNull(res.data());
    }

    /** TC_017 (biến thể): email không tồn tại -> cùng thông báo với sai mật khẩu (không lộ thông tin). */
    @Test
    @Tag("regression")
    @DisplayName("TC_017b - Email không tồn tại -> 401 cùng thông báo")
    void login_unknownEmail_unauthorized() {
        when(userService.findByEmail("none@mail.com")).thenReturn(Optional.empty());

        ApiResponse<User> res = controller.login("none@mail.com", "Abcd1234");

        assertEquals(401, res.status());
        assertEquals("Email hoặc mật khẩu không đúng", res.message());
    }

    /** TC_018: Bỏ trống trường. */
    @Test
    @Tag("regression")
    @DisplayName("TC_018 - Bỏ trống mật khẩu -> 400, không truy vấn DB")
    void login_blankPassword_badRequest() {
        ApiResponse<User> res = controller.login("cus@mail.com", "");

        assertEquals(400, res.status());
        verifyNoInteractions(userService);
    }

    /** TC_031: Admin hợp lệ. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_031 - Admin đăng nhập hợp lệ -> 200")
    void adminLogin_validAdmin_success() {
        when(userService.findByEmail("admin@mail.com")).thenReturn(
                Optional.of(new User(1, "admin@mail.com", "Admin@123", "Admin", null, Role.ADMIN)));

        assertEquals(200, controller.adminLogin("admin@mail.com", "Admin@123").status());
    }

    /** TC_032 (mở rộng): Customer cố đăng nhập vào trang Admin -> 403. */
    @Test
    @Tag("regression")
    @DisplayName("TC_032 - Customer đăng nhập trang Admin -> 403")
    void adminLogin_customerAccount_forbidden() {
        when(userService.findByEmail("cus@mail.com")).thenReturn(
                Optional.of(new User(2, "cus@mail.com", "Abcd1234", "Khach", null, Role.CUSTOMER)));

        assertEquals(403, controller.adminLogin("cus@mail.com", "Abcd1234").status());
    }

    /** assertThrows: kiểm tra ngoại lệ - Controller không được khởi tạo với Service null. */
    @Test
    @Tag("regression")
    @DisplayName("Khởi tạo với Service null -> NullPointerException")
    void constructor_nullService_throws() {
        assertThrows(NullPointerException.class, () -> new AuthController(null));
    }

    /** @Disabled: bỏ qua test; ghi rõ lý do. TC_019 (Google OAuth) cần môi trường thật nên không unit test được. */
    @Test
    @Disabled("TC_019 - Đăng nhập Google cần OAuth sandbox; kiểm thử thủ công / UI")
    void login_google_notUnitTestable() {
    }
}
