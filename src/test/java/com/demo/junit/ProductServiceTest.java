package com.demo.junit;

import com.demo.model.Product;
import com.demo.repository.DataStore;
import com.demo.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private ProductService productService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        productService = new ProductService();
    }

    @Test
    @DisplayName("BR-PROD-02: Tao san pham hop le tu dong chuan hoa ma viet hoa")
    void create_ValidProduct_NormalizesCodeToUppercase() {
        Product created = productService.create("sp005", "Chuot Gaming", 500_000, 10, "Phu kien");

        assertNotNull(created);
        assertEquals("SP005", created.getCode());
        assertEquals(5, productService.findAll().size());
    }

    @Test
    @DisplayName("BR-PROD-02: Tao san pham o gia tri bien hop le (name 3 ky tu, price=1ty, qty=0)")
    void create_ValidBoundaryValues_Succeeds() {
        Product created = productService.create("sp006", "USB", 1_000_000_000, 0, "Phu kien");

        assertNotNull(created);
        assertEquals("USB", created.getName());
        assertEquals(1_000_000_000, created.getPrice());
        assertEquals(0, created.getQuantity());
    }

    @Test
    @DisplayName("BR-PROD-02: Tao san pham trung ma SP001 nem IllegalArgumentException")
    void create_DuplicateCode_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.create("sp001", "San pham moi", 100_000, 5, "Phu kien"));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0, -1000, 1_000_000_001})
    @DisplayName("BR-PROD-02: Tao san pham voi gia ngoai khoang (0, 1 ty] nem IllegalArgumentException")
    void create_InvalidPrice_ThrowsException(double invalidPrice) {
        assertThrows(IllegalArgumentException.class,
                () -> productService.create("SP010", "San pham hop le", invalidPrice, 5, "Phu kien"));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 10_001})
    @DisplayName("BR-PROD-02: Tao san pham voi so luong ngoai khoang [0, 10000] nem IllegalArgumentException")
    void create_InvalidQuantity_ThrowsException(int invalidQty) {
        assertThrows(IllegalArgumentException.class,
                () -> productService.create("SP010", "San pham hop le", 100_000, invalidQty, "Phu kien"));
    }

    @Test
    @DisplayName("BR-PROD-02: Cap nhat san pham cho phep giu nguyen ma cua chinh minh")
    void update_SameCode_Succeeds() {
        Product updated = productService.update(1, "sp001", "Ban phim Keychron K2 Pro", 2_100_000, 20, "Phu kien");

        assertEquals("SP001", updated.getCode());
        assertEquals("Ban phim Keychron K2 Pro", updated.getName());
        assertEquals(20, updated.getQuantity());
    }

    @Test
    @DisplayName("BR-PROD-02: Cap nhat san pham trung ma cua san pham khac nem IllegalArgumentException")
    void update_DuplicateCodeWithAnotherProduct_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> productService.update(1, "SP002", "Ban phim moi", 2_000_000, 10, "Phu kien"));
    }

    @Test
    @DisplayName("BR-PROD-03: Tim kiem theo ma, ten, danh muc khong phan biet hoa thuong va keyword rong")
    void search_ByKeywordAndEmpty_ReturnsExpectedProducts() {
        assertEquals(4, productService.search("").size());
        assertEquals(1, productService.search("sp003").size());
        assertEquals(2, productService.search("phu kien").size());
        assertEquals(1, productService.search("sony").size());
    }

    @Test
    @DisplayName("BR-PROD-03: Xoa san pham theo ID ton tai tra ve true, khong ton tai tra ve false")
    void delete_ExistingAndNonExistingId_ReturnsExpectedBoolean() {
        assertTrue(productService.delete(1));
        assertFalse(productService.delete(999));
        assertEquals(3, productService.findAll().size());
    }
}
