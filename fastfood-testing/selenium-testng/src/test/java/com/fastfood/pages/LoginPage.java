package com.fastfood.pages;

import com.fastfood.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** PAGE OBJECT: Trang Đăng nhập (TC_016 - TC_018, TC_031 - TC_032). */
public class LoginPage extends BasePage {

    private static final By EMAIL = By.id("email");
    private static final By PASSWORD = By.id("password");
    private static final By SUBMIT = By.id("btnLogin");
    private static final By MESSAGE = By.id("message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        open(ConfigReader.get("loginPath"));
        waitVisible(SUBMIT);
        return this;
    }

    public LoginPage enterEmail(String v) {
        type(EMAIL, v);
        return this;
    }

    public LoginPage enterPassword(String v) {
        type(PASSWORD, v);
        return this;
    }

    public void clickLogin() {
        click(SUBMIT);
    }

    /** Đăng nhập trọn bộ. Thành công trang sẽ chuyển sang trang quản lý loại món. */
    public void login(String email, String password) {
        enterEmail(email).enterPassword(password).clickLogin();
    }

    public String getMessage() {
        return getText(MESSAGE);
    }

    /** Chờ URL chứa đoạn path sau khi đăng nhập thành công (điều hướng bất đồng bộ). */
    public boolean waitUntilRedirectedTo(String urlPart) {
        try {
            return wait.until(ExpectedConditions.urlContains(urlPart));
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
