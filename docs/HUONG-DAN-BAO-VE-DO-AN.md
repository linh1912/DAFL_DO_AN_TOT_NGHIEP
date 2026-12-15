# HƯỚNG DẪN HIỂU TOÀN BỘ DỰ ÁN & ÔN TẬP BẢO VỆ ĐỒ ÁN TỐT NGHIỆP (DAFL)

> Tài liệu này được viết dành riêng cho bạn để **hiểu bản chất toàn bộ dự án từ con số 0** — từ nghiệp vụ, kiến trúc thư mục, Docker/Jenkins/CI-CD/Quality Gate/Gateway, đến đọc hiểu code Selenium/TestNG/JMeter và trả lời tự tin trước hội đồng bảo vệ.

---

## MỤC LỤC

1. [Hệ thống DAFL là gì & các luồng nghiệp vụ chính](#1-hệ-thống-dafl-là-gì--các-luồng-nghiệp-vụ-chính)
2. [Vì sao cần Kiểm thử tự động, Hiệu năng & Kiểm thử liên tục?](#2-vì-sao-cần-kiểm-thử-tự-động-hiệu-năng--kiểm-thử-liên-tục)
3. [Giải thích cấu trúc thư mục, file cấu hình & cách liên kết](#3-giải-thích-cấu-trúc-thư-mục-file-cấu-hình--cách-liên-kết)
4. [Docker, Jenkins, CI/CD, Quality Gate và Gateway là gì?](#4-docker-jenkins-cicd-quality-gate-và-gateway-là-gì)
5. [Cấu trúc bộ test Automation, đọc hiểu code, lệnh chạy & đọc báo cáo](#5-cấu-trúc-bộ-test-automation-đọc-hiểu-code-lệnh-chạy--đọc-báo-cáo)
6. [Lộ trình kiến thức cần học để hiểu sâu code dự án](#6-lộ-trình-kiến-thức-cần-học-để-hiểu-sâu-code-dự-án)
7. [Bộ câu hỏi hội đồng hay hỏi & gợi ý trả lời](#7-bộ-câu-hỏi-hội-đồng-hay-hỏi--gợi-ý-trả-lời)

---

## 1. Hệ thống DAFL là gì & các luồng nghiệp vụ chính

### 1.1. Tổng quan SUT (System Under Test)

**DAFL** là một hệ thống **thương mại điện tử bán lẻ (mỹ phẩm)** gồm 2 kho mã nguồn tách biệt (theo đúng mô hình **kiểm thử hộp đen — Black-box Testing**):

- **Repo 1 — SUT (`DAFL`):** Chứa mã nguồn sản phẩm thật đang cần kiểm thử, chạy bằng Docker Compose gồm:
  - **Web Storefront (`http://localhost:3000`)**: Trang web bán hàng dành cho khách mua sắm.
  - **Admin Portal (`http://localhost:3001`)**: Cổng quản trị tách riêng hoàn toàn cho quản trị viên/nhân viên.
  - **Backend API (`http://localhost:5000`, trong mạng Docker là `dafl-backend:8080`)**: Máy chủ xử lý nghiệp vụ REST API, xác thực bằng **JWT Bearer Token**.
  - **PostgreSQL & Kafka**: Cơ sở dữ liệu lưu sản phẩm/đơn hàng/khách hàng và hệ thống hàng đợi xử lý sự kiện.
- **Repo 2 — Test Repo (`DAFL_DO_AN_TOT_NGHIEP`, chính là repo này):** Chứa toàn bộ bộ kiểm thử tự động (UI, API, Hiệu năng), Quality Gate và Pipeline CI/CD để đánh giá chất lượng của SUT mà **không can thiệp vào mã nguồn SUT**.

### 1.2. Các nhóm người dùng & quyền hạn

| Vai trò | Cổng truy cập | Quyền chính |
|---|---|---|
| **Khách vãng lai (Guest)** | Web `:3000` | Xem trang chủ, tìm kiếm/lọc sản phẩm, xem chi tiết, thêm giỏ hàng tạm, đăng ký/đăng nhập, đăng ký bản tin. |
| **Khách hàng (Customer)** | Web `:3000` | Quản lý hồ sơ & sổ địa chỉ, đặt hàng (COD/PayOS), áp mã giảm giá, tích & tiêu điểm hội viên, xem/hủy đơn, gửi yêu cầu trả hàng, viết đánh giá sản phẩm. **Bị chặn 403 nếu đăng nhập vào Admin `:3001`.** |
| **Nhân viên quản trị (Staff)** | Admin `:3001` | Được cấp quyền theo **ma trận RBAC 45 quyền** (12 phân hệ × tối đa 6 thao tác: Xem, Chi tiết, Thêm, Sửa, Xóa, Duyệt/Xử lý). |
| **Super Admin** | Admin `:3001` | Toàn quyền trên tất cả phân hệ quản trị, quản lý vai trò & tài khoản quản trị viên. **Bị chặn 403 nếu đăng nhập vào Web `:3000`.** |

> Tài khoản seed sẵn trên môi trường test:
> - Khách hàng demo: `demo@dafl.vn` / `Password123!`
> - Super Admin: `admin@dafl.vn` / `Admin@123` (hoặc gõ `admin` ở trang Admin `:3001`)

### 1.3. Các luồng nghiệp vụ cốt lõi trong DAFL

```mermaid
flowchart LR
    A["Khách hàng (Web :3000)"] --> B["Đăng ký / Đăng nhập (JWT)"]
    B --> C["Tìm kiếm & Xem sản phẩm"]
    C --> D["Giỏ hàng + Áp Voucher"]
    D --> E["Thanh toán (COD / PayOS)"]
    E --> F["Đơn hàng: Chờ xác nhận"]
    F --> G["Admin (:3001) Xác nhận -> Đóng gói -> Giao hàng"]
    G --> H["Đã giao -> Hoàn tất (Cộng điểm hội viên)"]
    H -.-> I["Yêu cầu Trả hàng (3 bước: Duyệt -> Nhận hoàn -> Hoàn tiền)"]
    F -.-> J["Khách tự hủy đơn -> Hoàn tồn kho & voucher"]
```

1. **Luồng tài khoản & bảo mật phiên:** Đăng ký tài khoản (không OTP) → Đăng nhập nhận JWT lưu trình duyệt → Quản lý hồ sơ, đổi mật khẩu, quên mật khẩu, sổ địa chỉ. Nếu Admin khóa tài khoản khách → phiên đang mở lập tức bị thu hồi (HTTP `401`) và không thể đăng nhập lại (HTTP `403`).
2. **Luồng mua sắm (Shopping & Checkout):**
   - Tìm kiếm, lọc theo danh mục/giá, sắp xếp, phân trang, xem chi tiết & đánh giá sao.
   - Thêm sản phẩm vào giỏ, tăng/giảm số lượng, **áp mã giảm giá** (`DAFL10`, `DAFL20`, `FREESHIP`, `VIP50K`).
   - Quy tắc vận chuyển: Phí ship cố định `25.000đ`, **miễn phí ship** cho đơn từ `299.000đ`.
   - Hỗ trợ dùng điểm hội viên khi thanh toán; đặt hàng bằng **COD** hoặc **PayOS** (cổng thanh toán trực tuyến). Sinh mã đơn dạng `DHyyyyMMdd-NNNN`.
3. **Luồng vòng đời đơn hàng & Trả hàng/Hoàn tiền 3 bước:**
   - Trạng thái đơn: `Chờ xác nhận` → `Đã thanh toán` → `Đã xác nhận` → `Đang chuẩn bị` → `Đang giao` → `Đã giao` → `Hoàn tất` (hoặc `Đã hủy`).
   - Khách chỉ tự hủy được khi đơn chưa giao → hệ thống hoàn lại tồn kho, điểm và lượt dùng voucher.
   - Khi đơn đã giao, khách có thể gửi **yêu cầu trả hàng** → Admin xử lý 3 bước: (1) Duyệt/Từ chối có lý do → (2) Xác nhận nhận hàng hoàn → (3) Ghi nhận hoàn tiền kèm mã giao dịch.
4. **Luồng đồng bộ 2 chiều Web ↔ Admin:**
   - Admin thêm/sửa giá/hết tồn kho/ẩn sản phẩm, tạo/tắt voucher, trả lời/xóa đánh giá, khóa tài khoản khách → **phản ánh ngay lên Web `:3000`**.
   - Khách đăng ký mới, đặt đơn, hủy đơn, xác nhận đã nhận hàng, gửi trả hàng → **cập nhật ngay trên Admin `:3001`** (đơn hàng, tồn kho, KPI Dashboard, mục "Cần xử lý ngay").

---

## 2. Vì sao cần Kiểm thử tự động, Hiệu năng & Kiểm thử liên tục?

Nếu hội đồng hỏi **"Tại sao không test tay cho nhanh mà phải làm cả Automation, JMeter, Jenkins phức tạp thế?"**, bạn trả lời theo 4 ý sau:

1. **Test tay (Manual Testing) không chịu nổi kiểm thử hồi quy (Regression):**
   - DAFL có hàng trăm test case trải rộng trên 2 cổng Web & Admin + 45 quyền RBAC.
   - Mỗi lần lập trình viên sửa 1 dòng code (ví dụ sửa công thức tính voucher), có thể vô tình làm hỏng luồng thanh toán hoặc phân quyền. Test tay lại toàn bộ 343 test case mất nhiều ngày và dễ sót lỗi do con người mệt mỏi.
   - **Automation Test (Selenium + TestNG)** chạy lại toàn bộ 343 test trong vài phút, nhất quán 100%, tự chụp ảnh màn hình khi lỗi (Allure).

2. **Đúng chức năng là chưa đủ — hệ thống còn phải chịu được tải (Performance Testing):**
   - Với web bán hàng (đặc biệt khi Flash Sale), 1 người bấm mua thì chạy mượt, nhưng 20–100 người mua cùng lúc có thể gây chậm, treo DB hoặc lỗi 500.
   - **JMeter** giả lập nhiều người dùng ảo (CCU) đồng thời gọi API Backend (đăng nhập → duyệt SP → thêm giỏ → checkout) để đo **Thời gian phản hồi trung bình (Avg Response Time)** và **Tỷ lệ lỗi (Error Rate)**.

3. **Kiểm thử liên tục (Continuous Testing) gắn vào CI/CD:**
   - Thay vì đợi code xong hết mới test (phát hiện lỗi quá muộn, sửa rất tốn công), mọi lần đẩy code mới lên GitHub sẽ **tự động kích hoạt Jenkins Pipeline**: dựng SUT mới → chạy toàn bộ test chức năng → chạy test tải → kiểm tra **Quality Gate**.
   - Chỉ khi vượt qua tất cả cổng kiểm soát chất lượng thì phiên bản mới được phép triển khai (**Deploy Production**). Nếu fail, pipeline **chặn deploy ngay lập tức**.

4. **Tách riêng 2 repository (SUT và Test Repo):**
   - Thể hiện đúng tư duy **QA độc lập / Kiểm thử hộp đen**: đội kiểm thử có thể nâng cấp kịch bản test mà không làm bẩn lịch sử commit của đội phát triển, và bất kỳ phiên bản SUT nào cũng có thể đưa vào "dây chuyền kiểm định" này.

---

## 3. Giải thích cấu trúc thư mục, file cấu hình & cách liên kết

### 3.1. Sơ đồ tổng thể sự liên kết giữa các thành phần

```mermaid
flowchart TD
    Dev["Lập trình viên / QA push code lên GitHub"] --> GH["GitHub Webhook / Manual Build"]
    GH --> JK["Jenkins Server (ci/jenkins/quick-setup)"]
    JK --> JF["Đọc Jenkinsfile (hoặc Jenkinsfile.auto / .pt)"]
    JF --> S1["1. Clone Repo Test + Clone SUT (DAFL)"]
    S1 --> S2["2. Docker Compose dựng SUT (FE :3000, Admin :3001, BE :5000, Postgres)"]
    S2 --> S3["3. Container Maven + Chrome chạy automation/suites/*.xml"]
    S3 --> QG1{"Functional Quality Gate<br/>(0 Fail / 0 Error?)"}
    QG1 -- "FAIL" --> STOP1["Dừng Pipeline + Xuất Allure Report"]
    QG1 -- "PASS" --> S4["4. Container JMeter chạy performance/dafl-loadtest.jmx"]
    S4 --> QG2{"Performance Quality Gate<br/>(quality-gate/check_performance_gate.sh)<br/>Err <= 2% & Avg RT <= 1000ms?"}
    QG2 -- "FAIL" --> STOP2["Dừng Pipeline + Xuất JMeter Dashboard"]
    QG2 -- "PASS" --> S5["5. Deploy Production & Verify Container"]
```

### 3.2. Vai trò từng thư mục & file trong repo

| Đường dẫn | Mục đích & Vì sao lại tạo | Liên kết với phần nào |
|---|---|---|
| `README.md` | "Bản đồ" của dự án: mô tả kiến trúc, yêu cầu môi trường và lệnh chạy nhanh. | Người chấm bài/thành viên mới đọc đầu tiên. |
| `.gitignore` | Quy định những file rác/build nặng **không đẩy lên Git** (`target/`, `automation/.allure/`, `bao-cao/`, `performance/results/`, `sut/`...). | Giúp repo nhẹ, sạch, không xung đột giữa các máy. |
| `Jenkinsfile` | Kịch bản **CI/CD tổng** bằng code (Pipeline as Code), định nghĩa toàn bộ các stage từ Checkout → Build SUT → Test → Quality Gate → Deploy. | Được Jenkins Job `DAFL-Pipeline` đọc trực tiếp. |
| `automation/` | Dự án Maven chứa toàn bộ mã nguồn **UI + Security + E2E Automation** (Java 17 + Selenium + TestNG + Allure). | Được `Jenkinsfile` và `Jenkinsfile.auto` gọi chạy bằng `mvn test`. |
| `automation/pom.xml` | File cấu hình trung tâm của Maven: khai báo phiên bản Java 17, thư viện (`selenium-java`, `testng`, `allure-testng`), plugin chạy test (`maven-surefire-plugin`) và xuất báo cáo (`allure-maven`). | Điều khiển toàn bộ build & test của `automation/`. |
| `automation/mvnw`, `mvnw.cmd` | **Maven Wrapper**: giúp chạy lệnh Maven trên mọi máy kể cả máy **chưa cài Maven**. | Các script `.bat` gọi `mvnw.cmd`. |
| `automation/suites/` | Chứa các file XML TestNG chia bộ test theo mục đích (`testng.xml`, `testng-smoke.xml`, `testng-e2e.xml`, `testng-web.xml`, `testng-admin.xml`, `testng-security.xml`, `testng-single.xml`). | Được `pom.xml` (qua `-DsuiteXmlFile=...`), `.bat` và `Jenkinsfile` gọi. |
| `automation/scripts/` | Tập hợp các file `.bat` cho Windows giúp bấm chạy nhanh bằng 1 click (tự dò JDK 17, kiểm tra SUT đang chạy, chạy test và tự mở Allure Report). | Gọi `mvnw.cmd` + `suites/*.xml`. |
| `performance/` | Chứa kịch bản kiểm thử tải JMeter (`dafl-loadtest.jmx`), dữ liệu user ảo (`users.csv`) và script chạy nhanh (`run_jmeter.bat`). | Được `Jenkinsfile` & `Jenkinsfile.pt` chạy bằng container `justb4/jmeter:5.5`. |
| `postman/` | Chứa bộ test API (`DAFL_API_Tests.postman_collection.json`, 26 request tuần tự kiểm tra status + response time < 1000ms) và biến môi trường (`DAFL_Local.postman_environment.json`). | Chạy độc lập bằng Postman hoặc Newman CLI. |
| `quality-gate/` | Chứa script `check_performance_gate.sh` (dùng `awk` chạy trên Linux/Jenkins) và `check_performance_gate.py` (Python) để đọc file `.jtl` của JMeter và chấm PASS/FAIL tự động. | Được gọi ở Stage Performance Quality Gate trong `Jenkinsfile` và `Jenkinsfile.pt`. |
| `ci/jenkins/pipelines/` | Chứa 2 pipeline chuyên biệt: `Jenkinsfile.auto` (chỉ chạy Automation) và `Jenkinsfile.pt` (chỉ chạy Performance) để chạy/bảo trì độc lập. | Được khai báo trong `ci/jenkins/quick-setup/jenkins.yaml`. |
| `ci/jenkins/quick-setup/` | Cấu hình dựng Jenkins tự động 100% bằng Docker (`Dockerfile`, `docker-compose.jenkins.yml`, `jenkins.yaml`). | Chạy `docker compose up -d --build` là có ngay Jenkins đủ plugin, Allure và 3 job sẵn sàng. |
| `docs/` | Kho tài liệu: bộ test case chuẩn SRS (`test-cases/*.xlsx`), tài liệu ánh xạ test (`TEST-MAPPING.md`), và sơ đồ `uml/` (Use Case + Activity). | Cơ sở đối chiếu giữa yêu cầu SRS và bộ test tự động. |

---

## 4. Docker, Jenkins, CI/CD, Quality Gate và Gateway là gì?

Đây là phần hội đồng **rất hay hỏi để kiểm tra xem bạn có hiểu thật không hay chỉ copy cấu hình**. Hãy nhớ cách giải thích ngắn gọn, đúng bản chất dưới đây:

### 4.1. Docker & Docker Compose là gì? Dùng làm gì trong đồ án?

- **Khái niệm:** Docker là công nghệ **đóng gói ứng dụng cùng toàn bộ môi trường chạy của nó** (OS tối giản, thư viện, runtime) vào một hộp độc lập gọi là **Container** — giúp giải quyết triệt để câu nói kinh điển *"Trên máy em chạy được mà sang máy thầy bị lỗi"*.
- **Docker Compose** là công cụ dùng 1 file YAML (`docker-compose.yml`) để bật/tắt cùng lúc nhiều container liên kết với nhau qua 1 mạng nội bộ.
- **Cách Docker được dùng trong đồ án này (3 vai trò):**
  1. **Dựng SUT DAFL:** Một lệnh `docker compose up -d` dựng đủ Backend + Frontend Web + Admin + PostgreSQL + Kafka cùng nằm chung mạng `dafl_dafl-network`.
  2. **Dựng Jenkins Server:** File `ci/jenkins/quick-setup/Dockerfile` đóng gói sẵn Jenkins + Docker CLI + 10 plugin + Allure Commandline 2.30.0.
  3. **Chạy Test Runner sạch sẽ và giới hạn tài nguyên (ephemeral containers):**
     - `markhobson/maven-chrome:jdk-17` (giới hạn `--memory=1.2g --cpus=1.5`) để chạy Selenium Chrome Headless → chạy xong `--rm` tự xóa container.
     - `justb4/jmeter:5.5` (giới hạn `--memory=768m --cpus=1.0`) để chạy JMeter Non-GUI → chạy xong tự xóa.
     - Hai thủ thuật kỹ thuật quan trọng trong `Jenkinsfile`:
       - **Mount `/var/run/docker.sock`** (Docker-out-of-Docker): cho phép container Jenkins điều khiển Docker Engine trên máy chủ để khởi chạy container SUT, Selenium và JMeter.
       - **`--volumes-from dafl-jenkins`**: chia sẻ chung thư mục workspace giữa Jenkins và container Selenium/JMeter để Jenkins đọc được file kết quả (`surefire-reports`, `allure-results`, `result.jtl`).

### 4.2. Jenkins & Jenkins as Code (JCasC) là gì?

- **Jenkins** là máy chủ tự động hóa mã nguồn mở đóng vai trò **"nhạc trưởng"** điều phối toàn bộ quy trình CI/CD.
- **Tại sao dự án dùng JCasC (`jenkins.yaml`)?**
  - Bình thường cài Jenkins phải bấm tay hàng chục bước trên web (cài plugin, khai báo đường dẫn Allure, tạo từng Job, dán link GitHub).
  - Trong `ci/jenkins/quick-setup/`, dự án áp dụng **Configuration as Code (Zero-touch)**:
    - `Dockerfile` tự cài sẵn toàn bộ plugin (`git`, `docker-workflow`, `junit`, `allure-jenkins-plugin`, `htmlpublisher`, `configuration-as-code`, `job-dsl`...) và công cụ Allure CLI.
    - `jenkins.yaml` tự cấu hình tài khoản admin, đường dẫn Allure và dùng **Job DSL** tự tạo sẵn 3 Pipeline Job (`DAFL-Pipeline`, `DAFL-Automation`, `DAFL-Performance`).
  - Lợi ích: Chuyển sang bất kỳ máy nào cũng chỉ cần **1 câu lệnh `docker compose up -d --build`** là có hệ thống CI/CD hoàn chỉnh.

### 4.3. CI/CD là gì & Pipeline trong `Jenkinsfile` chạy như thế nào?

- **CI (Continuous Integration — Tích hợp liên tục):** Mỗi khi có code mới, hệ thống tự động lấy code, build và chạy kiểm thử tự động để phát hiện lỗi sớm.
- **CD (Continuous Delivery/Deployment — Triển khai liên tục):** Khi code vượt qua mọi bài kiểm thử và Quality Gate, hệ thống tự động cập nhật bản mới lên môi trường chạy thật.
- **Diễn giải 8 Stage trong `Jenkinsfile`:**
  1. **Stage 1 — Checkout:** Kéo repo Test (`DAFL_DO_AN_TOT_NGHIEP`) và clone repo SUT (`DAFL`) vào thư mục tạm `sut/`.
  2. **Build & Prepare Test Environment:** Build image mới nhất của `backend`, `frontend`, `admin` rồi `docker compose up -d`. Dùng vòng lặp **healthcheck** (gọi `/health` tối đa 180 giây thay vì `sleep` cứng) để đảm bảo SUT thực sự sẵn sàng trước khi test.
  3. **Functional Regression — Web → Admin → E2E & Security:** Chạy **nối tiếp** (không song song, chỉ `mvn clean` ở stage đầu tiên) để không ghi đè thư mục `target/surefire-reports` và `target/allure-results`. Luôn thu thập báo cáo **JUnit** và **Allure** trong khối `post { always }`.
  4. **Stage 3 — Functional Quality Gate:** Quét toàn bộ file XML trong `automation/target/surefire-reports/`. Nếu có bất kỳ `failures > 0` hoặc `errors > 0` → **Abort Pipeline ngay lập tức**.
  5. **Stage 4 — Performance Test:** Chạy JMeter Non-GUI (`-n -t dafl-loadtest.jmx`) trỏ vào `dafl-backend:8080`, ghi dữ liệu thô ra `results/result.jtl` và sinh HTML Dashboard ở `results/dashboard/`.
  6. **Stage 5 — Performance Quality Gate:** Chạy `quality-gate/check_performance_gate.sh` kiểm tra file `result.jtl` theo 2 ngưỡng: `Error Rate <= 2.0%` và `Avg Response Time <= 1000ms`. Không đạt → exit code `2` → **Abort Pipeline**.
  7. **Deploy Production:** Chỉ chạy khi cả 2 Quality Gate đều PASS. Dừng container cũ, khởi tạo container mới, dọn image thừa (`docker image prune -f`).
  8. **Verify Status & `post { always }`:** Kiểm tra `docker compose ps` và luôn dọn sạch các container runner (`dafl-selenium-runner`, `dafl-jmeter-runner`) dù pipeline thành công hay thất bại.

### 4.4. Phân biệt **Quality Gate** và **Gateway** (Rất dễ nhầm khi bảo vệ!)

| Khái niệm | Bản chất | Xuất hiện ở đâu trong dự án DAFL |
|---|---|---|
| **Quality Gate (Cổng chất lượng)** | **Bộ quy tắc chấm đậu/rớt tự động** trong CI/CD để quyết định bản build có đủ tiêu chuẩn đi tiếp / deploy hay không. | 1. **Functional Quality Gate** trong `Jenkinsfile`: 0 test fail, 0 test error.<br>2. **Performance Quality Gate** (`quality-gate/check_performance_gate.sh`): `Error Rate <= 2%` và `Avg RT <= 1000ms`. |
| **Gateway (Cổng truy cập / Cổng giao tiếp)** | Điểm trung gian **định tuyến hoặc kiểm soát truy cập** vào một dịch vụ/hệ thống. | Trong DAFL có 3 ngữ cảnh liên quan đến "cổng":<br>1. **Cổng truy cập tách biệt (Portal Isolation):** Web khách (`:3000`) và Admin (`:3001`) tách riêng, Backend kiểm tra tham số `portal` để chặn đăng nhập chéo (`403`).<br>2. **Network / Reverse Proxy trong Docker:** Nginx phục vụ Frontend và chuyển tiếp request nội bộ tới `dafl-backend:8080` trong mạng `dafl_dafl-network`.<br>3. **Payment Gateway (Cổng thanh toán):** Tích hợp **PayOS** cho thanh toán trực tuyến (test ở chế độ giả lập/demo). |

---

## 5. Cấu trúc bộ test Automation, đọc hiểu code, lệnh chạy & đọc báo cáo

### 5.1. Kiến trúc bộ test 4 tầng (30 lớp test / 343 `@Test` methods)

| Tầng | Suite XML | Số lớp | Số `@Test` | Mục tiêu kiểm thử |
|---|---|---:|---:|---|
| **1. E2E & Sync** | `suites/testng-e2e.xml` | 4 | 24 | Luồng mua hàng đầu-cuối (COD/PayOS), luồng trả hàng 3 bước, đồng bộ Admin → Web và 2 chiều Web ↔ Admin. |
| **2. Web Storefront** | `suites/testng-web.xml` | 11 | 112 | Đăng ký, đăng nhập/quên MK, hồ sơ/địa chỉ, hội viên/điểm, danh mục/tìm kiếm/lọc, chi tiết/đánh giá, giỏ hàng/voucher, checkout, lịch sử/hủy đơn, trang chủ/carousel, thông báo/dark mode/404/footer. |
| **3. Admin Portal** | `suites/testng-admin.xml` | 13 | 152 | Đăng nhập/phiên Admin, hồ sơ, Dashboard KPI, đơn hàng, trả hàng/hoàn tiền, sản phẩm & upload ảnh, danh mục, khuyến mãi, đánh giá, hạng hội viên, khách hàng, nhật ký hệ thống (Audit Log), Design System UI. |
| **4. Security & RBAC** | `suites/testng-security.xml` | 2 | 55 | Cách ly cổng Web/Admin (403), thu hồi phiên ngay khi khóa tài khoản (401→403), chống leo thang đặc quyền & **45 quyền RBAC** trên 12 module. |
| **Smoke** | `suites/testng-smoke.xml` | 1 | 2 | Tập con cực nhanh (`group="smoke"`) kiểm tra sống-chết luồng mua hàng ngay sau deploy. |

### 5.2. Mô hình thiết kế Page Object Model (POM) trong `automation/src`

POM tách biệt rõ **3 lớp** để khi giao diện (UI) thay đổi, chỉ cần sửa 1 chỗ duy nhất mà không phải sửa hàng trăm test case:

```text
automation/src/
├── main/java/vn/dafl/
│   ├── driver/
│   │   └── DriverManager.java       # Quản lý WebDriver theo ThreadLocal (an toàn chạy song song)
│   ├── commons/
│   │   ├── GlobalConstants.java     # Hằng số URL, tài khoản seed, phí ship, thông điệp mong đợi
│   │   ├── BasePage.java            # Hàm thao tác Selenium dùng chung (click, sendKeys, Explicit Wait, dynamic locator)
│   │   ├── BaseTest.java            # @BeforeMethod mở Chrome, @AfterMethod đóng Chrome, helper đăng nhập/tạo user
│   │   ├── ApiHelper.java           # Gọi REST API trực tiếp bằng Java 17 HttpClient (phục vụ Security/Sync/Setup)
│   │   └── TestDataFactory.java     # Sinh email/SĐT duy nhất & tạo dữ liệu test qua API
│   ├── pageUIs/                     # LỚP 1: Chỉ chứa chuỗi Locator (ưu tiên data-testid)
│   │   └── HomePageUI.java, AdminPageUI.java, CartDrawerPageUI.java, ...
│   ├── pageObjects/                 # LỚP 2: Chứa hành động nghiệp vụ trên từng trang (kế thừa BasePage)
│   │   └── HomePageObject.java, AdminPageObject.java, CheckoutPageObject.java, ...
│   └── reportConfig/
│       └── AllureTestListener.java  # TestNG Listener: hễ test FAIL là tự chụp screenshot đính kèm Allure
└── test/java/vn/dafl/tests/         # LỚP 3: Chứa kịch bản kiểm thử (@Test + Assert), KHÔNG chứa locator thô
    ├── e2e/
    ├── web/
    ├── admin/                       # Kế thừa AdminBaseTest (mở cổng :3001 + login Super Admin + assertRbacEndpoint)
    └── security/
```

### 5.3. Cách hoạt động của các lớp cốt lõi (Đọc là hiểu ngay code!)

1. **`DriverManager.java` (ThreadLocal):**
   - Dùng `ThreadLocal<WebDriver>` để mỗi luồng chạy giữ 1 trình duyệt riêng biệt, tránh tranh chấp khi mở rộng chạy song song (parallel execution). `quitDriver()` luôn gọi `DRIVER.remove()` trong `finally` để tránh rò rỉ bộ nhớ (memory leak).
2. **`BasePage.java` (Bao bọc Selenium & Explicit Wait):**
   - Quy ước locator có tiền tố: `css=...`, `xpath=...`, `id=...`, `name=...` → hàm `getByLocator()` tự chuyển thành `By.cssSelector(...)`, `By.xpath(...)`.
   - Hỗ trợ **Dynamic Locator** (`getDynamicLocator`) dùng `String.format` với `%s` — ví dụ 1 dòng `"css=[data-testid='category-pill-%s']"` dùng được cho mọi danh mục.
   - Mọi thao tác `clickToElement` đều gọi **Explicit Wait** (`waitForElementClickable`) trước khi bấm → giảm lỗi flaky do mạng chậm.
   - Hỗ trợ `-Daction.delay.ms=700` khi demo cho hội đồng xem chậm từng bước, còn mặc định `0` trên Jenkins để chạy nhanh nhất.
3. **`BaseTest.java` & `AdminBaseTest.java` (Vòng đời TestNG):**
   - `@BeforeMethod`: Đọc URL từ `-Dapp.url` / biến môi trường `APP_URL`, khởi tạo Chrome (`--headless=new` nếu `-Dheadless=true`), phóng to cửa sổ.
   - `@AfterMethod`: Đóng trình duyệt sau mỗi `@Test` để các test case **hoàn toàn độc lập**, không dùng chung cookie/session bẩn.
4. **`ApiHelper.java` & `TestDataFactory.java` (Hybrid UI + API Testing):**
   - Dùng `java.net.http.HttpClient` tích hợp sẵn của Java 17 (không cần thêm thư viện ngoài) để:
     - Chuẩn bị dữ liệu nhanh (ví dụ Admin tạo sản phẩm qua API rồi dùng Selenium kiểm tra Web hiển thị ngay trong `SyncAdminToWebTest`).
     - Kiểm thử bảo mật/RBAC chính xác bằng HTTP status code (`401`, `403`, `200`) trong `AdminRbac45PermissionsTest`.
5. **`AllureTestListener.java`:**
   - Cài đặt giao diện `ITestListener` của TestNG, đăng ký trong thẻ `<listeners>` của file `testng-*.xml`.
   - Khi bất kỳ `@Test` nào fail, phương thức `onTestFailure()` tự động kích hoạt → ép kiểu driver sang `TakesScreenshot` chụp ảnh màn hình + đính kèm stacktrace vào báo cáo Allure.

### 5.4. Đọc hiểu 1 test case thật trong dự án (mẫu chuẩn AAA)

Mọi test case tốt đều theo cấu trúc **AAA: Arrange (Chuẩn bị) → Act (Thao tác) → Assert (Kiểm chứng)**. Ví dụ trong `E2E_CustomerPurchaseFlowTest.java`:

```java
@Story("Mua hang COD hoan chinh tu Dang ky den Quan ly don")
@Test(groups = {"e2e", "smoke", "web", "p1"}, description = "E2E_01 | ...")
public void E2E_01_fullCodPurchaseAndCancelFlow() {
    // 1. ARRANGE: Sinh email & SĐT duy nhất (không bao giờ trùng lặp) rồi đăng ký + đăng nhập
    String email = TestDataFactory.uniqueEmail("e2e_cod");
    String phone = TestDataFactory.uniquePhone();
    HomePageObject home = registerAndLogin("Khach E2E COD", email, phone, "Dafl@2026");

    // 2. ACT: Tìm sản phẩm -> Thêm giỏ -> Tăng số lượng đủ điều kiện -> Áp mã DAFL10 -> Đặt đơn COD
    home.searchProduct(GlobalConstants.CHEAP_SEED_PRODUCT_KEYWORD);
    ProductCatalogPageObject catalog = new ProductCatalogPageObject();
    catalog.waitForProductsLoaded();
    String productId = catalog.getFirstProductId();
    catalog.addToCart(productId);

    CartDrawerPageObject cart = home.openCart();
    Assert.assertTrue(cart.isItemDisplayed(productId), "San pham phai co trong gio hang");
    cart.applyVoucher(GlobalConstants.VOUCHER_PERCENT_10);

    CheckoutPageObject checkout = new CheckoutPageObject();
    checkout.openCheckoutPage();
    checkout.fillDefaultShippingForm("Khach E2E COD", email, phone);
    checkout.selectCodPayment();
    checkout.submitOrder();

    // 3. ASSERT: Kiểm chứng đặt thành công, sinh mã đơn đúng format và hủy đơn được
    Assert.assertTrue(checkout.isOrderSuccessViewDisplayed(), "Dat don COD phai thanh cong");
    String orderCode = extractOrderDisplayCode(checkout.getOrderSuccessCode());
    Assert.assertNotNull(orderCode, "Phai sinh ma don dang DHyyyyMMdd-NNNN");
}
```

### 5.5. Tổng hợp các câu lệnh chạy & cách đọc kết quả

#### A. Chạy UI Automation (trong thư mục `automation/`)
```powershell
cd automation

# Biên dịch kiểm tra lỗi cú pháp (không chạy trình duyệt)
.\mvnw.cmd test-compile

# Chạy toàn bộ 4 tầng không mở cửa sổ Chrome (Headless)
.\mvnw.cmd test -Dheadless=true

# Chạy từng suite riêng kèm hiển thị Chrome chậm 700ms (để demo bảo vệ)
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-smoke.xml -Dheadless=false -Daction.delay.ms=700
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-e2e.xml -Dheadless=false
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-web.xml -Dheadless=false
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-admin.xml -Dheadless=false
.\mvnw.cmd test -DsuiteXmlFile=suites/testng-security.xml -Dheadless=true

# Chạy riêng 1 lớp test hoặc 1 method (dùng Surefire -Dtest)
.\mvnw.cmd test -Dtest=LoginForgotPasswordTest -Dheadless=false

# Sinh và mở báo cáo Allure trên trình duyệt
.\mvnw.cmd allure:serve
```

- **Đọc kết quả Automation:**
  - Trên console Maven: xem dòng `Tests run: X, Failures: Y, Errors: Z, Skipped: W`.
  - File chi tiết cho Jenkins: `automation/target/surefire-reports/*.xml`.
  - Báo cáo trực quan **Allure Report**: xem biểu đồ Pass/Fail/Broken/Skipped, nhóm theo **Behaviors (Epic → Feature → Story)** và bấm vào từng test fail để xem **ảnh chụp màn hình + thông báo lỗi**.

#### B. Chạy API Test (Postman / Newman)
- Mở Postman → Import `postman/DAFL_API_Tests.postman_collection.json` và `postman/DAFL_Local.postman_environment.json` → chọn Environment **DAFL Local** → bấm **Run Collection**.
- Hoặc chạy dòng lệnh:
  ```bash
  newman run postman/DAFL_API_Tests.postman_collection.json -e postman/DAFL_Local.postman_environment.json
  ```

#### C. Chạy Performance Test (JMeter) & Quality Gate
```powershell
# Chạy 20 người dùng ảo trong 600 giây (hoặc demo nhanh: 10 user trong 60 giây)
performance\run_jmeter.bat 10 60
```
- **Đọc JMeter HTML Dashboard (`index.html`):**
  - **APDEX & Statistics Table:** chú ý 4 cột quan trọng nhất khi trình bày hội đồng:
    1. `Samples`: Tổng số request đã gửi.
    2. `Error %`: Tỷ lệ request lỗi (yêu cầu `<= 2%`).
    3. `Average` & `95th pct (P95)`: Thời gian phản hồi trung bình (yêu cầu `<= 1000ms`) và phân vị 95%.
    4. `Throughput`: Số request hệ thống xử lý được mỗi giây (req/s).
- **Chạy Quality Gate kiểm định file `.jtl`:**
  ```bash
  ./quality-gate/check_performance_gate.sh <duong-dan-file.jtl> 2.0 1000.0
  ```

#### D. Chạy Jenkins CI/CD
```bash
cd ci/jenkins/quick-setup
docker compose -f docker-compose.jenkins.yml up -d --build
```
Mở `http://localhost:8080` → chọn `DAFL-Pipeline` → **Build Now** → quan sát từng Stage chuyển xanh/đỏ trên **Stage View**.

---

## 6. Lộ trình kiến thức cần học để hiểu sâu code dự án

Bạn **không cần học dàn trải** — chỉ cần tập trung đúng 6 nhóm kiến thức dưới đây (khoảng 3–5 ngày ôn tập là nắm chắc toàn bộ code):

| # | Chủ đề | Kiến thức cốt lõi cần nắm | Mở file nào trong dự án để học ngay |
|---|---|---|---|
| 1 | **Java OOP cơ bản** | Kế thừa (`extends`, `abstract class`), đóng gói (`private/protected/public`), `static final`, xử lý chuỗi (`String.format`, regex), `try/catch/finally`, `ThreadLocal`, `HttpClient` của Java 17. | `BaseTest.java`, `DriverManager.java`, `GlobalConstants.java`, `ApiHelper.java` |
| 2 | **Selenium WebDriver 4** | `WebDriver`, `WebElement`, Locator (`cssSelector`, `xpath`, đặc biệt thuộc tính `data-testid`), **Explicit Wait** (`WebDriverWait` + `ExpectedConditions`), `JavascriptExecutor`, `TakesScreenshot`, `ChromeOptions` (`--headless=new`). | `BasePage.java`, `HomePageUI.java`, `HomePageObject.java` |
| 3 | **TestNG & POM + Allure** | Vòng đời Annotation (`@BeforeMethod`, `@AfterMethod`, `@Test`, `groups`, `description`, `@Parameters`), `Assert.assertEquals / assertTrue`, file `testng.xml`, `ITestListener`, `@Epic/@Feature/@Story`. | `automation/suites/testng.xml`, `AllureTestListener.java`, `E2E_CustomerPurchaseFlowTest.java` |
| 4 | **Maven** | Cấu trúc `pom.xml` (`dependencies`, `properties`, `maven-surefire-plugin`), truyền tham số hệ thống bằng `-DtenBien=giaTri`, ý nghĩa `mvn clean test` vs `mvn test`. | `automation/pom.xml` |
| 5 | **REST API & JMeter** | HTTP Method (`GET/POST/PUT/DELETE`), Status Code (`200/201/400/401/403/404/500`), xác thực **JWT Bearer Token**. Trong JMeter: `Thread Group` (threads, ramp-up, duration), `HTTP Request`, `JSON Extractor` (lấy `jwtToken`), `Response Assertion`, chạy Non-GUI (`-n -t -l -e -o`). | `postman/DAFL_API_Tests.postman_collection.json`, `performance/dafl-loadtest.jmx`, `quality-gate/check_performance_gate.sh` |
| 6 | **Docker & Jenkins CI/CD** | Khái niệm Image vs Container, `Dockerfile`, `docker-compose.yml`, Docker Network, Volume. Trong Jenkins: Declarative Pipeline (`pipeline`, `stages`, `stage`, `steps`, `post { always/success/failure }`), JCasC (`jenkins.yaml`). | `Jenkinsfile`, `ci/jenkins/quick-setup/Dockerfile`, `docker-compose.jenkins.yml`, `jenkins.yaml` |

---

## 7. Bộ câu hỏi hội đồng hay hỏi & gợi ý trả lời

### Câu 1: Vì sao em tách thành 2 repository (`DAFL` và `DAFL_DO_AN_TOT_NGHIEP`)?
> **Trả lời:** Em áp dụng mô hình **kiểm thử hộp đen (Black-box Testing)** và độc lập giữa đội phát triển (Dev) với đội kiểm thử (QA). Repo `DAFL` đóng vai trò là SUT. Khi Jenkins chạy, pipeline clone SUT mới nhất vào thư mục tạm `sut/`, dựng container rồi chạy bộ test từ repo kiểm thử bên ngoài. Cách này đảm bảo bộ test không phụ thuộc hay sửa đổi mã nguồn sản phẩm.

### Câu 2: Tại sao em chọn mô hình Page Object Model (POM)?
> **Trả lời:** POM tách biệt 3 lớp: `pageUIs` (chứa locator), `pageObjects` (chứa hành động nghiệp vụ) và `tests` (chứa kịch bản và assertion). Khi Frontend thay đổi giao diện (ví dụ đổi tên nút), em chỉ cần sửa 1 dòng trong `pageUIs` thay vì sửa hàng chục file test, giúp mã nguồn dễ bảo trì và tái sử dụng cao.

### Câu 3: Tại sao dự án ưu tiên dùng `data-testid` thay vì XPath tuyệt đối hay class CSS?
> **Trả lời:** Class CSS hoặc cấu trúc HTML rất dễ thay đổi khi chỉnh sửa giao diện, làm test bị hỏng giả (flaky). Thuộc tính `data-testid` được đặt riêng cho mục đích kiểm thử nên ổn định, ngắn gọn và tìm phần tử nhanh hơn bằng CSS Selector.

### Câu 4: Em xử lý vấn đề đợi trang tải (Wait) trong Selenium như thế nào? Tại sao không dùng `Thread.sleep()` khắp nơi?
> **Trả lời:** `Thread.sleep()` bắt buộc chờ cứng dù phần tử đã hiện, làm chậm toàn bộ bộ test hoặc vẫn lỗi nếu mạng chậm hơn thời gian sleep. Trong `BasePage.java`, em dùng **Explicit Wait** (`WebDriverWait` kết hợp `ExpectedConditions.visibilityOfElementLocated` / `elementToBeClickable`) để chỉ chờ đúng lúc phần tử sẵn sàng. Tham số `-Daction.delay.ms` chỉ bật khi demo trực quan, còn trên CI mặc định bằng `0`.

### Câu 5: `DriverManager` dùng `ThreadLocal<WebDriver>` để làm gì?
> **Trả lời:** Để mỗi luồng (thread) thực thi test sở hữu một thực thể `WebDriver` độc lập, tránh xung đột khi mở rộng chạy song song nhiều trình duyệt. Sau mỗi test method, `@AfterMethod` gọi `quitDriver()` để đóng trình duyệt và `DRIVER.remove()` tránh rò rỉ bộ nhớ.

### Câu 6: Em đảm bảo các test case chạy độc lập và không bị lỗi trùng dữ liệu bằng cách nào?
> **Trả lời:** Có 3 cơ chế: (1) Mỗi `@Test` mở một trình duyệt sạch ở `@BeforeMethod` và đóng ở `@AfterMethod`; (2) Dùng `TestDataFactory` sinh email/SĐT duy nhất theo timestamp (`uniqueEmail`, `uniquePhone`) nên chạy lặp bao nhiêu lần cũng không trùng dữ liệu cũ; (3) Các test chỉnh sửa dữ liệu seed (như sửa hồ sơ, khóa tài khoản, cộng điểm) đều có bước khôi phục lại trạng thái ban đầu sau khi kiểm chứng.

### Câu 7: Tại sao trong `Jenkinsfile`, các stage Web, Admin, E2E & Security chạy nối tiếp mà không chạy song song?
> **Trả lời:** Vì các stage dùng chung một workspace `automation/target/`. Nếu chạy song song hoặc stage sau chạy lại `mvn clean`, các file kết quả trong `target/surefire-reports` và `target/allure-results` sẽ bị xóa hoặc ghi đè lẫn nhau. Chạy nối tiếp (chỉ `mvn clean` ở stage Web đầu tiên) giúp giữ nguyên toàn bộ kết quả của cả 4 tầng cho **Functional Quality Gate** và báo cáo **Allure** tổng hợp phía sau.

### Câu 8: Em kiểm thử 45 quyền RBAC như thế nào? Tại sao lại kết hợp cả API (`ApiHelper`) trong bộ Selenium?
> **Trả lời:** Nếu chỉ kiểm thử 45 quyền qua giao diện UI thì chỉ kiểm tra được việc "ẩn nút", chưa chứng minh được Backend thực sự chặn truy cập trái phép. Em viết hàm `assertRbacEndpoint()` trong `AdminBaseTest` kết hợp `ApiHelper` để gọi thẳng từng endpoint với 2 token: token đủ quyền (Super Admin → không được bị 403) và token thiếu quyền (Customer/Staff không được cấp quyền → bắt buộc trả `403`/`401`). Cách kết hợp Hybrid UI + API này vừa nhanh vừa kiểm chứng bảo mật ở tầng gốc.

### Câu 9: Quality Gate là gì? Căn cứ nào em đặt ngưỡng `Error Rate <= 2%` và `Avg Response Time <= 1000ms`?
> **Trả lời:** Quality Gate là cổng kiểm duyệt chất lượng tự động trong CI/CD: nếu không đạt tiêu chuẩn, pipeline lập tức dừng và chặn deploy. Ngưỡng `Avg Response Time <= 1000ms` (1 giây) dựa trên tiêu chuẩn trải nghiệm người dùng web (ngưỡng giữ mạch suy nghĩ liền mạch, trên 1 giây người dùng bắt đầu cảm nhận độ trễ), còn `Error Rate <= 2%` là ngưỡng chấp nhận tối đa cho các ngoại lệ mạng/tải cao thông thường trong môi trường thử nghiệm thương mại điện tử.

### Câu 10: Khi test trong Jenkins bị FAIL thì em kiểm tra lỗi bằng cách nào?
> **Trả lời:** Em có 3 tầng truy vết: (1) Xem **Stage View** để biết dừng ở stage nào (Build, Functional Gate hay Performance Gate); (2) Xem **Test Result (JUnit)** và **Allure Report** — trong đó `AllureTestListener` đã tự động đính kèm **ảnh chụp màn hình đúng thời điểm lỗi** và stacktrace Java; (3) Với hiệu năng, mở **JMeter Performance Dashboard** và tải file `result.jtl` trong Build Artifacts để xem endpoint nào chậm hoặc lỗi.

### Câu 11: Docker trong Jenkins của em hoạt động theo cơ chế nào (DinD hay DooD)?
> **Trả lời:** Dự án dùng **Docker-out-of-Docker (DooD)**: cài Docker CLI trong container Jenkins và mount socket `/var/run/docker.sock` từ máy chủ vào. Nhờ vậy Jenkins dùng trực tiếp Docker Engine của máy host để tạo các container SUT, Selenium và JMeter ngang hàng nhau, chia sẻ mạng `dafl_dafl-network`, nhẹ hơn và ít lỗi hơn Docker-in-Docker (DinD).

### Câu 12: Hạn chế hiện tại và hướng phát triển tiếp theo của đồ án là gì?
> **Trả lời (thể hiện tư duy kỹ sư trưởng thành):**
> - *Hạn chế:* Hiện mới kiểm thử chủ yếu trên Chrome ở môi trường Docker local; dữ liệu test của một số kịch bản phụ thuộc dữ liệu seed sẵn; chưa tích hợp cảnh báo tự động qua Slack/Email khi build fail.
> - *Hướng phát triển:* (1) Mở rộng **Cross-browser Testing** (Chrome + Firefox + Edge) qua **Selenium Grid** để chạy song song rút ngắn thời gian pipeline; (2) Tích hợp chạy tự động bộ Postman/Newman vào 1 stage riêng trong `Jenkinsfile`; (3) Tích hợp thông báo kết quả tự động qua Telegram/Slack và kiểm thử bảo mật OWASP ZAP.
