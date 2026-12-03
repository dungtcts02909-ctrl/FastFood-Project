package com.fastfood.pages;

import com.fastfood.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * PAGE OBJECT: Trang Đăng ký (TC_001 - TC_005).
 * Quy tắc POM: Page Class chỉ chứa (1) locator và (2) hành động của người dùng; KHÔNG chứa assert.
 * Assert nằm trong Test Class.
 * >>> Khi test website thật: mở DevTools (F12) -> sửa lại các locator bên dưới cho khớp.
 */
public class RegisterPage extends BasePage {

    // ----- Locators (đặt private static final để dễ bảo trì: sửa 1 chỗ) -----
    private static final By FULL_NAME = By.id("fullName");
    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.id("btnRegister");
    private static final By MESSAGE = By.id("message");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        open(ConfigReader.get("registerPath"));
        waitVisible(SUBMIT);          // chờ trang tải xong mới thao tác
        return this;
    }

    // ----- Action methods -----
    public RegisterPage enterFullName(String v) {
        type(FULL_NAME, v);
        return this;                  // trả về this -> viết được kiểu "chuỗi lệnh" (fluent)
    }

    public RegisterPage enterEmail(String v) {
        type(EMAIL, v);
        return this;
    }

    public RegisterPage enterPassword(String v) {
        type(PASSWORD, v);
        return this;
    }

    public RegisterPage clickRegister() {
        click(SUBMIT);
        return this;
    }

    /** Gộp các bước: điền form + bấm Đăng ký. */
    public RegisterPage register(String fullName, String email, String password) {
        return enterFullName(fullName).enterEmail(email).enterPassword(password).clickRegister();
    }

    /** Chờ thông báo xuất hiện (thông báo hiện sau khi xử lý bất đồng bộ) rồi trả về nội dung. */
    public String getMessage() {
        return getText(MESSAGE);
    }

    public boolean isMessageSuccess() {
        waitVisible(MESSAGE);
        return driver.findElement(MESSAGE).getAttribute("class").contains("success");
    }
}
