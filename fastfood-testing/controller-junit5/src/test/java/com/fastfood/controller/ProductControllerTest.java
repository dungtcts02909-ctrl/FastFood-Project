package com.fastfood.controller;

import com.fastfood.model.ApiResponse;
import com.fastfood.model.Models.Product;
import com.fastfood.service.ProductService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Unit Test cho ProductController: xem danh sách, chi tiết, tìm kiếm (TC_006, 008, 010-015). */
@ExtendWith(MockitoExtension.class)
@DisplayName("ProductController - Xem / Tìm món ăn")
class ProductControllerTest {

    @Mock
    private ProductService productService;
    private ProductController controller;

    // Dữ liệu mẫu dùng chung (tạo lại mỗi test trong @BeforeEach)
    private Product burger;
    private Product pizza;

    @BeforeEach
    void setUp() {
        controller = new ProductController(productService);
        burger = new Product(1, "Burger bò", 45000, 10, "Burger bò phô mai");
        pizza = new Product(2, "Pizza hải sản", 120000, 20, "Pizza size M");
    }

    @AfterEach
    void tearDown() {
        verifyNoMoreInteractions(productService);
    }

    /** TC_006: Danh sách món. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_006 - Xem danh sách món -> trả về đủ món")
    void list_returnsAllProducts() {
        when(productService.findAll()).thenReturn(List.of(burger, pizza));

        ApiResponse<List<Product>> res = controller.list();

        assertEquals(200, res.status());
        assertEquals(2, res.data().size());
        assertEquals("Burger bò", res.data().get(0).name());
    }

    /** TC_008: Chi tiết món - có đủ tên, giá, mô tả. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_008 - Xem chi tiết món -> có tên, giá, mô tả")
    void detail_existingProduct_returnsInfo() {
        when(productService.findById(1L)).thenReturn(Optional.of(burger));

        ApiResponse<Product> res = controller.detail(1L);

        assertAll(
                () -> assertEquals(200, res.status()),
                () -> assertEquals("Burger bò", res.data().name()),
                () -> assertEquals(45000, res.data().price(), 0.001),   // delta 0.001 khi so sánh số thực
                () -> assertNotNull(res.data().description()));
    }

    /** Chi tiết món không tồn tại -> 404. */
    @Test
    @Tag("regression")
    @DisplayName("TC_008b - Chi tiết món không tồn tại -> 404")
    void detail_missingProduct_notFound() {
        when(productService.findById(999L)).thenReturn(Optional.empty());

        assertEquals(404, controller.detail(999L).status());
    }

    /** TC_010: Tìm theo một phần tên, có kết quả. */
    @Test
    @Tag("smoke")
    @DisplayName("TC_010 - Tìm 'burger' -> có kết quả")
    void search_matchingKeyword_returnsResults() {
        when(productService.search("burger", null, null, null)).thenReturn(List.of(burger));

        ApiResponse<List<Product>> res = controller.search("burger");

        assertEquals(1, res.data().size());
        assertEquals("OK", res.message());
    }

    /** TC_011: Không có kết quả -> vẫn 200, danh sách rỗng, thông báo rõ ràng. */
    @Test
    @Tag("regression")
    @DisplayName("TC_011 - Từ khóa không khớp -> danh sách rỗng + thông báo")
    void search_noMatch_returnsEmptyWithMessage() {
        when(productService.search("zzzz", null, null, null)).thenReturn(List.of());

        ApiResponse<List<Product>> res = controller.search("zzzz");

        assertEquals(200, res.status());
        assertTrue(res.data().isEmpty());
        assertEquals("Không tìm thấy món phù hợp", res.message());
    }

    /** TC_012: Lọc theo khoảng giá. */
    @Test
    @Tag("regression")
    @DisplayName("TC_012 - Tìm theo khoảng giá 40k-50k")
    void advancedSearch_priceRange() {
        when(productService.search(null, 40000.0, 50000.0, null)).thenReturn(List.of(burger));

        ApiResponse<List<Product>> res = controller.advancedSearch(null, 40000.0, 50000.0, null);

        // Mọi món trả về phải nằm trong khoảng giá
        assertTrue(res.data().stream().allMatch(p -> p.price() >= 40000 && p.price() <= 50000));
    }

    /** TC_013: Lọc theo loại món. */
    @Test
    @Tag("regression")
    @DisplayName("TC_013 - Tìm theo loại món")
    void advancedSearch_category() {
        when(productService.search(null, null, null, 20L)).thenReturn(List.of(pizza));

        ApiResponse<List<Product>> res = controller.advancedSearch(null, null, null, 20L);

        assertTrue(res.data().stream().allMatch(p -> p.categoryId() == 20L));
    }

    /** TC_014: Kết hợp nhiều tiêu chí. */
    @Test
    @Tag("regression")
    @DisplayName("TC_014 - Tìm kết hợp tên + giá + loại")
    void advancedSearch_combined() {
        when(productService.search("pizza", 100000.0, 150000.0, 20L)).thenReturn(List.of(pizza));

        ApiResponse<List<Product>> res = controller.advancedSearch("pizza", 100000.0, 150000.0, 20L);

        assertEquals(List.of(pizza), res.data());   // assertEquals so sánh List theo nội dung
    }

    /** TC_015: Min > Max -> 400, không truy vấn DB (không gây lỗi hệ thống). */
    @Test
    @Tag("regression")
    @DisplayName("TC_015 - Giá min > max -> 400, không gọi Service")
    void advancedSearch_minGreaterThanMax_badRequest() {
        ApiResponse<List<Product>> res = controller.advancedSearch(null, 90000.0, 10000.0, null);

        assertEquals(400, res.status());
        verifyNoInteractions(productService);
    }
}
