# Tự động hóa Quy trình Build và Test Spring Boot (Gradle) với PostgreSQL trên GitLab CI

## 1. Mục tiêu bài học
- Sử dụng Gradle Wrapper (`./gradlew`) để biên dịch và chạy kiểm thử tự động trên CI.
- Cấu hình `services` trong GitLab CI/CD để khởi tạo container PostgreSQL (`postgres:15-alpine`) phục vụ Integration Test.
- Tối ưu hóa Caching cho thư mục `.gradle` nhằm tăng tốc độ build ở các lần chạy sau.

## 2. Cấu trúc dự án
```text
.
├── .gitlab-ci.yml                              # Cấu hình pipeline GitLab CI/CD (build & test)
├── build.gradle                                # Cấu hình Gradle, Java 17 và PostgreSQL driver
├── gradlew / gradlew.bat                       # Gradle Wrapper
├── gradle/wrapper/                             # Gradle Wrapper JAR & properties
└── src/
    ├── main/java/com/example/demo/             # Mã nguồn Spring Boot
    └── test/
        ├── java/com/example/demo/
        │   └── DemoApplicationTests.java       # Test class kích hoạt @ActiveProfiles("test")
        └── resources/
            └── application-test.properties     # Cấu hình kết nối PostgreSQL qua alias `postgres`
```

## 3. Hướng dẫn thực hiện nhanh
1. **Kiểm tra local build (không chạy test vì DB `postgres` chỉ có trên CI):**
   ```bash
   ./gradlew assemble
   ```
2. **Đẩy mã nguồn lên GitLab:**
   ```bash
   git init
   git add .
   git commit -m "feat: setup Spring Boot Gradle project with PostgreSQL GitLab CI"
   git remote add origin <URL_REPO_GITLAB>
   git push -u origin main
   ```
3. **Quan sát Pipeline trên GitLab:**
   - Vào **Build > Pipelines** để xem 2 job `build_project` và `run_tests`.
   - Tải file `.jar` từ mục **Artifacts** của job `build_project`.

## 4. Trả lời câu hỏi mở rộng
1. **Tại sao cần thêm `alias: postgres` ở phần `services`? Nếu bỏ dòng `alias` này đi, URL kết nối trong `application-test.properties` cần đổi thành gì?**
   - `alias: postgres` đặt tên hostname cố định (`postgres`) cho container service trong mạng Docker của job CI, giúp ứng dụng kết nối ổn định qua `jdbc:postgresql://postgres:5432/testdb_ci`.
   - Nếu bỏ `alias`, GitLab Runner sẽ tự động tạo hostname từ tên image (ví dụ `postgres:15-alpine` trở thành `postgres-15-alpine` hoặc `postgres__15-alpine` tùy phiên bản Runner), nên `application-test.properties` phải đổi `postgres` thành hostname tự sinh tương ứng.

2. **Sự khác biệt lớn nhất khi dùng `./gradlew assemble` thay vì `./gradlew build` ở job `build_project` là gì?**
   - `./gradlew assemble` chỉ biên dịch mã nguồn và đóng gói artifact (`.jar`), **không chạy test**.
   - `./gradlew build` sẽ chạy cả `assemble` lẫn `check` (bao gồm `test`). Vì job `build_project` không khởi tạo service PostgreSQL, dùng `assemble` giúp tách biệt rõ giai đoạn build và test, tránh lỗi kết nối DB và không chạy trùng lặp test ở cả 2 job.
