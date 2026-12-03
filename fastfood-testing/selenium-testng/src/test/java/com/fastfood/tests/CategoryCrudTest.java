package com.fastfood.tests;

import com.fastfood.base.BaseTest;
import com.fastfood.pages.CategoryPage;
import com.fastfood.pages.LoginPage;
import com.fastfood.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Kịch bản CRUD Loại món của Admin (TC_039 - TC_042).
 * Các @Test nối tiếp nhau (Create -> Read -> Update -> Delete) bằng dependsOnMethods:
 * nếu Create fail thì các bước sau bị SKIP thay vì báo lỗi dây chuyền gây hiểu nhầm.
 */
public class CategoryCrudTest extends BaseTest {

    private CategoryPage categoryPage;

    // Tên có timestamp để không đụng dữ liệu cũ
    private final String originalName = "TestLoai" + System.currentTimeMillis();
    private final String updatedName = originalName + "_Sua";

    /** Đăng nhập Admin 1 lần cho cả lớp (nhanh hơn đăng nhập trước mỗi test). */
    @BeforeClass(alwaysRun = true)
    public void loginAsAdmin() {
        new LoginPage(driver).open().login(ConfigReader.get("admin.email"), ConfigReader.get("admin.password"));
        categoryPage = new CategoryPage(driver);
        Assert.assertTrue(new LoginPage(driver).waitUntilRedirectedTo("categories"), "Đăng nhập Admin thất bại");
    }

    /** CREATE - TC_039 */
    @Test(priority = 1, groups = {"smoke", "regression"}, description = "TC_039 - Thêm loại món")
    public void tc039_createCategory() {
        categoryPage.addCategory(originalName);

        Assert.assertTrue(categoryPage.isCategoryPresent(originalName), "Loại món mới phải xuất hiện trong danh sách");
    }

    /** READ - TC_042 (danh sách) + tìm kiếm */
    @Test(priority = 2, dependsOnMethods = "tc039_createCategory", groups = "regression",
            description = "TC_042 - Xem/tìm danh sách loại món")
    public void tc042_readCategory() {
        categoryPage.searchCategory(originalName);

        Assert.assertEquals(categoryPage.getRowCount(), 1, "Tìm theo tên đầy đủ chỉ ra 1 dòng");
        Assert.assertEquals(categoryPage.getAllNames().get(0), originalName);
        categoryPage.searchCategory("");   // xóa bộ lọc cho bước sau
    }

    /** UPDATE - TC_040 */
    // Thuộc cả "smoke": vì tc041 (smoke) phụ thuộc vào method này. Khi lọc theo nhóm, method bị phụ thuộc
    // phải nằm trong nhóm được chọn, nếu không TestNG sẽ báo lỗi/skip dây chuyền.
    @Test(priority = 3, dependsOnMethods = "tc039_createCategory", groups = {"smoke", "regression"},
            description = "TC_040 - Cập nhật loại món")
    public void tc040_updateCategory() {
        categoryPage.editCategory(originalName, updatedName);

        Assert.assertTrue(categoryPage.isCategoryPresent(updatedName), "Tên mới phải hiển thị");
        Assert.assertFalse(categoryPage.isCategoryPresent(originalName), "Tên cũ không còn");
    }

    /** DELETE - TC_041 */
    @Test(priority = 4, dependsOnMethods = "tc040_updateCategory", groups = {"smoke", "regression"},
            description = "TC_041 - Xóa loại món")
    public void tc041_deleteCategory() {
        categoryPage.deleteCategory(updatedName);

        Assert.assertFalse(categoryPage.isCategoryPresent(updatedName), "Loại món đã bị xóa");
    }

    /** TC_039 (âm): thêm tên rỗng phải báo lỗi. */
    @Test(priority = 5, groups = "regression", description = "TC_039b - Thêm loại món tên rỗng")
    public void tc039b_createCategoryWithEmptyName() {
        categoryPage.addCategory("");

        // Dùng chờ-theo-nội-dung vì thông báo "Đã xóa..." của bước trước có thể còn hiển thị
        Assert.assertTrue(categoryPage.waitForMessage("không được để trống"));
    }
}
