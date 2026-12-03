package com.fastfood.base;

import com.fastfood.utils.ConfigReader;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/**
 * BASE CLASS: cấu hình ChromeDriver dùng chung cho mọi Test Class.
 * Mỗi Test Class kế thừa lớp này -> tự có biến "driver" đã sẵn sàng.
 */
public abstract class BaseTest {

    protected WebDriver driver;

    /**
     * @BeforeClass: chạy 1 lần trước tất cả @Test của lớp -> mở trình duyệt.
     * (alwaysRun = true: vẫn chạy khi chọn chạy theo nhóm -Dgroups=...; nếu thiếu, driver sẽ null -> NullPointerException)
     */
    @BeforeClass(alwaysRun = true)
    public void setUpDriver() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--remote-allow-origins=*");   // tránh lỗi WebSocket 403 ở một số bản Chrome
        options.addArguments("--window-size=1366,768");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-search-engine-choice-screen");
        if (ConfigReader.getBoolean("headless")) {
            options.addArguments("--headless=new");   // chạy không giao diện (bắt buộc trên GitHub Actions)
            options.addArguments("--no-sandbox", "--disable-dev-shm-usage");   // ổn định trong container/CI
        }

        // Selenium Manager (có sẵn từ Selenium 4.6) tự tải đúng chromedriver cho bản Chrome đang cài.
        driver = new ChromeDriver(options);

        // KHÔNG dùng implicitlyWait cùng với explicit wait (WebDriverWait) vì thời gian chờ có thể cộng dồn khó đoán.
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    /** @AfterMethod: sau MỖI test; nếu test FAIL thì chụp màn hình lưu vào target/screenshots làm bằng chứng. */
    @AfterMethod(alwaysRun = true)
    public void captureOnFailure(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE && driver != null) {
            try {
                File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
                File dest = new File("target/screenshots/" + result.getMethod().getMethodName() + ".png");
                dest.getParentFile().mkdirs();
                Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Đã lưu ảnh lỗi: " + dest.getAbsolutePath());
            } catch (IOException | RuntimeException e) {
                System.out.println("Không chụp được ảnh lỗi: " + e.getMessage());
            }
        }
    }

    /** @AfterClass: sau tất cả test của lớp -> đóng trình duyệt (quit() đóng cả tiến trình chromedriver). */
    @AfterClass(alwaysRun = true)
    public void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }
}
