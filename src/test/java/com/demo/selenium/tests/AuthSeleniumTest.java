package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthSeleniumTest extends BaseSeleniumTest {

    @Test
    @DisplayName("TC_SE_01: Dang ky thanh cong chuyen huong ve /login?registered=true")
    void register_ValidUser_RedirectsToLoginWithSuccessMessage() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("user_" + suffix, "user" + suffix + "@fpt.edu.vn", "Pass@123", "Pass@123");

        LoginPage loginPage = new LoginPage(driver);
        assertTrue(loginPage.getSuccessMessage().contains("Dang ky thanh cong"));
        assertTrue(driver.getCurrentUrl().contains("/login?registered=true"));
    }

    @Test
    @DisplayName("TC_SE_02: Dang ky that bai khi xac nhan mat khau khong khop")
    void register_MismatchedPassword_ShowsError() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("valid_user_x", "validx@fpt.edu.vn", "Pass@123", "Wrong@123");

        assertTrue(driver.getCurrentUrl().contains("/register"));
        assertTrue(registerPage.getErrorMessage().contains("khong khop"));
    }

    @Test
    @DisplayName("TC_SE_03: Dang nhap thanh cong voi admin chuyen sang /products")
    void login_ValidAdmin_RedirectsToProducts() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin@123");

        ProductsPage productsPage = new ProductsPage(driver);
        assertTrue(productsPage.getWelcomeText().contains("admin"));
        assertTrue(driver.getCurrentUrl().contains("/products"));
    }

    @Test
    @DisplayName("TC_SE_04: Dang nhap tai khoan bi khoa lockeduser hien thi thong bao loi")
    void login_LockedUser_ShowsError() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("lockeduser", "Lock@123");

        assertTrue(driver.getCurrentUrl().contains("/login"));
        assertTrue(loginPage.getErrorMessage().contains("bi khoa"));
    }
}
