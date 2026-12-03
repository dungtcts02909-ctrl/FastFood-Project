package com.fastfood.tests;

import com.fastfood.base.BaseTest;
import com.fastfood.pages.RegisterPage;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/** Kịch bản Đăng ký (TC_001 - TC_005). */
public class RegisterTest extends BaseTest {

    private RegisterPage registerPage;

    /** @BeforeClass của lớp con chạy SAU @BeforeClass của BaseTest -> lúc này driver đã có. */
    @BeforeClass(alwaysRun = true)
    public void initPages() {
        registerPage = new RegisterPage(driver);
    }

    /** @BeforeMethod: mỗi test bắt đầu từ trang đăng ký sạch (form trống). */
    @BeforeMethod(alwaysRun = true)
    public void openRegisterPage() {
        registerPage.open();
    }

    /** TC_001: Đăng ký hợp lệ. Email có timestamp để KHÔNG trùng giữa các lần chạy. */
    @Test(groups = {"smoke", "regression"}, description = "TC_001 - Đăng ký với dữ liệu hợp lệ")
    public void tc001_registerWithValidData() {
        String email = "user" + System.currentTimeMillis() + "@mail.com";

        registerPage.register("Nguyen Van A", email, "Abcd1234");

        Assert.assertTrue(registerPage.isMessageSuccess(), "Phải có thông báo thành công");
        Assert.assertTrue(registerPage.getMessage().contains("thành công"));
    }

    /** TC_002: Bỏ trống trường bắt buộc. */
    @Test(groups = "regression", description = "TC_002 - Đăng ký bỏ trống họ tên")
    public void tc002_registerWithEmptyRequiredField() {
        registerPage.register("", "empty@mail.com", "Abcd1234");

        Assert.assertFalse(registerPage.isMessageSuccess(), "Không được báo thành công");
        Assert.assertTrue(registerPage.getMessage().contains("bắt buộc"));
    }

    /** TC_003: Email sai định dạng - chạy lặp với nhiều dữ liệu (Data-driven bằng @DataProvider). */
    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        return new Object[][]{{"abc"}, {"abc@"}, {"@mail.com"}, {"abc@mail"}};
    }

    @Test(dataProvider = "invalidEmails", groups = "regression", description = "TC_003 - Email sai định dạng")
    public void tc003_registerWithInvalidEmail(String badEmail) {
        registerPage.register("Nguyen Van A", badEmail, "Abcd1234");

        Assert.assertFalse(registerPage.isMessageSuccess());
        Assert.assertTrue(registerPage.getMessage().contains("Email không hợp lệ"),
                "Email '" + badEmail + "' phải bị từ chối");
    }

    /** TC_004: Email đã tồn tại (dùng tài khoản customer có sẵn). */
    @Test(groups = "regression", description = "TC_004 - Đăng ký email đã tồn tại")
    public void tc004_registerWithExistingEmail() {
        registerPage.register("Nguoi Trung", "customer@fastfood.test", "Abcd1234");

        Assert.assertFalse(registerPage.isMessageSuccess());
        Assert.assertTrue(registerPage.getMessage().contains("đã được đăng ký"));
    }

    /** TC_005: Mật khẩu không đạt quy tắc. */
    @Test(groups = "regression", description = "TC_005 - Mật khẩu yếu")
    public void tc005_registerWithWeakPassword() {
        registerPage.register("Nguyen Van A", "weak" + System.currentTimeMillis() + "@mail.com", "123");

        Assert.assertFalse(registerPage.isMessageSuccess());
        Assert.assertTrue(registerPage.getMessage().contains("Mật khẩu"));
    }
}
