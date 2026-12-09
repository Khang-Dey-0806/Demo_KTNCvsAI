package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ProductsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductSeleniumTest extends BaseSeleniumTest {

    private ProductsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin@123");
        ProductsPage productsPage = new ProductsPage(driver);
        productsPage.getWelcomeText();
        return productsPage;
    }

    @Test
    @DisplayName("TC_SE_05: Truy cap /products khi chua dang nhap bi chuyen huong ve /login")
    void accessProducts_Unauthenticated_RedirectsToLogin() {
        driver.get(BASE_URL + "/products");
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }

    @Test
    @DisplayName("TC_SE_06: Them san pham moi hop le tren UI")
    void createProduct_ValidInput_AppearsInTable() {
        ProductsPage productsPage = loginAsAdmin();
        String code = "SP" + (System.currentTimeMillis() % 100_000);

        productsPage.createProduct(code, "Webcam Logitech C920", "1800000", "15", "Phu kien");

        assertTrue(productsPage.getSuccessMessage().contains("Them san pham thanh cong"));
        assertTrue(productsPage.hasProductCode(code));

        // Don dep du lieu sau test
        productsPage.deleteProductByCode(code);
    }

    @Test
    @DisplayName("TC_SE_07: Tim kiem san pham theo tu khoa")
    void searchProduct_ByKeyword_FiltersTable() {
        ProductsPage productsPage = loginAsAdmin();
        productsPage.search("Keychron");

        assertTrue(productsPage.hasProductCode("SP001"));
        assertFalse(productsPage.hasProductCode("SP002"));
        assertTrue(productsPage.getRowCount() >= 1);
    }

    @Test
    @DisplayName("TC_SE_08: Xoa san pham vua tao khoi danh sach")
    void deleteProduct_ExistingProduct_RemovesFromTable() {
        ProductsPage productsPage = loginAsAdmin();
        String code = "DEL" + (System.currentTimeMillis() % 100_000);

        productsPage.createProduct(code, "San pham tam de xoa", "500000", "5", "Phu kien");
        assertTrue(productsPage.hasProductCode(code));

        productsPage.deleteProductByCode(code);

        assertTrue(productsPage.getSuccessMessage().contains("Xoa san pham thanh cong"));
        assertFalse(productsPage.hasProductCode(code));
    }
}
