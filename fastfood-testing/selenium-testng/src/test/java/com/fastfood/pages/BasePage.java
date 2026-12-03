package com.fastfood.pages;

import com.fastfood.utils.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * BASE PAGE: các thao tác dùng chung, MỌI thao tác đều có chờ (explicit wait).
 * Đây là nơi xử lý các lỗi Selenium phổ biến để Page Class con gọn và ổn định.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds", 10)));
    }

    /** Chờ phần tử HIỂN THỊ (khắc phục NoSuchElementException / ElementNotInteractableException). */
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /** Click an toàn: chờ clickable; nếu bị che (popup/overlay) thì thử lại bằng JavaScript. */
    protected void click(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (ElementClickInterceptedException | StaleElementReferenceException e) {
            // ElementClickIntercepted: bị phần tử khác che. Stale: DOM vừa render lại -> tìm lại phần tử.
            WebElement el = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }

    /** Nhập chữ: chờ hiển thị -> xóa nội dung cũ -> gõ. */
    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        el.clear();
        if (text != null && !text.isEmpty()) {
            el.sendKeys(text);
        }
    }

    protected String getText(By locator) {
        return waitVisible(locator).getText().trim();
    }

    /** Kiểm tra có hiển thị hay không mà KHÔNG ném ngoại lệ (dùng cho kiểm tra "không xuất hiện"). */
    protected boolean isDisplayed(By locator, int seconds) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(seconds))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Chờ phần tử có chứa đoạn text mong muốn. Dùng khi trang đang hiển thị thông báo CŨ
     * và thông báo MỚI chưa kịp thay (tránh đọc nhầm thông báo cũ).
     */
    protected boolean waitForText(By locator, String part) {
        try {
            return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, part));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Nhấn OK trên hộp thoại confirm()/alert() của trình duyệt (tránh UnhandledAlertException). */
    protected void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    protected void open(String path) {
        driver.get(ConfigReader.baseUrl() + path);
    }
}
