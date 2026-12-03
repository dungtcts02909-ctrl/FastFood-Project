package com.fastfood.pages;

import com.fastfood.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/**
 * PAGE OBJECT: Quản lý Loại món của Admin - thao tác CRUD (TC_039 - TC_042).
 *   Create = addCategory | Read = isCategoryPresent / searchCategory / getRowCount
 *   Update = editCategory | Delete = deleteCategory
 */
public class CategoryPage extends BasePage {

    private static final By NAME_INPUT = By.id("categoryName");
    private static final By SAVE_BTN = By.id("btnSave");
    private static final By SEARCH_INPUT = By.id("searchBox");
    private static final By ROWS = By.cssSelector("#categoryTable tbody tr");
    private static final By MESSAGE = By.id("message");

    public CategoryPage(WebDriver driver) {
        super(driver);
    }

    /** Locator ĐỘNG theo tên: tìm dòng có cột tên khớp. */
    private By row(String name) {
        return By.xpath("//table[@id='categoryTable']//tr[td[@class='name' and normalize-space()='" + name + "']]");
    }

    private By editBtn(String name) {
        return By.xpath("//table[@id='categoryTable']//tr[td[@class='name' and normalize-space()='" + name
                + "']]//button[contains(@class,'btn-edit')]");
    }

    private By deleteBtn(String name) {
        return By.xpath("//table[@id='categoryTable']//tr[td[@class='name' and normalize-space()='" + name
                + "']]//button[contains(@class,'btn-delete')]");
    }

    public CategoryPage open() {
        open(ConfigReader.get("categoryPath"));
        waitVisible(NAME_INPUT);
        return this;
    }

    // ---------- CREATE ----------
    public CategoryPage addCategory(String name) {
        type(NAME_INPUT, name);
        click(SAVE_BTN);
        return this;
    }

    // ---------- READ ----------
    public boolean isCategoryPresent(String name) {
        return isDisplayed(row(name), 3);   // chờ tối đa 3 giây; không ném lỗi nếu không có
    }

    public CategoryPage searchCategory(String keyword) {
        type(SEARCH_INPUT, keyword);
        return this;
    }

    public int getRowCount() {
        return driver.findElements(ROWS).size();
    }

    public List<String> getAllNames() {
        return driver.findElements(By.cssSelector("#categoryTable td.name")).stream()
                .map(e -> e.getText().trim()).toList();
    }

    // ---------- UPDATE ----------
    public CategoryPage editCategory(String oldName, String newName) {
        click(editBtn(oldName));          // nạp tên cũ vào ô nhập
        type(NAME_INPUT, newName);        // type() tự xóa nội dung cũ trước khi gõ
        click(SAVE_BTN);
        return this;
    }

    // ---------- DELETE ----------
    public CategoryPage deleteCategory(String name) {
        click(deleteBtn(name));
        acceptAlert();                    // bấm OK ở hộp thoại confirm("Bạn có chắc muốn xóa?")
        wait.until(ExpectedConditions.invisibilityOfElementLocated(row(name)));   // chờ dòng biến mất
        return this;
    }

    public String getMessage() {
        return getText(MESSAGE);
    }

    /** Chờ thông báo có chứa đoạn text (an toàn khi thông báo cũ còn trên trang). */
    public boolean waitForMessage(String part) {
        return waitForText(MESSAGE, part);
    }
}
