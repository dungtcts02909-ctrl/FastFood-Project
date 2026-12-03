package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Role;
import com.fastfood.model.Models.User;
import com.fastfood.service.UserService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit Test cho CustomerController: cập nhật hồ sơ (TC_020, TC_021, TC_033). */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerController - Cập nhật hồ sơ")
class CustomerControllerTest {

    @Mock
    private UserService userService;
    private CustomerController controller;
    private User existing;

    @BeforeEach
    void setUp() {
        controller = new CustomerController(userService);
        existing = new User(7, "cus@mail.com", "Abcd1234", "Ten cu", "0900000000", Role.CUSTOMER);
    }

    @AfterEach
    void tearDown() {
        verifyNoMoreInteractions(userService);
    }

    /** TC_020: Cập nhật hợp lệ; email/mật khẩu/role KHÔNG bị thay đổi. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_020 - Cập nhật hồ sơ hợp lệ -> lưu tên + SĐT, giữ nguyên email/role")
    void updateProfile_valid_saved() {
        when(userService.findById(7L)).thenReturn(Optional.of(existing));
        when(userService.update(any(User.class))).thenAnswer(inv -> inv.getArgument(0)); // trả về chính đối tượng được lưu

        ApiResponse<User> res = controller.updateProfile(7L, "Ten moi", "0912345678");

        assertEquals(200, res.status());
        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userService).update(captor.capture());
        User saved = captor.getValue();
        assertAll(
                () -> assertEquals("Ten moi", saved.fullName()),
                () -> assertEquals("0912345678", saved.phone()),
                () -> assertEquals("cus@mail.com", saved.email()),
                () -> assertEquals(Role.CUSTOMER, saved.role()));
    }

    /** TC_021: Dữ liệu sai định dạng -> 400, không lưu. @CsvSource: mỗi dòng là 1 bộ dữ liệu (tên, SĐT). */
    @ParameterizedTest(name = "TC_021 - tên=''{0}'', SĐT=''{1}'' -> 400")
    @CsvSource(value = {
            "Ten moi, 123",              // SĐT quá ngắn
            "Ten moi, abcdefghij",       // SĐT không phải số
            "Ten moi, 1912345678",       // không bắt đầu bằng 0
            "'', 0912345678"             // tên rỗng
    })
    @Tag("regression")
    void updateProfile_invalid_rejected(String name, String phone) {
        ApiResponse<User> res = controller.updateProfile(7L, name, phone);

        assertEquals(400, res.status());
        verifyNoInteractions(userService);   // dữ liệu sai thì không được lưu
    }

    /** Người dùng không tồn tại -> 404. */
    @Test
    @Tag("regression")
    @DisplayName("TC_033b - Cập nhật user không tồn tại -> 404")
    void updateProfile_unknownUser_notFound() {
        when(userService.findById(99L)).thenReturn(Optional.empty());

        assertEquals(404, controller.updateProfile(99L, "Ten", "0912345678").status());
        verify(userService, never()).update(any());
    }
}
