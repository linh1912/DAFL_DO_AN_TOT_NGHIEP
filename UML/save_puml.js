const fs = require('fs');
const path = require('path');

const baseDir = path.join(__dirname, '..', 'UML');
const useCaseDir = path.join(baseDir, 'UseCase');
const actDir = path.join(baseDir, 'Activity');

if (!fs.existsSync(useCaseDir)) fs.mkdirSync(useCaseDir, { recursive: true });
if (!fs.existsSync(actDir)) fs.mkdirSync(actDir, { recursive: true });

// --- 1. PLANTUML FILES ---
const pumlFiles = {
  'UseCase_TongQuan.puml': `@startuml UseCase_TongQuan
left to right direction
skinparam packageStyle rectangle
skinparam roundcorner 12
skinparam monochrome false
skinparam shadowing false
skinparam defaultFontName Segoe UI, Arial
skinparam defaultFontSize 13

actor "Khách vãng lai" as Guest #E8F0FE
actor "Khách hàng" as Customer #E8F0FE
actor "Quản trị viên" as Admin #FCE8E6
actor "Cổng PayOS" as PayOS #E6F4EA

Guest <|-- Customer : Kế thừa

rectangle "Hệ thống Bán hàng Trực tuyến DAFL" {
  package "Phân hệ Tài khoản & Phân quyền" {
    usecase "Đăng ký tài khoản" as UC_Register
    usecase "Đăng nhập hệ thống" as UC_Login
    usecase "Quên & Khôi phục mật khẩu" as UC_Forgot
    usecase "Quản lý hồ sơ & sổ địa chỉ" as UC_Profile
  }

  package "Phân hệ Cửa hàng & Mua sắm" {
    usecase "Tìm kiếm & xem sản phẩm" as UC_Search
    usecase "Quản lý giỏ hàng" as UC_Cart
    usecase "Đặt hàng & Áp mã ưu đãi" as UC_Checkout
    usecase "Thanh toán trực tuyến VietQR" as UC_PayOS
    usecase "Theo dõi & Hủy đơn hàng" as UC_OrderTrack
    usecase "Đánh giá & Bình luận sản phẩm" as UC_Review
    usecase "Tích điểm & Hạng hội viên" as UC_Loyalty
  }

  package "Phân hệ Quản trị (Admin Portal)" {
    usecase "Xem báo cáo tổng quan & doanh thu" as UC_Dashboard
    usecase "Quản lý danh mục & sản phẩm" as UC_AdminProduct
    usecase "Quản lý đơn hàng & Trạng thái" as UC_AdminOrder
    usecase "Quản lý mã khuyến mãi (Voucher)" as UC_AdminVoucher
    usecase "Quản lý khách hàng & Điểm thưởng" as UC_AdminCustomer
    usecase "Xử lý trả hàng & Hoàn tiền" as UC_AdminReturn
    usecase "Xem nhật ký hệ thống (Audit Log)" as UC_AuditLog
  }
}

Guest --> UC_Search
Guest --> UC_Register
Guest --> UC_Login
Guest --> UC_Forgot
Guest --> UC_Cart

Customer --> UC_Profile
Customer --> UC_Checkout
Customer --> UC_PayOS
Customer --> UC_OrderTrack
Customer --> UC_Review
Customer --> UC_Loyalty

Admin --> UC_Login
Admin --> UC_Dashboard
Admin --> UC_AdminProduct
Admin --> UC_AdminOrder
Admin --> UC_AdminVoucher
Admin --> UC_AdminCustomer
Admin --> UC_AdminReturn
Admin --> UC_AuditLog

UC_PayOS <--> PayOS : Đồng bộ Webhook
@enduml`,

  'UseCase_Web.puml': `@startuml UseCase_Web
left to right direction
skinparam packageStyle rectangle
skinparam roundcorner 10
skinparam shadowing false
skinparam defaultFontName Segoe UI, Arial
skinparam defaultFontSize 13

actor "Khách vãng lai" as Guest #E8F0FE
actor "Khách hàng" as Customer #E8F0FE
actor "Hệ thống PayOS" as PayOS #E6F4EA

Guest <|-- Customer : Kế thừa

rectangle "Phân hệ Cửa hàng trực tuyến (DAFL Web Store)" {
  usecase "Đăng ký tài khoản" as UC_Register
  usecase "Đăng nhập tài khoản" as UC_Login
  usecase "Quên mật khẩu" as UC_Forgot
  usecase "Xác thực thông tin (JWT)" as UC_AuthValidate

  usecase "Tìm kiếm & Xem sản phẩm" as UC_Search
  usecase "Lọc theo danh mục & Giá" as UC_Filter
  usecase "Sắp xếp kết quả" as UC_Sort
  usecase "Xem chi tiết & Đánh giá" as UC_Detail

  usecase "Quản lý giỏ hàng" as UC_Cart
  usecase "Kiểm tra tồn kho khả dụng" as UC_CheckStock
  usecase "Gộp giỏ hàng vãng lai vào tài khoản" as UC_MergeCart

  usecase "Đặt hàng (Checkout)" as UC_Checkout
  usecase "Áp dụng mã giảm giá" as UC_Voucher
  usecase "Sử dụng điểm hội viên" as UC_Points

  usecase "Thanh toán qua PayOS" as UC_PayOS
  usecase "Tạo mã VietQR & Link thanh toán" as UC_GenQR
  usecase "Xác minh Webhook (HMAC-SHA256)" as UC_VerifyWebhook

  usecase "Theo dõi & Hủy đơn hàng" as UC_TrackOrder
  usecase "Xem lịch sử trạng thái" as UC_History
  usecase "Yêu cầu trả hàng & hoàn tiền" as UC_ReturnRequest

  usecase "Đánh giá sản phẩm đã mua" as UC_Review
  usecase "Xem thông tin hội viên & tích điểm" as UC_Loyalty
}

Guest --> UC_Register
Guest --> UC_Login
Guest --> UC_Search
Guest --> UC_Cart

Customer --> UC_Checkout
Customer --> UC_PayOS
Customer --> UC_TrackOrder
Customer --> UC_Review
Customer --> UC_Loyalty

UC_Login ..> UC_AuthValidate : <<include>>
UC_Forgot .> UC_Login : <<extend>>

UC_Search ..> UC_Filter : <<include>>
UC_Search ..> UC_Sort : <<include>>
UC_Detail .> UC_Search : <<extend>>

UC_Cart ..> UC_CheckStock : <<include>>
UC_MergeCart .> UC_Cart : <<extend>>

UC_Checkout ..> UC_CheckStock : <<include>>
UC_Checkout ..> UC_Voucher : <<include>>
UC_Points .> UC_Checkout : <<extend>>

UC_PayOS ..> UC_GenQR : <<include>>
UC_PayOS ..> UC_VerifyWebhook : <<include>>
UC_VerifyWebhook <-- PayOS : Webhook Callback

UC_TrackOrder ..> UC_History : <<include>>
UC_ReturnRequest .> UC_TrackOrder : <<extend>>
@enduml`,

  'UseCase_Admin.puml': `@startuml UseCase_Admin
left to right direction
skinparam packageStyle rectangle
skinparam roundcorner 10
skinparam shadowing false
skinparam defaultFontName Segoe UI, Arial
skinparam defaultFontSize 13

actor "Quản trị viên (SuperAdmin)" as Admin #FCE8E6

rectangle "Phân hệ Quản trị (DAFL Admin Portal)" {
  usecase "Đăng nhập trang quản trị" as UC_AdminLogin
  usecase "Xem tổng quan & Báo cáo doanh thu" as UC_Dashboard
  
  usecase "Quản lý sản phẩm" as UC_Product
  usecase "Tải ảnh sản phẩm (Upload Image)" as UC_Upload
  usecase "Kiểm tra trạng thái trước khi xóa" as UC_CheckActive
  
  usecase "Quản lý danh mục" as UC_Category
  
  usecase "Quản lý đơn hàng" as UC_Order
  usecase "Đổi trạng thái theo máy trạng thái" as UC_ChangeStatus
  usecase "Ghi nhận mã vận đơn & Vận chuyển" as UC_ShippingCode
  usecase "Hủy đơn & Nhập lý do bắt buộc" as UC_CancelOrder
  usecase "Ghi nhận thu tiền COD" as UC_ConfirmCOD

  usecase "Quản lý mã khuyến mãi (Voucher)" as UC_Voucher
  usecase "Kích hoạt / Tắt mã khẩn cấp" as UC_ToggleVoucher
  usecase "Theo dõi lượt sử dụng Voucher" as UC_VoucherReport

  usecase "Quản lý khách hàng & Hội viên" as UC_Customer
  usecase "Xử lý trả hàng & Ghi nhận hoàn tiền" as UC_Return
  usecase "Xem nhật ký hệ thống (Audit Log)" as UC_AuditLog
}

Admin --> UC_AdminLogin
Admin --> UC_Dashboard
Admin --> UC_Product
Admin --> UC_Category
Admin --> UC_Order
Admin --> UC_Voucher
Admin --> UC_Customer
Admin --> UC_Return
Admin --> UC_AuditLog

UC_Product ..> UC_Upload : <<include>>
UC_Product ..> UC_CheckActive : <<include>>

UC_Order ..> UC_ChangeStatus : <<include>>
UC_ShippingCode .> UC_ChangeStatus : <<extend>>
UC_ConfirmCOD .> UC_ChangeStatus : <<extend>>
UC_CancelOrder .> UC_Order : <<extend>>

UC_ToggleVoucher .> UC_Voucher : <<extend>>
UC_Voucher ..> UC_VoucherReport : <<include>>
@enduml`,

  'Activity_DangNhap.puml': `@startuml Activity_DangNhap
|Người dùng|
start
:Mở trang đăng nhập;
:Nhập Email và Mật khẩu;
:Bấm nút "Đăng nhập";

|Giao diện Web / Frontend|
:Kiểm tra tính hợp lệ form nhập liệu;
if (Dữ liệu hợp lệ?) then (Sai)
  :Hiển thị thông báo lỗi trường nhập;
  stop
else (Đúng)
  :Gửi request POST /api/auth/login;
endif

|Máy chủ Backend / API|
:Tiếp nhận request đăng nhập;
:Truy vấn tài khoản theo Email;

|Cơ sở dữ liệu PostgreSQL|
:Thực thi SELECT thông tin người dùng;
:Trả dữ liệu User và PasswordHash;

|Máy chủ Backend / API|
if (Tài khoản tồn tại & không bị khóa?) then (Không)
  :Trả về lỗi 400 Bad Request;
  |Giao diện Web / Frontend|
  :Hiển thị thông báo "Email hoặc mật khẩu không chính xác";
  stop
else (Có)
  |Máy chủ Backend / API|
  :Xác thực mật khẩu với BCrypt;
  if (Mật khẩu trùng khớp?) then (Không)
    :Trả về lỗi 401 Unauthorized;
    |Giao diện Web / Frontend|
    :Hiển thị "Mật khẩu không đúng";
    stop
  else (Đúng)
    |Máy chủ Backend / API|
    :Tạo JWT Token (Role, UserId, Expire=1h);
    :Ghi log đăng nhập thành công;
    :Trả về 200 OK kèm JWT Token & User Profile;
  endif
endif

|Giao diện Web / Frontend|
:Lưu JWT Token vào LocalStorage;
:Cập nhật trạng thái người dùng trong Redux/Context;
if (Vai trò tài khoản?) then (SuperAdmin)
  :Điều hướng sang Cổng quản trị Admin (:3001);
else (Customer)
  :Điều hướng về Trang chủ / Giỏ hàng (:3000);
endif

|Người dùng|
:Nhìn thấy giao diện đã đăng nhập;
stop
@enduml`,

  'Activity_GioHang.puml': `@startuml Activity_GioHang
|Khách hàng|
start
:Duyệt danh sách hoặc chi tiết sản phẩm;
:Chọn số lượng mua;
:Bấm "Thêm vào giỏ hàng";

|Giao diện Web / Frontend|
:Kiểm tra số lượng > 0;
if (Số lượng hợp lệ?) then (Không)
  :Hiển thị thông báo "Số lượng phải lớn hơn 0";
  stop
else (Có)
  if (Đã đăng nhập?) then (Chưa)
    :Lưu/cập nhật giỏ hàng tạm (localStorage);
    :Cập nhật số đếm Badge giỏ hàng;
    :Hiển thị Toast "Đã thêm vào giỏ hàng";
    stop
  else (Đã đăng nhập)
    :Gửi request POST /api/cart/items (productId, quantity);
  endif
endif

|Máy chủ Backend / API|
:Xác thực JWT Token người dùng;
:Truy vấn sản phẩm và tồn kho;

|Cơ sở dữ liệu PostgreSQL|
:SELECT Product WHERE Id = productId;
:Trả về thông tin sản phẩm và Stock, ReservedStock;

|Máy chủ Backend / API|
:Tính tồn kho khả dụng = Stock - ReservedStock;
if (Tồn kho khả dụng >= quantity?) then (Không)
  :Trả về lỗi 400 "Sản phẩm đã hết hàng hoặc không đủ tồn kho";
  |Giao diện Web / Frontend|
  :Hiển thị cảnh báo vượt tồn kho;
  stop
else (Đủ hàng)
  |Máy chủ Backend / API|
  :Truy vấn giỏ hàng hiện tại của UserId;
  |Cơ sở dữ liệu PostgreSQL|
  :SELECT CartItems WHERE UserId = userId;
  |Máy chủ Backend / API|
  if (Sản phẩm đã có trong giỏ?) then (Có)
    :Cộng dồn số lượng mới;
  else (Chưa)
    :Tạo mới CartItem;
  endif
  :Lưu giỏ hàng vào Database;
  |Cơ sở dữ liệu PostgreSQL|
  :COMMIT thay đổi giỏ hàng;
  |Máy chủ Backend / API|
  :Tính lại tổng tiền giỏ hàng;
  :Trả về 200 OK kèm dữ liệu Cart cập nhật;
endif

|Giao diện Web / Frontend|
:Cập nhật Redux Cart State;
:Cập nhật Badge số lượng trên Header;
:Mở Drawer / Popover giỏ hàng thông báo thành công;

|Khách hàng|
:Xem giỏ hàng đã có sản phẩm mới;
stop
@enduml`,

  'Activity_DatHang.puml': `@startuml Activity_DatHang
|Khách hàng|
start
:Mở trang thanh toán (Checkout);
:Nhập thông tin giao hàng (họ tên, SĐT, địa chỉ);
:Chọn hình thức thanh toán COD;
:Nhập mã giảm giá Voucher (tùy chọn);
:Bấm nút "Đặt hàng";

|Giao diện Web / Frontend|
:Kiểm tra form validation (SĐT 10 số, địa chỉ >= 5 ký tự);
if (Form hợp lệ?) then (Không)
  :Báo lỗi trường dữ liệu màu đỏ;
  stop
else (Hợp lệ)
  :Hiển thị trạng thái Loading;
  :Gửi request POST /api/orders/checkout;
endif

|Máy chủ Backend / API|
:Xác thực JWT Token;
:Bắt đầu Database Transaction;

|Cơ sở dữ liệu PostgreSQL|
:SELECT CartItems và khóa dòng kiểm tra;
:SELECT Products kiểm tra tồn kho vật lý;

|Máy chủ Backend / API|
if (Tất cả sản phẩm đủ tồn kho?) then (Không)
  :Rollback Transaction;
  :Trả về lỗi 400 "Sản phẩm trong giỏ đã hết hàng";
  |Giao diện Web / Frontend|
  :Hiển thị cảnh báo hết hàng cho người dùng;
  stop
else (Đủ tồn kho)
  |Máy chủ Backend / API|
  if (Có áp dụng Voucher?) then (Có)
    :Kiểm tra điều kiện đơn tối thiểu & hạn dùng;
    :Tính số tiền giảm giá;
    :Tăng UsedCount của Voucher;
  endif
  :Tính phí ship (0đ nếu >= 299K, ngược lại 25K);
  :Tính tổng thanh toán = Tiền hàng - Giảm giá + Phí ship;
  :Sinh mã đơn hàng DH{yyyyMMdd}-{NNNN};
  :Trừ tồn kho vật lý của từng sản phẩm;
  :Tạo Order ở trạng thái "Chờ xác nhận";
  :Xóa các CartItem đã đặt khỏi giỏ hàng;
  
  |Cơ sở dữ liệu PostgreSQL|
  :INSERT Order & OrderItems;
  :UPDATE Product.Stock = Stock - Quantity;
  :DELETE CartItems WHERE UserId = userId;
  :COMMIT Transaction;
  
  |Máy chủ Backend / API|
  :Gửi sự kiện OrderCreated vào Kafka;
  :Trả về 201 Created kèm OrderCode & thông tin đơn;
endif

|Giao diện Web / Frontend|
:Xóa giỏ hàng trong Local State;
:Chuyển hướng sang trang "Đơn hàng của tôi";
:Hiển thị Toast "Đặt hàng thành công!";

|Khách hàng|
:Xem mã đơn hàng và trạng thái "Chờ xác nhận";
stop
@enduml`,

  'Activity_QuanLySanPham.puml': `@startuml Activity_QuanLySanPham
|Quản trị viên (SuperAdmin)|
start
:Mở menu "Quản lý sản phẩm" trên Admin Portal;
:Bấm nút "+ Thêm sản phẩm mới";
:Nhập tên SP, chọn danh mục, giá bán, tồn kho;
:Tải ảnh sản phẩm lên;
:Bấm nút "Lưu sản phẩm";

|Giao diện Web / Frontend|
:Kiểm tra dữ liệu bắt buộc và định dạng ảnh (<= 5MB);
if (Form hợp lệ?) then (Không)
  :Hiển thị lỗi validation trên modal;
  stop
else (Hợp lệ)
  :Gửi request POST /api/admin/products (Multipart/Form-Data);
endif

|Máy chủ Backend / API|
:Xác thực JWT Token vai trò SuperAdmin;
if (Quyền hợp lệ?) then (Không)
  :Trả về lỗi 403 Forbidden;
  |Giao diện Web / Frontend|
  :Hiển thị thông báo "Bạn không có quyền thực hiện";
  stop
else (Hợp lệ)
  |Máy chủ Backend / API|
  :Tạo Slug chuẩn SEO từ tên sản phẩm;
  :Sinh mã sản phẩm tự động SP-xxxx (nếu để trống);
  :Kiểm tra trùng mã hoặc slug trong Database;
  
  |Cơ sở dữ liệu PostgreSQL|
  :SELECT COUNT(*) FROM Products WHERE Code=code OR Slug=slug;
  
  |Máy chủ Backend / API|
  if (Mã hoặc Slug đã tồn tại?) then (Trùng lặp)
    :Trả về lỗi 400 "Mã hoặc slug sản phẩm đã tồn tại";
    |Giao diện Web / Frontend|
    :Hiển thị thông báo trùng mã sản phẩm;
    stop
  else (Hợp lệ)
    |Máy chủ Backend / API|
    :Lưu file ảnh vào thư mục /uploads/products;
    :Tạo Entity Product mới với trạng thái IsActive = true;
    :Ghi log hành động vào AuditLog;
    
    |Cơ sở dữ liệu PostgreSQL|
    :INSERT INTO Products;
    :INSERT INTO AuditLogs;
    :COMMIT;
    
    |Máy chủ Backend / API|
    :Trả về 201 Created kèm dữ liệu Product mới;
  endif
endif

|Giao diện Web / Frontend|
:Đóng modal/drawer thêm sản phẩm;
:Tải lại danh sách sản phẩm trên Data Table;
:Hiển thị Toast thông báo "Thêm sản phẩm thành công!";

|Quản trị viên (SuperAdmin)|
:Thấy sản phẩm mới hiển thị trên đầu bảng;
stop
@enduml`,

  'Activity_QuanLyDonHang.puml': `@startuml Activity_QuanLyDonHang
|Quản trị viên (SuperAdmin)|
start
:Mở menu "Quản lý đơn hàng";
:Tìm kiếm và bấm xem chi tiết đơn hàng;

|Giao diện Web / Frontend|
:Gửi GET /api/admin/orders/{id};

|Máy chủ Backend / API|
:Truy vấn chi tiết đơn hàng và OrderStatusHistory;

|Cơ sở dữ liệu PostgreSQL|
:SELECT Order, OrderItems, StatusHistory;

|Máy chủ Backend / API|
:Trả về dữ liệu chi tiết đơn hàng;

|Giao diện Web / Frontend|
:Hiển thị chi tiết đơn và các nút chuyển trạng thái cho phép;

|Quản trị viên (SuperAdmin)|
:Chọn chuyển trạng thái mới;
if (Trạng thái chọn là "Đang giao"?) then (Có)
  :Nhập Đơn vị vận chuyển và Mã vận đơn;
else if (Chọn "Hủy đơn"?) then (Có)
  :Nhập lý do hủy bắt buộc;
endif
:Bấm nút "Xác nhận chuyển trạng thái";

|Giao diện Web / Frontend|
:Gửi PUT /api/admin/orders/{id}/status;

|Máy chủ Backend / API|
:Xác thực quyền SuperAdmin;
:Kiểm tra quy tắc Máy trạng thái (State Machine):
- Chờ xác nhận -> Đã xác nhận -> Đang chuẩn bị -> Đang giao -> Đã giao -> Hoàn thành;
if (Chuyển trạng thái hợp lệ?) then (Không hợp lệ)
  :Trả về lỗi 400 "Chuyển trạng thái không hợp lệ";
  |Giao diện Web / Frontend|
  :Hiển thị thông báo lỗi quy tắc;
  stop
else (Hợp lệ)
  |Máy chủ Backend / API|
  :Bắt đầu DB Transaction;
  :Cập nhật trạng thái mới cho Order;
  :Thêm bản ghi vào OrderStatusHistory;
  
  if (Đổi sang "Đã giao" & Đơn COD?) then (Đúng)
    :Ghi nhận thanh toán tiền mặt COD;
  else if (Đổi sang "Đã hủy"?) then (Đúng)
    :Hoàn lại tồn kho vật lý (Stock = Stock + Qty);
    :Hoàn lại điểm thưởng và lượt Voucher (nếu có);
  else if (Đổi sang "Hoàn thành"?) then (Đúng)
    :Cộng điểm tích lũy hội viên cho khách hàng;
  endif

  |Cơ sở dữ liệu PostgreSQL|
  :UPDATE Orders;
  :INSERT OrderStatusHistory;
  :COMMIT Transaction;

  |Máy chủ Backend / API|
  :Gửi sự kiện trạng thái vào Kafka;
  :Trả về 200 OK thông báo thành công;
endif

|Giao diện Web / Frontend|
:Cập nhật badge trạng thái mới trên chi tiết đơn;
:Hiển thị Toast "Cập nhật trạng thái đơn hàng thành công!";

|Quản trị viên (SuperAdmin)|
:Thấy trạng thái đơn đã đổi;
stop
@enduml`
};

for (const [filename, content] of Object.entries(pumlFiles)) {
  const targetDir = filename.startsWith('UseCase') ? useCaseDir : actDir;
  fs.writeFileSync(path.join(targetDir, filename), content, 'utf8');
  console.log('Saved PlantUML:', filename);
}

