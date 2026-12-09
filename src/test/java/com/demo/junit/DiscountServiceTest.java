package com.demo.junit;

import com.demo.service.DiscountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class DiscountServiceTest {

    private DiscountService discountService;

    @BeforeEach
    void setUp() {
        discountService = new DiscountService();
    }

    @ParameterizedTest
    @CsvSource({
            "0, 1",
            "-50000, 2",
            "100000, 0",
            "100000, -1"
    })
    @DisplayName("BR-DISC-01: Don gia <= 0 hoac so luong <= 0 nem IllegalArgumentException")
    void calculateFinalPrice_InvalidInputs_ThrowsException(double unitPrice, int quantity) {
        assertThrows(IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(unitPrice, quantity, ""));
    }

    @ParameterizedTest
    @CsvSource({
            "100000, 1, 100000",
            "100000, 4, 400000",
            "100000, 5, 475000",
            "100000, 9, 855000",
            "100000, 10, 900000"
    })
    @DisplayName("BR-DISC-02: Giam gia theo so luong (1-4: 0%, 5-9: 5%, >=10: 10%)")
    void calculateFinalPrice_BulkDiscountBoundaries_ReturnsExpectedTotal(
            double unitPrice, int quantity, double expected) {
        double actual = discountService.calculateFinalPrice(unitPrice, quantity, null);
        assertEquals(expected, actual, 0.01);
    }

    @Test
    @DisplayName("BR-DISC-03: Ma SALE10 khi afterBulk >= 500k giam 10% (duoi tran 100k)")
    void calculateFinalPrice_Sale10BelowCap_AppliesTenPercent() {
        // 100.000 * 10 = 1.000.000 -> bulk 10% = 900.000 -> SALE10 10% = 90.000 -> 810.000
        double actual = discountService.calculateFinalPrice(100_000, 10, "SALE10");
        assertEquals(810_000, actual, 0.01);
    }

    @Test
    @DisplayName("BR-DISC-03: Ma SALE10 giam toi da 100.000d khi 10% afterBulk vuot 100k")
    void calculateFinalPrice_Sale10ExceedsCap_CapsAt100k() {
        // 200.000 * 10 = 2.000.000 -> bulk 10% = 1.800.000 -> SALE10 max 100.000 -> 1.700.000
        double actual = discountService.calculateFinalPrice(200_000, 10, "sale10");
        assertEquals(1_700_000, actual, 0.01);
    }

    @Test
    @DisplayName("BR-DISC-03: Ma SALE10 khong ap dung khi afterBulk < 500.000d (bien subtotal=500k, afterBulk=475k)")
    void calculateFinalPrice_Sale10WhenAfterBulkBelow500k_NoCouponDiscount() {
        // Theo BUSINESS_RULES.md: afterBulk = 100.000 * 5 * 0.95 = 475.000 < 500.000 -> khong giam them
        double actual = discountService.calculateFinalPrice(100_000, 5, "SALE10");
        assertEquals(475_000, actual, 0.01);
    }

    @Test
    @DisplayName("BR-DISC-03: Ma VIP50K giam thang 50.000d khi afterBulk >= 500.000d")
    void calculateFinalPrice_Vip50kEligible_Deducts50k() {
        // 100.000 * 10 -> afterBulk = 900.000 >= 500.000 -> 850.000
        double actual = discountService.calculateFinalPrice(100_000, 10, "VIP50K");
        assertEquals(850_000, actual, 0.01);
    }

    @Test
    @DisplayName("BR-DISC-03: Ma VIP50K khong ap dung khi afterBulk < 500.000d")
    void calculateFinalPrice_Vip50kBelow500k_NoCouponDiscount() {
        double actual = discountService.calculateFinalPrice(100_000, 4, "VIP50K");
        assertEquals(400_000, actual, 0.01);
    }

    @Test
    @DisplayName("BR-DISC-03: Ma giam gia khong hop le nem IllegalArgumentException")
    void calculateFinalPrice_InvalidCoupon_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> discountService.calculateFinalPrice(100_000, 10, "FAKE20"));
    }
}
