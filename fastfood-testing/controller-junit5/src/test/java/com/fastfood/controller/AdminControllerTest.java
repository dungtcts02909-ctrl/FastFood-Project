package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
// Import TỪNG lớp (không dùng .*): org.junit.jupiter.api.* cũng có annotation tên "Order",
// nếu dùng .* cho cả hai package, Java báo "The type Order is ambiguous".
import com.fastfood.model.Models.Category;
import com.fastfood.model.Models.Order;
import com.fastfood.model.Models.OrderItem;
import com.fastfood.model.Models.OrderStatus;
import com.fastfood.model.Models.Role;
import com.fastfood.model.Models.User;
import com.fastfood.service.CategoryService;
import com.fastfood.service.OrderService;
import com.fastfood.service.UserService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Unit Test cho AdminController: người dùng, loại món, trạng thái đơn (TC_037-051). */
@ExtendWith(MockitoExtension.class)
@DisplayName("AdminController - Quản trị")
class AdminControllerTest {

    @Mock
    private UserService userService;
    @Mock
    private CategoryService categoryService;
    @Mock
    private OrderService orderService;
    private AdminController controller;

    @BeforeEach
    void setUp() {
        controller = new AdminController(userService, categoryService, orderService);
    }

    @AfterEach
    void tearDown() {
        verifyNoMoreInteractions(userService, categoryService, orderService);
    }

    // ====================== NGƯỜI DÙNG ======================

    /** TC_037: Xóa tài khoản test (không phải Admin đang dùng). */
    @Test
    @Tag("regression")
    @DisplayName("TC_037 - Xóa tài khoản test -> 200 và gọi delete")
    void deleteUser_other_success() {
        when(userService.findById(5L)).thenReturn(
                Optional.of(new User(5, "t@mail.com", "x", "Test", null, Role.CUSTOMER)));

        ApiResponse<Void> res = controller.deleteUser(1L, 5L);

        assertEquals(200, res.status());
        verify(userService).delete(5L);
    }

    /** TC_038: Không được xóa chính Admin đang đăng nhập. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_038 - Admin tự xóa mình -> 400, KHÔNG gọi delete")
    void deleteUser_self_blocked() {
        ApiResponse<Void> res = controller.deleteUser(1L, 1L);

        assertEquals(400, res.status());
        verify(userService, never()).delete(anyLong());
    }

    // ====================== LOẠI MÓN ======================

    /** TC_039: Thêm loại món. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_039 - Thêm loại món hợp lệ -> 201 (tên được trim)")
    void addCategory_valid_created() {
        when(categoryService.existsByName("Burger")).thenReturn(false);
        when(categoryService.save(any(Category.class))).thenReturn(new Category(1, "Burger"));

        ApiResponse<Category> res = controller.addCategory("  Burger  ");

        assertEquals(201, res.status());
        assertEquals("Burger", res.data().name());
    }

    /** TC_039 (âm): trống hoặc trùng. */
    @Test
    @Tag("regression")
    @DisplayName("TC_039b - Thêm loại món rỗng -> 400; trùng tên -> 409")
    void addCategory_blankOrDuplicate_rejected() {
        when(categoryService.existsByName("Burger")).thenReturn(true);

        assertAll(
                () -> assertEquals(400, controller.addCategory("  ").status()),
                () -> assertEquals(409, controller.addCategory("Burger").status()));
        verify(categoryService, never()).save(any());
    }

    /** TC_040: Cập nhật loại món. */
    @Test
    @Tag("regression")
    @DisplayName("TC_040 - Cập nhật tên loại món")
    void updateCategory_valid() {
        when(categoryService.findById(1L)).thenReturn(Optional.of(new Category(1, "Burger")));
        when(categoryService.save(new Category(1, "Burger bò"))).thenReturn(new Category(1, "Burger bò"));

        ApiResponse<Category> res = controller.updateCategory(1L, "Burger bò");

        assertEquals("Burger bò", res.data().name());
    }

    /** TC_041: Xóa loại món. */
    @Test
    @Tag("regression")
    @DisplayName("TC_041 - Xóa loại món -> 200; không tồn tại -> 404")
    void deleteCategory() {
        when(categoryService.findById(1L)).thenReturn(Optional.of(new Category(1, "Burger")));
        when(categoryService.findById(2L)).thenReturn(Optional.empty());

        assertAll(
                () -> assertEquals(200, controller.deleteCategory(1L).status()),
                () -> assertEquals(404, controller.deleteCategory(2L).status()));
        verify(categoryService).delete(1L);
        verify(categoryService, never()).delete(2L);
    }

    /** TC_042: Danh sách loại món. */
    @Test
    @Tag("regression")
    @DisplayName("TC_042 - Danh sách loại món")
    void listCategories() {
        when(categoryService.findAll()).thenReturn(List.of(new Category(1, "Burger"), new Category(2, "Pizza")));

        assertEquals(2, controller.listCategories().data().size());
    }

    // ====================== TRẠNG THÁI ĐƠN ======================

    private Order orderWith(OrderStatus s) {
        return new Order(100, 1, List.of(new OrderItem(1, 1, 45000)), s);
    }

    /** TC_048-050: Chuyển trạng thái hợp lệ. @CsvSource: trạng thái hiện tại -> trạng thái mới. */
    @ParameterizedTest(name = "TC_048-050 - {0} -> {1} hợp lệ")
    @CsvSource({"NOT_DELIVERED, DELIVERING", "DELIVERING, DELIVERED"})
    @Tag("smoke")
    void updateOrderStatus_validTransition(OrderStatus from, OrderStatus to) {
        when(orderService.findById(100L)).thenReturn(Optional.of(orderWith(from)));
        when(orderService.updateStatus(100L, to)).thenReturn(orderWith(to));

        ApiResponse<Order> res = controller.updateOrderStatus(100L, to);

        assertEquals(200, res.status());
        assertEquals(to, res.data().status());
    }

    /** TC_051: Chuyển trạng thái không hợp lệ -> 400, không cập nhật. */
    @ParameterizedTest(name = "TC_051 - {0} -> {1} bị từ chối")
    @CsvSource({"NOT_DELIVERED, DELIVERED", "DELIVERED, DELIVERING", "DELIVERED, NOT_DELIVERED", "DELIVERING, NOT_DELIVERED"})
    @Tag("regression")
    void updateOrderStatus_invalidTransition(OrderStatus from, OrderStatus to) {
        when(orderService.findById(100L)).thenReturn(Optional.of(orderWith(from)));

        ApiResponse<Order> res = controller.updateOrderStatus(100L, to);

        assertEquals(400, res.status());
        verify(orderService, never()).updateStatus(anyLong(), any());
    }

    /** Đơn không tồn tại -> 404. */
    @Test
    @Tag("regression")
    @DisplayName("TC_051b - Cập nhật trạng thái đơn không tồn tại -> 404")
    void updateOrderStatus_missingOrder() {
        when(orderService.findById(999L)).thenReturn(Optional.empty());

        assertEquals(404, controller.updateOrderStatus(999L, OrderStatus.DELIVERING).status());
    }
}
