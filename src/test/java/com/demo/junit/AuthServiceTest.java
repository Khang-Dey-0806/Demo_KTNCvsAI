package com.demo.junit;

import com.demo.model.User;
import com.demo.repository.DataStore;
import com.demo.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        authService = new AuthService();
    }

    @Test
    @DisplayName("BR-AUTH-01: Dang nhap hop le voi tai khoan admin")
    void login_ValidCredentials_ReturnsUser() {
        User user = authService.login("admin", "Admin@123");

        assertNotNull(user);
        assertEquals("admin", user.getUsername());
        assertEquals("ADMIN", user.getRole());
        assertTrue(user.isActive());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("BR-AUTH-01: Dang nhap voi username rong/null nem IllegalArgumentException")
    void login_BlankUsername_ThrowsException(String username) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login(username, "Admin@123"));
    }

    @Test
    @DisplayName("BR-AUTH-01: Dang nhap voi tai khoan bi khoa nem IllegalStateException")
    void login_LockedUser_ThrowsIllegalStateException() {
        assertThrows(IllegalStateException.class,
                () -> authService.login("lockeduser", "Lock@123"));
    }

    @Test
    @DisplayName("BR-AUTH-01: Dang nhap sai mat khau (phan biet hoa thuong) nem IllegalArgumentException")
    void login_WrongCasePassword_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login("admin", "admin@123"));
    }

    @Test
    @DisplayName("BR-AUTH-01: Dang nhap tai khoan khong ton tai nem IllegalArgumentException")
    void login_NonExistentUser_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.login("unknown_user", "Pass@123"));
    }

    @Test
    @DisplayName("BR-AUTH-02: Dang ky hop le tao user moi voi role USER va active=true")
    void register_ValidInput_CreatesActiveUser() {
        User created = authService.register("new_user01", "newuser01@fpt.edu.vn", "Pass@123", "Pass@123");

        assertNotNull(created);
        assertTrue(created.getId() > 0);
        assertEquals("new_user01", created.getUsername());
        assertEquals("USER", created.getRole());
        assertTrue(created.isActive());
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc", "user_name_over_20_chars", "user@name", "user name"})
    @DisplayName("BR-AUTH-02: Dang ky voi username khong hop le nem IllegalArgumentException")
    void register_InvalidUsername_ThrowsException(String invalidUsername) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register(invalidUsername, "valid@fpt.edu.vn", "Pass@123", "Pass@123"));
    }

    @Test
    @DisplayName("BR-AUTH-02: Dang ky trung username (khong phan biet hoa thuong) nem IllegalArgumentException")
    void register_DuplicateUsernameCaseInsensitive_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("ADMIN", "other@fpt.edu.vn", "Pass@123", "Pass@123"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid-email", "a@b", "admin@minishop.vn"})
    @DisplayName("BR-AUTH-02: Dang ky voi email sai dinh dang hoac da ton tai nem IllegalArgumentException")
    void register_InvalidOrDuplicateEmail_ThrowsException(String email) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_user", email, "Pass@123", "Pass@123"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Ab123", "abcdef12", "Abcdefgh", "Abcdefgh1234567890123"})
    @DisplayName("BR-AUTH-02: Dang ky voi password vi pham do dai hoac do manh nem IllegalArgumentException")
    void register_InvalidPassword_ThrowsException(String invalidPassword) {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_user", "valid@fpt.edu.vn", invalidPassword, invalidPassword));
    }

    @Test
    @DisplayName("BR-AUTH-02: Dang ky voi confirmPassword khong khop nem IllegalArgumentException")
    void register_MismatchedConfirmPassword_ThrowsException() {
        assertThrows(IllegalArgumentException.class,
                () -> authService.register("valid_user", "valid@fpt.edu.vn", "Pass@123", "Pass@124"));
    }
}
