# DAFL — Đồ Án Tốt Nghiệp Kiểm Thử Tự Động & Continuous Testing

Kho mã nguồn kiểm thử cho hệ thống thương mại điện tử **DAFL** (SUT: `https://github.com/linh1912/DAFL.git`), triển khai quy trình **Continuous Testing** kết hợp:

- **UI Automation (4 tầng):** Java 17 + Selenium 4 + TestNG + Allure Report (mô hình Page Object Model)
- **API Testing:** Postman Collection + Environment (hỗ trợ chạy Collection Runner / Newman)
- **Performance Testing:** Apache JMeter + Quality Gate tự động (`Error Rate <= 2%`, `Avg Response Time <= 1000ms`)
- **CI/CD Pipeline:** Jenkins as Code (JCasC) + Docker

---

## Cấu trúc thư mục

```text
DAFL_DO_AN_TOT_NGHIEP/
├── README.md                                  # Tài liệu tổng quan & hướng dẫn chạy
├── .gitignore
├── Jenkinsfile                                # Pipeline tổng (Build SUT -> Automation -> Performance -> Quality Gate -> Deploy)
├── automation/                                # Dự án Selenium + TestNG + Allure (Maven)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd                        # Maven Wrapper
│   ├── suites/                                # Bộ TestNG XML (4 tầng không trùng lặp)
│   │   ├── testng.xml                         # Master suite (E2E + Web + Admin + Security)
│   │   ├── testng-smoke.xml                   # Smoke test nhanh sau deploy
│   │   ├── testng-e2e.xml                     # Luồng E2E & đồng bộ 2 chiều Admin <-> Web (4 lớp, 24 test)
│   │   ├── testng-web.xml                     # Web Storefront :3000 (11 lớp, 112 test)
│   │   ├── testng-admin.xml                   # Admin Portal :3001 (13 lớp, 152 test)
│   │   ├── testng-security.xml                # Bảo mật cổng & 45 quyền RBAC (2 lớp, 55 test)
│   │   └── testng-single.xml                  # Chạy lẻ 1 lớp test bất kỳ
│   ├── scripts/                               # Script .bat chạy nhanh trên Windows
│   │   ├── run_test_headless.bat
│   │   ├── run_test_with_gui.bat
│   │   ├── run_test_web.bat / run_test_web_allure.bat
│   │   ├── run_test_admin.bat / run_test_admin_allure.bat
│   │   └── run_test_single.bat
│   └── src/
│       ├── main/java/vn/dafl/                 # commons, driver, pageObjects, pageUIs, reportConfig
│       └── test/
│           ├── java/vn/dafl/tests/            # admin/, web/, e2e/, security/
│           └── resources/upload/              # Dữ liệu mẫu upload ảnh
├── performance/                               # Kiểm thử hiệu năng JMeter
│   ├── dafl-loadtest.jmx                      # Kịch bản Load Test chuẩn
│   ├── users.csv                              # Dữ liệu tài khoản ảo
│   └── run_jmeter.bat                         # Script chạy JMeter Non-GUI + xuất HTML Report
├── postman/                                   # Kiểm thử API
│   ├── DAFL_API_Tests.postman_collection.json
│   └── DAFL_Local.postman_environment.json
├── quality-gate/                              # Script kiểm tra ngưỡng hiệu năng (.jtl)
│   ├── check_performance_gate.sh
│   └── check_performance_gate.py
├── ci/jenkins/
│   ├── pipelines/
│   │   ├── Jenkinsfile.auto                   # Pipeline chạy riêng Automation
│   │   └── Jenkinsfile.pt                     # Pipeline chạy riêng Performance
│   └── quick-setup/                           # Zero-touch Jenkins Docker + JCasC
│       ├── docker-compose.jenkins.yml
│       ├── Dockerfile
│       ├── jenkins.yaml
│       └── README.md
└── docs/                                      # Tài liệu đặc tả, Test Cases & sơ đồ UML
    ├── TEST-MAPPING.md
    ├── test-cases/
    │   ├── TestCases_DAFL_Web_Chuan_SRS.xlsx
    │   └── TestCases_DAFL_Admin_Chuan_SRS.xlsx
    └── uml/
        ├── Activity/
        ├── UseCase/
        └── scripts/
```

---

## Yêu cầu môi trường

- **SUT (DAFL)** đang chạy qua Docker Compose:
  - Web Storefront: `http://localhost:3000`
  - Admin Portal: `http://localhost:3001`
  - Backend API: `http://localhost:5000`
- **JDK 17** và **Google Chrome** (cho UI Automation)
- **Apache JMeter 5.5+** (cho Performance Testing cục bộ)
- **Docker Desktop** (cho Jenkins CI/CD)

Tài khoản seed mặc định của SUT:
- Khách hàng demo: `demo@dafl.vn` / `Password123!`
- Super Admin: `admin@dafl.vn` / `Admin@123`

---

## Hướng dẫn chạy nhanh

### 1. Chạy Automation Test (Selenium + TestNG)

Di chuyển vào thư mục `automation/`:

```powershell
cd automation

# Chạy toàn bộ 4 tầng (E2E + Web + Admin + Security) ở chế độ Headless
.\mvnw.cmd test -Dheadless=true

# Chạy từng tầng riêng lẻ
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-smoke.xml
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-e2e.xml
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-web.xml
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-admin.xml
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-security.xml

# Tạo và mở báo cáo Allure HTML
.\mvnw.cmd allure:serve
```

Hoặc dùng nhanh các script `.bat` trong `automation/scripts/`:
- `automation\scripts\run_test_web_allure.bat` — chạy Web + mở Allure
- `automation\scripts\run_test_admin_allure.bat` — chạy Admin + mở Allure
- `automation\scripts\run_test_single.bat LoginForgotPasswordTest web` — chạy lẻ 1 class thuộc `web | admin | e2e | security`

### 2. Chạy API Test (Postman / Newman)

1. Import `postman/DAFL_API_Tests.postman_collection.json` và `postman/DAFL_Local.postman_environment.json` vào Postman.
2. Chọn environment **DAFL Local** và bấm **Run Collection**.

Hoặc chạy CLI với Newman:
```bash
newman run postman/DAFL_API_Tests.postman_collection.json -e postman/DAFL_Local.postman_environment.json
```

### 3. Chạy Performance Test (JMeter) & Quality Gate

```powershell
# Chạy 20 CCU trong 600 giây (mặc định) và tự mở báo cáo HTML
performance\run_jmeter.bat 20 600
```

Kiểm tra Quality Gate từ file `.jtl`:
```bash
./quality-gate/check_performance_gate.sh performance/results/result.jtl 2.0 1000.0
```

### 4. Khởi chạy Jenkins CI/CD (Zero-touch)

Xem hướng dẫn chi tiết tại [ci/jenkins/quick-setup/README.md](ci/jenkins/quick-setup/README.md):

```bash
cd ci/jenkins/quick-setup
docker compose -f docker-compose.jenkins.yml up -d --build
```
Truy cập `http://localhost:8080` (`admin` / `adminpassword123`) để chạy 3 job được tạo sẵn: `DAFL-Pipeline`, `DAFL-Automation`, `DAFL-Performance`.
