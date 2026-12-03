package com.fastfood.tests;

import com.fastfood.base.BaseTest;
import com.fastfood.pages.LoginPage;
import com.fastfood.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/** Kịch bản Đăng nhập (TC_016 - TC_018, TC_031 - TC_032). */
public class LoginTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeClass(alwaysRun = true)
    public void initPages() {
        loginPage = new LoginPage(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void openLoginPage() {
        loginPage.open();
    }

    /** TC_016: Customer đăng nhập đúng. */
    @Test(groups = {"smoke", "regression"}, description = "TC_016 - Đăng nhập hợp lệ")
    public void tc016_loginWithValidCredentials() {
        loginPage.login(ConfigReader.get("customer.email"), ConfigReader.get("customer.password"));

        Assert.assertTrue(loginPage.waitUntilRedirectedTo(ConfigReader.get("afterLogin.customer")),
                "Đăng nhập thành công phải chuyển sang khu vực sau đăng nhập");
    }

    /** TC_017: Sai mật khẩu. */
    @Test(groups = {"smoke", "regression"}, description = "TC_017 - Đăng nhập sai mật khẩu")
    public void tc017_loginWithWrongPassword() {
        loginPage.login(ConfigReader.get("customer.email"), "SaiMatKhau99");

        Assert.assertTrue(loginPage.getMessage().contains("không đúng"));
        Assert.assertTrue(driver.getCurrentUrl().contains("login"), "Vẫn ở trang đăng nhập");
    }

    /** TC_018: Bỏ trống trường. */
    @Test(groups = "regression", description = "TC_018 - Đăng nhập bỏ trống mật khẩu")
    public void tc018_loginWithEmptyPassword() {
        loginPage.login(ConfigReader.get("customer.email"), "");

        Assert.assertTrue(loginPage.getMessage().contains("nhập"));
        Assert.assertTrue(driver.getCurrentUrl().contains("login"));
    }

    /** TC_031: Admin đăng nhập hợp lệ. */
    @Test(groups = "regression", description = "TC_031 - Admin đăng nhập hợp lệ")
    public void tc031_adminLogin() {
        loginPage.login(ConfigReader.get("admin.email"), ConfigReader.get("admin.password"));

        Assert.assertTrue(loginPage.waitUntilRedirectedTo(ConfigReader.get("afterLogin.admin")));
    }
}
