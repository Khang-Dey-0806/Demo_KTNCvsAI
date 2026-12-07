# Mini Shop — Dự án mẫu Servlet / JSP (Code phần DEV)

Dự án mẫu môn **SOF309 — Kiểm thử nâng cao cùng AI (Java)** sử dụng kiến trúc **Servlet – JSP + Embedded Tomcat + dữ liệu file CSV** (không cần cài đặt Tomcat ngoài hay Database).

## 1. Tài khoản & Dữ liệu mẫu (trong `src/main/resources/data/`)
* **Tài khoản active:** `admin` / `Admin@123` và `sinhvien` / `Sv@12345`
* **Tài khoản bị khóa:** `lockeduser` / `Lock@123`
* **Sản phẩm mẫu:** 4 sản phẩm (`SP001` – `SP004`)

## 2. Cách chạy ứng dụng Web
```bash
mvn compile exec:java
```
Hoặc chạy trực tiếp hàm `main` trong `src/main/java/com/demo/AppServer.java`.
Sau khi chạy, mở trình duyệt tại: `http://localhost:8080`

## 3. Phân chia khu vực viết Test cho Sinh viên
* `src/test/java/com/demo/junit/` — **JUnit 5:** Viết Unit Test cho `AuthService`, `ProductService`, `DiscountService`.
* `src/test/java/com/demo/testng/` — **TestNG:** Viết test cho `LoginServlet`, `RegisterServlet`, `ProductServlet` (khai báo `groups = {"smoke", "regression"}`, cập nhật `testng.xml`).
* `src/test/java/com/demo/selenium/` — **Selenium (POM):** Viết Page Object và E2E UI Test cho Đăng ký, Đăng nhập, CRUD Sản phẩm.

## 4. Lệnh chạy từng bộ Test
```bash
# 1. Chay JUnit 5 (mac dinh)
mvn test -Pjunit

# 2. Chay TestNG (tat ca hoac chi group smoke)
mvn test -Ptestng
mvn test -Ptestng -Dgroups=smoke

# 3. Chay Selenium (can bat AppServer truoc)
mvn test -Pselenium
```

## 5. Tài liệu đi kèm
* `BUSINESS_RULES.md`: Đặc tả quy tắc nghiệp vụ để nạp vào **Gen AI + RAG (Y2)**.
* `testcase.md`: Khung ghi Test Case chia rõ 3 phần (**JUnit | TestNG | Selenium**).
