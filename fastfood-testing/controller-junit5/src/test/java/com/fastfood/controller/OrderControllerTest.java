package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Order;
import com.fastfood.model.Models.OrderItem;
import com.fastfood.model.Models.OrderStatus;
import com.fastfood.model.Models.Product;
import com.fastfood.service.OrderService;
import com.fastfood.service.ProductService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Unit Test cho OrderController: đặt món, tổng tiền, lịch sử, chi tiết, phân quyền (TC_022-024, 027-030). */
@ExtendWith(MockitoExtension.class)
@DisplayName("OrderController - Đặt món / Lịch sử đơn")
class OrderControllerTest {

    @Mock
    private OrderService orderService;
    @Mock
    private ProductService productService;
    private OrderController controller;

    private static final long USER_A = 1L;
    private static final long USER_B = 2L;

    @BeforeEach
    void setUp() {
        controller = new OrderController(orderService, productService);
    }

    @AfterEach
    void tearDown() {
        verifyNoMoreInteractions(orderService, productService);
    }

    /** TC_022: Đặt món còn khả dụng với số lượng hợp lệ. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_022 - Đặt món hợp lệ -> 201, đơn có đúng món, SL, giá")
    void placeOrder_valid_created() {
        Product burger = new Product(1, "Burger bò", 45000, 10, "");
        Order created = new Order(100, USER_A, List.of(new OrderItem(1, 2, 45000)), OrderStatus.NOT_DELIVERED);
        when(productService.findById(1L)).thenReturn(Optional.of(burger));
        when(orderService.create(USER_A, List.of(new OrderItem(1, 2, 45000)))).thenReturn(created);

        ApiResponse<Order> res = controller.placeOrder(USER_A, 1L, 2);

        assertEquals(201, res.status());
        assertEquals(90000, res.data().total(), 0.001);
        assertEquals(OrderStatus.NOT_DELIVERED, res.data().status());
    }

    /** TC_023: Số lượng 0 hoặc âm -> 400, không tạo đơn. */
    @ParameterizedTest(name = "TC_023 - số lượng {0} -> 400")
    @ValueSource(ints = {0, -1, -100})
    @Tag("regression")
    void placeOrder_invalidQuantity_rejected(int qty) {
        ApiResponse<Order> res = controller.placeOrder(USER_A, 1L, qty);

        assertEquals(400, res.status());
        verifyNoInteractions(orderService, productService);
    }

    /** Món không tồn tại / ngừng bán -> 404. */
    @Test
    @Tag("regression")
    @DisplayName("TC_022b - Đặt món không tồn tại -> 404")
    void placeOrder_unknownProduct_notFound() {
        when(productService.findById(404L)).thenReturn(Optional.empty());

        assertEquals(404, controller.placeOrder(USER_A, 404L, 1).status());
        verify(orderService, never()).create(anyLong(), any());
    }

    /** TC_024: Tổng tiền = Σ (số lượng x đơn giá). */
    @Test
    @Tag("regression")
    @DisplayName("TC_024 - Tính tổng tiền giỏ hàng nhiều dòng")
    void calculateTotal_multipleItems() {
        List<OrderItem> cart = List.of(new OrderItem(1, 2, 45000), new OrderItem(2, 1, 120000));

        ApiResponse<Double> res = controller.calculateTotal(cart);

        assertEquals(210000.0, res.data(), 0.001);
    }

    /** TC_024 (biên): giỏ trống / null. */
    @Test
    @Tag("regression")
    @DisplayName("TC_024b - Giỏ hàng trống -> 400")
    void calculateTotal_emptyCart_badRequest() {
        assertAll(
                () -> assertEquals(400, controller.calculateTotal(List.of()).status()),
                () -> assertEquals(400, controller.calculateTotal(null).status()));
    }

    /** TC_027: Lịch sử đơn của đúng tài khoản. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_027 - Xem lịch sử đơn hàng")
    void history_returnsUserOrders() {
        Order o = new Order(100, USER_A, List.of(new OrderItem(1, 1, 45000)), OrderStatus.DELIVERED);
        when(orderService.findByUser(USER_A)).thenReturn(List.of(o));

        ApiResponse<List<Order>> res = controller.history(USER_A);

        assertEquals(1, res.data().size());
        assertTrue(res.data().stream().allMatch(x -> x.userId() == USER_A));
    }

    /** TC_028/029: Chủ đơn xem chi tiết + trạng thái. */
    @Test
    @Tag("regression")
    @DisplayName("TC_028/029 - Chủ đơn xem chi tiết và trạng thái")
    void detail_owner_ok() {
        Order o = new Order(100, USER_A, List.of(new OrderItem(1, 1, 45000)), OrderStatus.DELIVERING);
        when(orderService.findById(100L)).thenReturn(Optional.of(o));

        ApiResponse<Order> res = controller.detail(USER_A, 100L);

        assertEquals(200, res.status());
        assertEquals(OrderStatus.DELIVERING, res.data().status());
    }

    /** TC_030: Tài khoản khác không được xem đơn -> 403 và không lộ dữ liệu. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_030 - Xem đơn của tài khoản khác -> 403, không có dữ liệu")
    void detail_otherUser_forbidden() {
        Order ofB = new Order(200, USER_B, List.of(new OrderItem(1, 1, 45000)), OrderStatus.NOT_DELIVERED);
        when(orderService.findById(200L)).thenReturn(Optional.of(ofB));

        ApiResponse<Order> res = controller.detail(USER_A, 200L);

        assertEquals(403, res.status());
        assertNull(res.data(), "Không được trả dữ liệu đơn của người khác");
    }

    /** Đơn không tồn tại -> 404. */
    @Test
    @Tag("regression")
    @DisplayName("TC_028b - Đơn không tồn tại -> 404")
    void detail_missing_notFound() {
        when(orderService.findById(999L)).thenReturn(Optional.empty());

        assertEquals(404, controller.detail(USER_A, 999L).status());
    }
}
