const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const baseDir = path.join(__dirname, '..', 'UML');
const useCaseDir = path.join(baseDir, 'UseCase');
const actDir = path.join(baseDir, 'Activity');

// --- Helper Functions ---
function svgActor(x, y, name, id) {
  return `
  <g id="${id}">
    <!-- Head -->
    <circle cx="${x}" cy="${y}" r="16" fill="#FFFFFF" stroke="#202124" stroke-width="2.5" />
    <!-- Body -->
    <line x1="${x}" y1="${y + 16}" x2="${x}" y2="${y + 55}" stroke="#202124" stroke-width="2.5" />
    <!-- Arms -->
    <line x1="${x - 22}" y1="${y + 30}" x2="${x + 22}" y2="${y + 30}" stroke="#202124" stroke-width="2.5" />
    <!-- Left Leg -->
    <line x1="${x}" y1="${y + 55}" x2="${x - 18}" y2="${y + 90}" stroke="#202124" stroke-width="2.5" />
    <!-- Right Leg -->
    <line x1="${x}" y1="${y + 55}" x2="${x + 18}" y2="${y + 90}" stroke="#202124" stroke-width="2.5" />
    <!-- Label -->
    <rect x="${x - 75}" y="${y + 98}" width="150" height="26" rx="5" fill="#E8F0FE" stroke="#4285F4" stroke-width="1.2" />
    <text x="${x}" y="${y + 115}" font-family="'Segoe UI', Roboto, Helvetica, Arial, sans-serif" font-size="12" font-weight="bold" fill="#1A73E8" text-anchor="middle">${name}</text>
  </g>`;
}

function svgUseCase(cx, cy, rx, ry, line1, line2 = '', id = '') {
  const hasLine2 = Boolean(line2);
  const y1 = hasLine2 ? cy - 6 : cy + 5;
  const y2 = cy + 12;
  return `
  <g id="${id}" class="usecase-node">
    <ellipse cx="${cx}" cy="${cy}" rx="${rx}" ry="${ry}" fill="#FFFFFF" stroke="#1A73E8" stroke-width="2" />
    <text x="${cx}" y="${y1}" font-family="'Segoe UI', Roboto, Helvetica, Arial, sans-serif" font-size="12.5" font-weight="600" fill="#202124" text-anchor="middle">${line1}</text>
    ${hasLine2 ? `<text x="${cx}" y="${y2}" font-family="'Segoe UI', Roboto, Helvetica, Arial, sans-serif" font-size="11" font-weight="500" fill="#5F6368" text-anchor="middle">${line2}</text>` : ''}
  </g>`;
}

function svgSolidLine(x1, y1, x2, y2) {
  return `<line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="#5F6368" stroke-width="1.8" />`;
}

function svgDashedArrow(x1, y1, x2, y2, rawLabel = '', labelX = 0, labelY = 0) {
  const lx = labelX || (x1 + x2) / 2;
  const ly = labelY || (y1 + y2) / 2 - 8;
  const escLabel = rawLabel.replace(/</g, '&lt;').replace(/>/g, '&gt;');
  const boxW = Math.max(72, rawLabel.length * 8.5);
  return `
  <g>
    <line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="#1A73E8" stroke-width="1.6" stroke-dasharray="6,4" marker-end="url(#arrowBlue)" />
    ${rawLabel ? `<rect x="${lx - boxW / 2}" y="${ly - 10}" width="${boxW}" height="18" fill="#FFFFFF" rx="4" />
    <text x="${lx}" y="${ly + 3}" font-family="'Segoe UI', Arial" font-size="11" font-weight="bold" font-style="italic" fill="#1A73E8" text-anchor="middle">${escLabel}</text>` : ''}
  </g>`;
}

// ----------------------------------------------------
// 1. USE CASE TONG QUAN
// ----------------------------------------------------
function buildUseCaseTongQuan() {
  const width = 1480;
  const height = 980;
  return `<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<style>
  body { margin: 0; padding: 20px; background: #FFFFFF; font-family: 'Segoe UI', Arial, sans-serif; }
</style>
</head>
<body>
<svg width="${width}" height="${height}" xmlns="http://www.w3.org/2000/svg">
  <defs>
    <marker id="arrowBlue" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="#1A73E8" />
    </marker>
    <marker id="genArrow" viewBox="0 0 12 12" refX="10" refY="6" markerWidth="8" markerHeight="8" orient="auto-start-reverse">
      <path d="M 0 1 L 11 6 L 0 11 z" fill="#FFFFFF" stroke="#202124" stroke-width="1.5" />
    </marker>
    <filter id="shadow" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="2" dy="2" stdDeviation="3" flood-color="#000000" flood-opacity="0.08" />
    </filter>
  </defs>

  <!-- Title Banner -->
  <rect x="30" y="20" width="${width - 60}" height="55" rx="8" fill="#1A73E8" />
  <text x="${width / 2}" y="55" font-family="'Segoe UI', Arial" font-size="20" font-weight="bold" fill="#FFFFFF" text-anchor="middle">HỆ THỐNG BÁN HÀNG TRỰC TUYẾN DAFL — BIỂU ĐỒ USE CASE TỔNG QUAN</text>

  <!-- System Boundary -->
  <rect x="230" y="95" width="980" height="850" rx="14" fill="#F8F9FA" stroke="#70757A" stroke-width="2" filter="url(#shadow)" />
  <rect x="230" y="95" width="340" height="34" rx="14" fill="#E8EAED" stroke="#70757A" stroke-width="1" />
  <text x="250" y="118" font-family="'Segoe UI', Arial" font-size="14" font-weight="bold" fill="#202124">Hệ thống Bán hàng Trực tuyến DAFL</text>

  <!-- Sub-system 1: Tài khoản & Truy cập -->
  <rect x="255" y="145" width="455" height="240" rx="10" fill="#FFFFFF" stroke="#DADCE0" stroke-width="1.5" stroke-dasharray="4,4" />
  <text x="270" y="170" font-family="'Segoe UI', Arial" font-size="12" font-weight="bold" fill="#5F6368">Phân hệ: Tài khoản &amp; Truy cập</text>
  ${svgUseCase(365, 220, 95, 26, "Đăng ký tài khoản", "", "uc1")}
  ${svgUseCase(590, 220, 95, 26, "Đăng nhập hệ thống", "", "uc2")}
  ${svgUseCase(365, 305, 95, 26, "Quên mật khẩu", "", "uc3")}
  ${svgUseCase(590, 305, 105, 26, "Quản lý hồ sơ &amp; Địa chỉ", "", "uc4")}

  <!-- Sub-system 2: Cửa hàng & Mua sắm -->
  <rect x="255" y="405" width="455" height="520" rx="10" fill="#FFFFFF" stroke="#DADCE0" stroke-width="1.5" stroke-dasharray="4,4" />
  <text x="270" y="430" font-family="'Segoe UI', Arial" font-size="12" font-weight="bold" fill="#5F6368">Phân hệ: Cửa hàng &amp; Mua sắm (Khách hàng)</text>
  ${svgUseCase(365, 475, 95, 26, "Tìm kiếm &amp; Xem sản phẩm", "", "uc5")}
  ${svgUseCase(590, 475, 95, 26, "Quản lý giỏ hàng", "", "uc6")}
  ${svgUseCase(365, 560, 100, 26, "Đặt hàng (Checkout)", "Áp dụng voucher / Freeship", "uc7")}
  ${svgUseCase(590, 560, 100, 26, "Thanh toán qua PayOS", "Quét mã VietQR", "uc8")}
  ${svgUseCase(365, 650, 100, 26, "Theo dõi &amp; Hủy đơn hàng", "", "uc9")}
  ${svgUseCase(590, 650, 95, 26, "Đánh giá sản phẩm", "", "uc10")}
  ${svgUseCase(480, 745, 110, 26, "Xem hội viên &amp; Điểm thưởng", "", "uc11")}
  ${svgUseCase(480, 835, 105, 26, "Đăng ký nhận bản tin", "", "uc12")}

  <!-- Sub-system 3: Quản trị (Admin) -->
  <rect x="735" y="145" width="455" height="780" rx="10" fill="#FFFFFF" stroke="#DADCE0" stroke-width="1.5" stroke-dasharray="4,4" />
  <text x="750" y="170" font-family="'Segoe UI', Arial" font-size="12" font-weight="bold" fill="#5F6368">Phân hệ: Quản trị (Admin Portal)</text>
  ${svgUseCase(845, 225, 95, 26, "Đăng nhập quản trị", "", "uc13")}
  ${svgUseCase(1070, 225, 105, 26, "Xem tổng quan &amp; Doanh thu", "", "uc14")}
  ${svgUseCase(845, 320, 95, 26, "Quản lý sản phẩm", "Thêm, sửa, đổi trạng thái", "uc15")}
  ${svgUseCase(1070, 320, 95, 26, "Quản lý danh mục", "", "uc16")}
  ${svgUseCase(845, 420, 95, 26, "Quản lý đơn hàng", "Chuyển máy trạng thái", "uc17")}
  ${svgUseCase(1070, 420, 105, 26, "Quản lý mã khuyến mãi", "Kích hoạt, tắt khẩn cấp", "uc18")}
  ${svgUseCase(845, 520, 100, 26, "Quản lý khách hàng", "Xem điểm &amp; Lịch sử", "uc19")}
  ${svgUseCase(1070, 520, 100, 26, "Xử lý trả hàng &amp; Hoàn tiền", "", "uc20")}
  ${svgUseCase(845, 620, 105, 26, "Xem nhật ký hệ thống", "Audit Log kiểm toán", "uc21")}

  <!-- Actors Left -->
  ${svgActor(105, 220, "Khách vãng lai", "actor_guest")}
  ${svgActor(105, 540, "Khách hàng", "actor_customer")}

  <!-- Generalization Guest -> Customer -->
  <line x1="105" y1="520" x2="105" y2="350" stroke="#202124" stroke-width="2" marker-end="url(#genArrow)" />
  <text x="75" y="440" font-family="'Segoe UI', Arial" font-size="11" font-style="italic" fill="#5F6368">Kế thừa</text>

  <!-- Actors Right -->
  ${svgActor(1350, 360, "Quản trị viên", "actor_admin")}
  ${svgActor(1350, 720, "Cổng PayOS", "actor_payos")}

  <!-- Connectors: Guest -->
  ${svgSolidLine(150, 220, 270, 220)}
  ${svgSolidLine(150, 235, 495, 225)}
  ${svgSolidLine(150, 250, 270, 305)}
  ${svgSolidLine(150, 270, 275, 475)}
  ${svgSolidLine(150, 285, 495, 475)}
  ${svgSolidLine(150, 300, 375, 835)}

  <!-- Connectors: Customer -->
  ${svgSolidLine(155, 550, 485, 310)}
  ${svgSolidLine(155, 565, 265, 560)}
  ${svgSolidLine(155, 580, 490, 560)}
  ${svgSolidLine(155, 600, 265, 650)}
  ${svgSolidLine(155, 615, 495, 650)}
  ${svgSolidLine(155, 630, 370, 745)}

  <!-- Connectors: Admin -->
  ${svgSolidLine(1300, 370, 940, 230)}
  ${svgSolidLine(1300, 380, 1175, 230)}
  ${svgSolidLine(1300, 395, 940, 320)}
  ${svgSolidLine(1300, 405, 1165, 320)}
  ${svgSolidLine(1300, 420, 940, 420)}
  ${svgSolidLine(1300, 435, 1175, 420)}
  ${svgSolidLine(1300, 450, 945, 520)}
  ${svgSolidLine(1300, 465, 1170, 520)}
  ${svgSolidLine(1300, 480, 950, 620)}

  <!-- Connector: PayOS to Thanh toan PayOS (Orthogonal route under uc10/uc21 to avoid overlap) -->
  <path d="M 1270 780 L 710 780 L 710 575 L 690 575" fill="none" stroke="#1A73E8" stroke-width="1.6" stroke-dasharray="6,4" marker-end="url(#arrowBlue)" />
  <rect x="880" y="768" width="130" height="20" fill="#FFFFFF" rx="4" />
  <text x="945" y="782" font-family="'Segoe UI', Arial" font-size="11" font-weight="bold" font-style="italic" fill="#1A73E8" text-anchor="middle">&lt;&lt;Webhook Callback&gt;&gt;</text>

</svg>
</body>
</html>`;
}

// ----------------------------------------------------
// 2. USE CASE WEB STORE (CHI TIẾT)
// ----------------------------------------------------
function buildUseCaseWeb() {
  const width = 1450;
  const height = 980;
  return `<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<style>
  body { margin: 0; padding: 20px; background: #FFFFFF; font-family: 'Segoe UI', Arial, sans-serif; }
</style>
</head>
<body>
<svg width="${width}" height="${height}" xmlns="http://www.w3.org/2000/svg">
  <defs>
    <marker id="arrowBlue" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="#1A73E8" />
    </marker>
    <marker id="genArrow" viewBox="0 0 12 12" refX="10" refY="6" markerWidth="8" markerHeight="8" orient="auto-start-reverse">
      <path d="M 0 1 L 11 6 L 0 11 z" fill="#FFFFFF" stroke="#202124" stroke-width="1.5" />
    </marker>
    <filter id="shadow" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="2" dy="2" stdDeviation="3" flood-color="#000000" flood-opacity="0.08" />
    </filter>
  </defs>

  <!-- Title Banner -->
  <rect x="30" y="20" width="${width - 60}" height="55" rx="8" fill="#1A73E8" />
  <text x="${width / 2}" y="55" font-family="'Segoe UI', Arial" font-size="20" font-weight="bold" fill="#FFFFFF" text-anchor="middle">PHÂN HỆ CỬA HÀNG TRỰC TUYẾN (WEB STORE) — BIỂU ĐỒ USE CASE CHI TIẾT</text>

  <!-- System Boundary -->
  <rect x="230" y="95" width="970" height="850" rx="14" fill="#F8F9FA" stroke="#70757A" stroke-width="2" filter="url(#shadow)" />
  <rect x="230" y="95" width="420" height="34" rx="14" fill="#E8EAED" stroke="#70757A" stroke-width="1" />
  <text x="250" y="118" font-family="'Segoe UI', Arial" font-size="14" font-weight="bold" fill="#202124">Phân hệ Cửa hàng trực tuyến (DAFL Web Store)</text>

  <!-- Column 1: Core Use Cases -->
  ${svgUseCase(375, 175, 95, 26, "Đăng ký tài khoản", "", "uc_reg")}
  ${svgUseCase(375, 260, 95, 26, "Đăng nhập tài khoản", "", "uc_login")}
  ${svgUseCase(375, 365, 100, 26, "Tìm kiếm &amp; Xem sản phẩm", "", "uc_search")}
  ${svgUseCase(375, 475, 95, 26, "Quản lý giỏ hàng", "", "uc_cart")}
  ${svgUseCase(375, 600, 105, 28, "Đặt hàng (Checkout)", "Phương thức COD &amp; PayOS", "uc_order")}
  ${svgUseCase(375, 725, 100, 26, "Thanh toán qua PayOS", "", "uc_payos")}
  ${svgUseCase(375, 830, 100, 26, "Theo dõi &amp; Hủy đơn hàng", "", "uc_track")}

  <!-- Column 2: Included & Extended Use Cases -->
  ${svgUseCase(680, 175, 100, 26, "Quên mật khẩu", "Mã xác nhận 6 số", "uc_forgot")}
  ${svgUseCase(680, 260, 110, 26, "Xác thực thông tin (JWT)", "Phân quyền vai trò", "uc_auth")}

  ${svgUseCase(680, 335, 95, 24, "Lọc danh mục &amp; Giá", "", "uc_filter")}
  ${svgUseCase(680, 395, 95, 24, "Sắp xếp kết quả", "Mới nhất / Giá", "uc_sort")}
  ${svgUseCase(970, 365, 105, 26, "Xem chi tiết &amp; Đánh giá", "", "uc_detail")}

  ${svgUseCase(680, 455, 105, 26, "Kiểm tra tồn kho khả dụng", "Stock - ReservedStock", "uc_check_stock")}
  ${svgUseCase(680, 520, 110, 26, "Gộp giỏ khách vào tài khoản", "API merge cart", "uc_merge_cart")}

  ${svgUseCase(680, 580, 100, 26, "Áp dụng mã giảm giá", "Kiểm tra đơn tối thiểu", "uc_voucher")}
  ${svgUseCase(680, 640, 100, 26, "Sử dụng điểm hội viên", "Trần theo hạng 10-30%", "uc_points")}

  ${svgUseCase(680, 705, 110, 26, "Tạo link &amp; QR VietQR", "Hạn giữ chỗ 15 phút", "uc_gen_qr")}
  ${svgUseCase(680, 770, 115, 26, "Xác minh Webhook", "Chữ ký HMAC-SHA256", "uc_webhook")}

  ${svgUseCase(680, 830, 105, 26, "Xem lịch sử trạng thái", "Lịch sử chuyển đơn", "uc_history")}
  ${svgUseCase(970, 830, 105, 26, "Yêu cầu trả hàng (7 ngày)", "", "uc_return")}

  ${svgUseCase(970, 600, 100, 26, "Đánh giá sản phẩm đã mua", "", "uc_review")}
  ${svgUseCase(970, 700, 110, 26, "Xem hội viên &amp; Điểm thưởng", "", "uc_loyalty")}

  <!-- Actors Left -->
  ${svgActor(105, 220, "Khách vãng lai", "actor_guest")}
  ${svgActor(105, 580, "Khách hàng", "actor_customer")}

  <!-- Generalization -->
  <line x1="105" y1="560" x2="105" y2="350" stroke="#202124" stroke-width="2" marker-end="url(#genArrow)" />
  <text x="75" y="450" font-family="'Segoe UI', Arial" font-size="11" font-style="italic" fill="#5F6368">Kế thừa</text>

  <!-- Actors Right -->
  ${svgActor(1320, 740, "Hệ thống PayOS", "actor_payos")}

  <!-- Connectors: Guest -->
  ${svgSolidLine(150, 220, 280, 180)}
  ${svgSolidLine(150, 230, 280, 260)}
  ${svgSolidLine(150, 245, 275, 365)}
  ${svgSolidLine(150, 260, 280, 475)}

  <!-- Connectors: Customer -->
  ${svgSolidLine(155, 590, 270, 600)}
  ${svgSolidLine(155, 605, 275, 725)}
  ${svgSolidLine(155, 620, 275, 830)}
  <!-- Customer to Review & Loyalty via neat routed line -->
  <path d="M 155 635 L 260 635 L 260 670 L 970 670 L 970 626" fill="none" stroke="#5F6368" stroke-width="1.8" />
  <path d="M 155 650 L 250 650 L 250 885 L 970 885 L 970 726" fill="none" stroke="#5F6368" stroke-width="1.8" />

  <!-- Includes & Extends -->
  ${svgDashedArrow(470, 260, 570, 260, "<<include>>")}
  ${svgDashedArrow(580, 185, 460, 245, "<<extend>>")}

  ${svgDashedArrow(475, 360, 585, 340, "<<include>>")}
  ${svgDashedArrow(475, 375, 585, 395, "<<include>>")}
  ${svgDashedArrow(865, 365, 775, 365, "<<extend>>")}

  ${svgDashedArrow(470, 465, 575, 460, "<<include>>")}
  ${svgDashedArrow(570, 515, 465, 485, "<<extend>>")}

  ${svgDashedArrow(480, 595, 580, 585, "<<include>>")}
  ${svgDashedArrow(460, 575, 580, 470, "<<include>>")}
  ${svgDashedArrow(580, 635, 475, 610, "<<extend>>")}

  ${svgDashedArrow(475, 720, 570, 710, "<<include>>")}
  ${svgDashedArrow(475, 735, 565, 765, "<<include>>")}
  ${svgSolidLine(795, 770, 1260, 755)}

  ${svgDashedArrow(475, 830, 575, 830, "<<include>>")}
  ${svgDashedArrow(865, 830, 785, 830, "<<extend>>")}

</svg>
</body>
</html>`;
}

// ----------------------------------------------------
// 3. USE CASE ADMIN (CHI TIẾT)
// ----------------------------------------------------
function buildUseCaseAdmin() {
  const width = 1450;
  const height = 980;
  return `<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<style>
  body { margin: 0; padding: 20px; background: #FFFFFF; font-family: 'Segoe UI', Arial, sans-serif; }
</style>
</head>
<body>
<svg width="${width}" height="${height}" xmlns="http://www.w3.org/2000/svg">
  <defs>
    <marker id="arrowBlue" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="#1A73E8" />
    </marker>
    <filter id="shadow" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="2" dy="2" stdDeviation="3" flood-color="#000000" flood-opacity="0.08" />
    </filter>
  </defs>

  <!-- Title Banner -->
  <rect x="30" y="20" width="${width - 60}" height="55" rx="8" fill="#1A73E8" />
  <text x="${width / 2}" y="55" font-family="'Segoe UI', Arial" font-size="20" font-weight="bold" fill="#FFFFFF" text-anchor="middle">PHÂN HỆ QUẢN TRỊ (ADMIN PORTAL) — BIỂU ĐỒ USE CASE CHI TIẾT</text>

  <!-- System Boundary -->
  <rect x="240" y="95" width="1160" height="850" rx="14" fill="#F8F9FA" stroke="#70757A" stroke-width="2" filter="url(#shadow)" />
  <rect x="240" y="95" width="410" height="34" rx="14" fill="#E8EAED" stroke="#70757A" stroke-width="1" />
  <text x="260" y="118" font-family="'Segoe UI', Arial" font-size="14" font-weight="bold" fill="#202124">Phân hệ Quản trị hệ thống (DAFL Admin Portal)</text>

  <!-- Actor Left -->
  ${svgActor(110, 480, "Quản trị viên (SuperAdmin)", "actor_admin")}

  <!-- Column 1: Core Admin Functions -->
  ${svgUseCase(410, 165, 100, 26, "Đăng nhập trang quản trị", "", "uc_ad_login")}
  ${svgUseCase(410, 255, 115, 26, "Xem tổng quan &amp; Doanh thu", "Báo cáo biểu đồ &amp; KPI", "uc_ad_dash")}
  ${svgUseCase(410, 360, 105, 26, "Quản lý sản phẩm", "CRUD, Đổi trạng thái", "uc_ad_prod")}
  ${svgUseCase(410, 465, 100, 26, "Quản lý danh mục", "", "uc_ad_cat")}
  ${svgUseCase(410, 580, 105, 28, "Quản lý đơn hàng", "Chuyển máy trạng thái", "uc_ad_order")}
  ${svgUseCase(410, 715, 110, 26, "Quản lý mã khuyến mãi", "Voucher giảm giá &amp; Freeship", "uc_ad_vouch")}
  ${svgUseCase(410, 815, 110, 26, "Quản lý khách hàng &amp; Hội viên", "", "uc_ad_cust")}
  ${svgUseCase(410, 900, 105, 24, "Xem nhật ký hệ thống (Audit)", "", "uc_ad_log")}

  <!-- Column 2: Detailed / Included / Extended Use Cases -->
  ${svgUseCase(780, 330, 110, 25, "Tải ảnh sản phẩm (Upload)", "Hỗ trợ tối đa 5MB", "uc_upload")}
  ${svgUseCase(780, 395, 115, 25, "Kiểm tra ngừng hoạt động", "Chặn xóa sản phẩm đang bán", "uc_chk_del")}

  ${svgUseCase(780, 510, 120, 25, "Đổi trạng thái theo State Machine", "Chờ xác nhận -> Hoàn thành", "uc_st_mach")}
  ${svgUseCase(780, 570, 115, 25, "Ghi nhận mã vận đơn", "Mã 6-30 ký tự &amp; ĐVVC", "uc_ship_code")}
  ${svgUseCase(780, 630, 110, 25, "Hủy đơn &amp; Nhập lý do", "Hoàn tồn kho, điểm, voucher", "uc_cancel_order")}
  ${svgUseCase(1130, 540, 105, 25, "Ghi nhận thu tiền COD", "Tự động khi Đã giao", "uc_cod_conf")}
  ${svgUseCase(1130, 610, 115, 25, "Xử lý trả hàng &amp; Hoàn tiền", "Duyệt yêu cầu trong 7 ngày", "uc_return_mgmt")}

  ${svgUseCase(780, 695, 110, 25, "Kích hoạt / Tắt mã khẩn cấp", "Bắt buộc nhập lý do tắt", "uc_toggle_vouch")}
  ${svgUseCase(780, 755, 110, 25, "Theo dõi lượt sử dụng mã", "Xem ai dùng &amp; Đơn nào", "uc_track_vouch")}
  ${svgUseCase(1130, 725, 110, 25, "Kéo dài ngày kết thúc", "Chỉ sửa khi đang chạy", "uc_extend_vouch")}

  <!-- Connectors from Admin to Core Use Cases -->
  ${svgSolidLine(175, 460, 310, 170)}
  ${svgSolidLine(175, 470, 295, 260)}
  ${svgSolidLine(175, 480, 305, 360)}
  ${svgSolidLine(175, 490, 310, 465)}
  ${svgSolidLine(175, 500, 305, 580)}
  ${svgSolidLine(175, 510, 300, 715)}
  ${svgSolidLine(175, 520, 300, 815)}
  ${svgSolidLine(175, 530, 305, 900)}

  <!-- Product includes -->
  ${svgDashedArrow(515, 350, 670, 335, "<<include>>")}
  ${svgDashedArrow(515, 370, 665, 395, "<<include>>")}

  <!-- Order includes & extends -->
  ${svgDashedArrow(515, 560, 660, 520, "<<include>>")}
  ${svgDashedArrow(665, 570, 515, 580, "<<extend>>")}
  ${svgDashedArrow(670, 620, 515, 595, "<<extend>>")}
  ${svgDashedArrow(1025, 550, 895, 525, "<<extend>>")}
  ${svgDashedArrow(1015, 605, 890, 585, "<<extend>>")}

  <!-- Voucher includes & extends -->
  ${svgDashedArrow(670, 700, 520, 715, "<<extend>>")}
  ${svgDashedArrow(520, 725, 670, 750, "<<include>>")}
  ${svgDashedArrow(1020, 725, 890, 700, "<<extend>>")}

</svg>
</body>
</html>`;
}

// ----------------------------------------------------
// 4. ACTIVITY DIAGRAM GENERATOR (WITH 4 SWIMLANES)
// ----------------------------------------------------
function buildActivityDiagram(title, steps) {
  const width = 1200;
  const height = 1150;
  const colW = 280;
  const startX = 40;
  const startY = 85;

  return `<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8">
<style>
  body { margin: 0; padding: 20px; background: #FFFFFF; font-family: 'Segoe UI', Arial, sans-serif; }
</style>
</head>
<body>
<svg width="${width}" height="${height}" xmlns="http://www.w3.org/2000/svg">
  <defs>
    <marker id="arrowDark" viewBox="0 0 10 10" refX="8" refY="5" markerWidth="6" markerHeight="6" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="#3C4043" />
    </marker>
    <filter id="shadow" x="-5%" y="-5%" width="110%" height="110%">
      <feDropShadow dx="1" dy="2" stdDeviation="2" flood-color="#000000" flood-opacity="0.08" />
    </filter>
  </defs>

  <!-- Title Banner -->
  <rect x="${startX}" y="15" width="${colW * 4}" height="50" rx="8" fill="#1A73E8" />
  <text x="${startX + colW * 2}" y="47" font-family="'Segoe UI', Arial" font-size="18" font-weight="bold" fill="#FFFFFF" text-anchor="middle">${title}</text>

  <!-- Swimlane Headers -->
  <rect x="${startX}" y="${startY}" width="${colW}" height="40" fill="#E8F0FE" stroke="#4285F4" stroke-width="1.5" />
  <text x="${startX + colW / 2}" y="${startY + 25}" font-family="'Segoe UI', Arial" font-size="13" font-weight="bold" fill="#1A73E8" text-anchor="middle">1. Người dùng / Quản trị viên</text>

  <rect x="${startX + colW}" y="${startY}" width="${colW}" height="40" fill="#E6F4EA" stroke="#34A853" stroke-width="1.5" />
  <text x="${startX + colW + colW / 2}" y="${startY + 25}" font-family="'Segoe UI', Arial" font-size="13" font-weight="bold" fill="#137333" text-anchor="middle">2. Giao diện Web / Frontend</text>

  <rect x="${startX + colW * 2}" y="${startY}" width="${colW}" height="40" fill="#FEF7E0" stroke="#FBBC04" stroke-width="1.5" />
  <text x="${startX + colW * 2 + colW / 2}" y="${startY + 25}" font-family="'Segoe UI', Arial" font-size="13" font-weight="bold" fill="#B06000" text-anchor="middle">3. Máy chủ Backend / API</text>

  <rect x="${startX + colW * 3}" y="${startY}" width="${colW}" height="40" fill="#FCE8E6" stroke="#EA4335" stroke-width="1.5" />
  <text x="${startX + colW * 3 + colW / 2}" y="${startY + 25}" font-family="'Segoe UI', Arial" font-size="13" font-weight="bold" fill="#C5221F" text-anchor="middle">4. Cơ sở dữ liệu PostgreSQL</text>

  <!-- Swimlane Body Background & Dividing Lines -->
  <rect x="${startX}" y="${startY + 40}" width="${colW * 4}" height="${height - startY - 55}" fill="#FFFFFF" stroke="#BDC1C6" stroke-width="1.5" />
  <line x1="${startX + colW}" y1="${startY + 40}" x2="${startX + colW}" y2="${height - 15}" stroke="#DADCE0" stroke-width="1.5" />
  <line x1="${startX + colW * 2}" y1="${startY + 40}" x2="${startX + colW * 2}" y2="${height - 15}" stroke="#DADCE0" stroke-width="1.5" />
  <line x1="${startX + colW * 3}" y1="${startY + 40}" x2="${startX + colW * 3}" y2="${height - 15}" stroke="#DADCE0" stroke-width="1.5" />

  ${steps}

</svg>
</body>
</html>`;
}

function actBox(cx, cy, w, h, text1, text2 = '', fill = '#FFFFFF', stroke = '#1A73E8') {
  const hasLine2 = Boolean(text2);
  const y1 = hasLine2 ? cy - 5 : cy + 4;
  const y2 = cy + 12;
  return `
  <rect x="${cx - w / 2}" y="${cy - h / 2}" width="${w}" height="${h}" rx="8" fill="${fill}" stroke="${stroke}" stroke-width="1.6" filter="url(#shadow)" />
  <text x="${cx}" y="${y1}" font-family="'Segoe UI', Arial" font-size="11.5" font-weight="600" fill="#202124" text-anchor="middle">${text1}</text>
  ${hasLine2 ? `<text x="${cx}" y="${y2}" font-family="'Segoe UI', Arial" font-size="10.5" fill="#5F6368" text-anchor="middle">${text2}</text>` : ''}`;
}

function actDecision(cx, cy, label) {
  const w = 45;
  const h = 26;
  return `
  <polygon points="${cx},${cy - h} ${cx + w},${cy} ${cx},${cy + h} ${cx - w},${cy}" fill="#FEF7E0" stroke="#F9AB00" stroke-width="1.8" filter="url(#shadow)" />
  <text x="${cx}" y="${cy + 4}" font-family="'Segoe UI', Arial" font-size="10.5" font-weight="bold" fill="#7A4B00" text-anchor="middle">${label}</text>`;
}

function actArrow(x1, y1, x2, y2, label = '') {
  const mx = (x1 + x2) / 2;
  const my = (y1 + y2) / 2;
  return `
  <line x1="${x1}" y1="${y1}" x2="${x2}" y2="${y2}" stroke="#3C4043" stroke-width="1.6" marker-end="url(#arrowDark)" />
  ${label ? `<rect x="${mx - 22}" y="${my - 14}" width="44" height="15" fill="#FFFFFF" rx="3" /><text x="${mx}" y="${my - 3}" font-family="'Segoe UI', Arial" font-size="10" font-weight="bold" fill="#D93025" text-anchor="middle">${label}</text>` : ''}`;
}

function actStart(cx, cy) {
  return `<circle cx="${cx}" cy="${cy}" r="12" fill="#202124" />`;
}

function actEnd(cx, cy) {
  return `
  <circle cx="${cx}" cy="${cy}" r="14" fill="none" stroke="#202124" stroke-width="2" />
  <circle cx="${cx}" cy="${cy}" r="9" fill="#202124" />`;
}

// ----------------------------------------------------
// 5. ACTIVITY DIAGRAMS (1-5)
// ----------------------------------------------------
function buildActDangNhap() {
  const col = [180, 460, 740, 1020];
  let s = '';

  s += actStart(col[0], 160);
  s += actArrow(col[0], 172, col[0], 205);

  s += actBox(col[0], 230, 210, 46, "Nhập Email &amp; Mật khẩu", "Bấm nút 'Đăng nhập'");
  s += actArrow(col[0] + 105, 230, col[1] - 105, 230);

  s += actBox(col[1], 230, 210, 46, "Kiểm tra form validation", "Email đúng mẫu, không trống");
  s += actArrow(col[1], 253, col[1], 295);

  s += actDecision(col[1], 320, "Hợp lệ?");
  s += actArrow(col[1], 346, col[1], 395, "[Đúng]");

  // Nhánh sai form
  s += actArrow(col[1] - 45, 320, col[0] + 105, 320, "[Sai]");
  s += actBox(col[0], 320, 190, 40, "Báo lỗi trên form", "Yêu cầu nhập lại trường sai", "#FCE8E6", "#D93025");

  s += actBox(col[1], 420, 210, 46, "Gửi POST /api/auth/login", "Kèm Email &amp; Password");
  s += actArrow(col[1] + 105, 420, col[2] - 105, 420);

  s += actBox(col[2], 420, 210, 46, "Tiếp nhận request", "Truy vấn tài khoản theo Email");
  s += actArrow(col[2] + 105, 420, col[3] - 105, 420);

  s += actBox(col[3], 420, 210, 46, "SELECT Users WHERE Email", "Lấy PasswordHash, IsLocked");
  s += actArrow(col[3] - 105, 440, col[2] + 105, 490);

  s += actBox(col[2], 505, 210, 46, "Kiểm tra User &amp; Verify BCrypt", "Xác thực mã băm mật khẩu");
  s += actArrow(col[2], 528, col[2], 570);

  s += actDecision(col[2], 595, "Hợp lệ?");
  s += actArrow(col[2], 621, col[2], 670, "[Đúng]");

  // Nhánh sai login
  s += actArrow(col[2] - 45, 595, col[1] + 105, 595, "[Sai]");
  s += actBox(col[1], 595, 200, 44, "Hiển thị thông báo lỗi", "Email hoặc mật khẩu không đúng", "#FCE8E6", "#D93025");

  s += actBox(col[2], 695, 215, 50, "Tạo JWT Token (1 giờ)", "Kèm Role, UserId, MembershipTier");
  s += actArrow(col[2] - 107, 695, col[1] + 105, 695);

  s += actBox(col[1], 695, 210, 50, "Lưu JWT vào LocalStorage", "Cập nhật User Context / State");
  s += actArrow(col[1], 720, col[1], 765);

  s += actDecision(col[1], 790, "Vai trò?");
  s += actArrow(col[1] - 45, 790, col[0] + 105, 790, "[Customer]");
  s += actBox(col[0], 790, 190, 44, "Điều hướng Cửa hàng (:3000)", "Mở trang chủ / giỏ hàng");
  s += actArrow(col[0], 812, col[0], 855);

  s += actArrow(col[1] + 45, 790, col[2] - 105, 790, "[Admin]");
  s += actBox(col[2], 790, 200, 44, "Điều hướng Admin (:3001)", "Vào trang Tổng quan Dashboard");
  s += actArrow(col[2], 812, col[2], 855);

  s += actEnd(col[0], 875);
  s += actEnd(col[2], 875);

  return buildActivityDiagram("QUY TRÌNH ĐĂNG NHẬP VÀ PHÂN QUYỀN HỆ THỐNG DAFL", s);
}

function buildActGioHang() {
  const col = [180, 460, 740, 1020];
  let s = '';

  s += actStart(col[0], 160);
  s += actArrow(col[0], 172, col[0], 205);

  s += actBox(col[0], 230, 210, 46, "Xem sản phẩm, chọn số lượng", "Bấm 'Thêm vào giỏ hàng'");
  s += actArrow(col[0] + 105, 230, col[1] - 105, 230);

  s += actBox(col[1], 230, 210, 46, "Kiểm tra số lượng > 0", "Xác thực trên Client Web");
  s += actArrow(col[1], 253, col[1], 295);

  s += actDecision(col[1], 320, "Số lượng > 0?");
  s += actArrow(col[1], 346, col[1], 395, "[Đúng]");
  s += actArrow(col[1] - 45, 320, col[0] + 105, 320, "[Sai]");
  s += actBox(col[0], 320, 190, 40, "Báo lỗi 'Số lượng phải > 0'", "", "#FCE8E6", "#D93025");

  s += actBox(col[1], 420, 210, 46, "Gửi POST /api/cart/items", "Kèm ProductId, Quantity");
  s += actArrow(col[1] + 105, 420, col[2] - 105, 420);

  s += actBox(col[2], 420, 210, 46, "Xác thực JWT Token", "Truy vấn tồn kho sản phẩm");
  s += actArrow(col[2] + 105, 420, col[3] - 105, 420);

  s += actBox(col[3], 420, 210, 46, "SELECT Stock, ReservedStock", "Từ bảng Products");
  s += actArrow(col[3] - 105, 440, col[2] + 105, 490);

  s += actBox(col[2], 505, 215, 48, "Tính tồn kho khả dụng", "Khả dụng = Stock - ReservedStock");
  s += actArrow(col[2], 529, col[2], 570);

  s += actDecision(col[2], 595, "Đủ hàng?");
  s += actArrow(col[2], 621, col[2], 670, "[Đủ]");
  s += actArrow(col[2] - 45, 595, col[1] + 105, 595, "[Hết hàng]");
  s += actBox(col[1], 595, 200, 44, "Cảnh báo vượt tồn kho", "Hiển thị 'Sản phẩm hết hàng'", "#FCE8E6", "#D93025");

  s += actBox(col[2], 695, 215, 50, "Cập nhật giỏ hàng", "Cộng dồn số lượng nếu đã có");
  s += actArrow(col[2] + 107, 695, col[3] - 105, 695);

  s += actBox(col[3], 695, 210, 46, "INSERT / UPDATE CartItems", "COMMIT thay đổi vào DB");
  s += actArrow(col[3] - 105, 715, col[2] + 105, 760);

  s += actBox(col[2], 775, 215, 48, "Tính lại tổng tiền giỏ hàng", "Trả về 200 OK kèm Cart Data");
  s += actArrow(col[2] - 107, 775, col[1] + 105, 775);

  s += actBox(col[1], 775, 210, 48, "Cập nhật Badge số lượng", "Mở Drawer giỏ hàng báo thành công");
  s += actArrow(col[1] - 105, 775, col[0] + 105, 775);

  s += actBox(col[0], 775, 190, 44, "Xem giỏ hàng cập nhật", "Thấy sản phẩm mới trong giỏ");
  s += actArrow(col[0], 797, col[0], 840);

  s += actEnd(col[0], 860);

  return buildActivityDiagram("QUY TRÌNH THÊM VÀO GIỎ HÀNG (SHOPPING CART ACTIVITY)", s);
}

function buildActDatHang() {
  const col = [180, 460, 740, 1020];
  let s = '';

  s += actStart(col[0], 160);
  s += actArrow(col[0], 172, col[0], 205);

  s += actBox(col[0], 230, 210, 48, "Nhập địa chỉ giao hàng", "Chọn COD, nhập mã Voucher");
  s += actArrow(col[0], 254, col[0], 295);

  s += actBox(col[0], 315, 210, 40, "Bấm nút 'Đặt hàng'", "Gửi yêu cầu thanh toán");
  s += actArrow(col[0] + 105, 315, col[1] - 105, 315);

  s += actBox(col[1], 315, 210, 44, "Validate form thông tin", "SĐT 10 số, địa chỉ >= 5 ký tự");
  s += actArrow(col[1], 337, col[1], 380);

  s += actDecision(col[1], 405, "Hợp lệ?");
  s += actArrow(col[1], 431, col[1], 480, "[Đúng]");
  s += actArrow(col[1] - 45, 405, col[0] + 105, 405, "[Sai]");
  s += actBox(col[0], 405, 190, 40, "Báo lỗi trường nhập liệu", "Yêu cầu chỉnh sửa", "#FCE8E6", "#D93025");

  s += actBox(col[1], 505, 210, 48, "Gửi POST /api/orders/checkout", "Kèm CartItems, Voucher, Address");
  s += actArrow(col[1] + 105, 505, col[2] - 105, 505);

  s += actBox(col[2], 505, 215, 48, "Bắt đầu DB Transaction", "Khóa và kiểm tra tồn kho");
  s += actArrow(col[2] + 107, 505, col[3] - 105, 505);

  s += actBox(col[3], 505, 210, 48, "SELECT Product.Stock", "FOR UPDATE trong Transaction");
  s += actArrow(col[3] - 105, 530, col[2] + 105, 580);

  s += actBox(col[2], 595, 215, 48, "Kiểm tra tồn kho &amp; Voucher", "Đơn tối thiểu, trần dùng điểm");
  s += actArrow(col[2], 619, col[2], 660);

  s += actDecision(col[2], 685, "Hợp lệ?");
  s += actArrow(col[2], 711, col[2], 760, "[Đúng]");
  s += actArrow(col[2] - 45, 685, col[1] + 105, 685, "[Thiếu hàng/Sai]");
  s += actBox(col[1], 685, 200, 44, "Báo lỗi tạo đơn hàng", "Rollback Transaction", "#FCE8E6", "#D93025");

  s += actBox(col[2], 785, 215, 50, "Trừ kho &amp; Sinh mã DH", "DH{yyyyMMdd}-{NNNN}, Chờ xác nhận");
  s += actArrow(col[2] + 107, 785, col[3] - 105, 785);

  s += actBox(col[3], 785, 210, 50, "INSERT Order, OrderItems", "UPDATE Stock, DELETE CartItems");
  s += actArrow(col[3] - 105, 810, col[2] + 105, 860);

  s += actBox(col[2], 875, 215, 48, "COMMIT Transaction", "Bắn Kafka event OrderCreated");
  s += actArrow(col[2] - 107, 875, col[1] + 105, 875);

  s += actBox(col[1], 875, 210, 48, "Xóa Local Cart State", "Điều hướng trang 'Đơn hàng của tôi'");
  s += actArrow(col[1] - 105, 875, col[0] + 105, 875);

  s += actBox(col[0], 875, 190, 46, "Xem mã đơn hàng", "Trạng thái 'Chờ xác nhận'");
  s += actArrow(col[0], 898, col[0], 940);

  s += actEnd(col[0], 960);

  return buildActivityDiagram("QUY TRÌNH ĐẶT HÀNG VÀ THANH TOÁN COD (CHECKOUT ACTIVITY)", s);
}

function buildActQuanLySanPham() {
  const col = [180, 460, 740, 1020];
  let s = '';

  s += actStart(col[0], 160);
  s += actArrow(col[0], 172, col[0], 205);

  s += actBox(col[0], 230, 210, 48, "Mở form 'Thêm sản phẩm'", "Nhập tên, giá, danh mục, tải ảnh");
  s += actArrow(col[0] + 105, 230, col[1] - 105, 230);

  s += actBox(col[1], 230, 210, 48, "Kiểm tra form &amp; file ảnh", "Ảnh định dạng hợp lệ, dung lượng <= 5MB");
  s += actArrow(col[1], 254, col[1], 295);

  s += actDecision(col[1], 320, "Hợp lệ?");
  s += actArrow(col[1], 346, col[1], 395, "[Đúng]");
  s += actArrow(col[1] - 45, 320, col[0] + 105, 320, "[Sai]");
  s += actBox(col[0], 320, 190, 40, "Báo lỗi trường form / ảnh", "", "#FCE8E6", "#D93025");

  s += actBox(col[1], 420, 210, 48, "Gửi POST /api/admin/products", "Multipart Form Data");
  s += actArrow(col[1] + 105, 420, col[2] - 105, 420);

  s += actBox(col[2], 420, 215, 48, "Xác thực quyền SuperAdmin", "Tạo slug &amp; sinh mã SP-xxxx");
  s += actArrow(col[2] + 107, 420, col[3] - 105, 420);

  s += actBox(col[3], 420, 210, 48, "SELECT COUNT(*) Products", "Kiểm tra trùng mã hoặc slug");
  s += actArrow(col[3] - 105, 440, col[2] + 105, 490);

  s += actBox(col[2], 505, 215, 46, "Xác minh tính duy nhất", "Slug và Code chưa tồn tại");
  s += actArrow(col[2], 528, col[2], 570);

  s += actDecision(col[2], 595, "Duy nhất?");
  s += actArrow(col[2], 621, col[2], 670, "[Đúng]");
  s += actArrow(col[2] - 45, 595, col[1] + 105, 595, "[Trùng]");
  s += actBox(col[1], 595, 200, 44, "Báo lỗi 'Mã/Slug đã tồn tại'", "", "#FCE8E6", "#D93025");

  s += actBox(col[2], 695, 215, 50, "Lưu file ảnh vào Storage", "Khởi tạo Product (IsActive = true)");
  s += actArrow(col[2] + 107, 695, col[3] - 105, 695);

  s += actBox(col[3], 695, 210, 50, "INSERT INTO Products", "INSERT INTO AuditLogs");
  s += actArrow(col[3] - 105, 720, col[2] + 105, 770);

  s += actBox(col[2], 785, 215, 48, "Trả về 201 Created", "Kèm thông tin sản phẩm mới");
  s += actArrow(col[2] - 107, 785, col[1] + 105, 785);

  s += actBox(col[1], 785, 210, 48, "Đóng Drawer / Modal form", "Tải lại Data Table &amp; Toast success");
  s += actArrow(col[1] - 105, 785, col[0] + 105, 785);

  s += actBox(col[0], 785, 190, 46, "Thấy sản phẩm mới", "Hiển thị trên đầu danh sách");
  s += actArrow(col[0], 808, col[0], 850);

  s += actEnd(col[0], 870);

  return buildActivityDiagram("QUY TRÌNH QUẢN LÝ SẢN PHẨM (ADMIN PRODUCT MANAGEMENT)", s);
}

function buildActQuanLyDonHang() {
  const col = [180, 460, 740, 1020];
  let s = '';

  s += actStart(col[0], 160);
  s += actArrow(col[0], 172, col[0], 205);

  s += actBox(col[0], 230, 210, 46, "Mở chi tiết đơn hàng", "Xem thông tin &amp; lịch sử");
  s += actArrow(col[0] + 105, 230, col[1] - 105, 230);

  s += actBox(col[1], 230, 210, 46, "Hiển thị các nút chuyển trạng thái", "Dựa theo trạng thái hiện tại");
  s += actArrow(col[1] - 105, 250, col[0] + 105, 290);

  s += actBox(col[0], 310, 210, 46, "Chọn trạng thái kế tiếp", "Nhập mã vận đơn / Lý do hủy");
  s += actArrow(col[0] + 105, 310, col[1] - 105, 310);

  s += actBox(col[1], 310, 210, 46, "Gửi PUT /api/admin/orders/{id}/status", "Kèm NewStatus, Note, ShippingCode");
  s += actArrow(col[1] + 105, 310, col[2] - 105, 310);

  s += actBox(col[2], 310, 215, 46, "Xác thực quyền Admin", "Kiểm tra máy trạng thái (State Machine)");
  s += actArrow(col[2], 333, col[2], 375);

  s += actDecision(col[2], 400, "Hợp lệ?");
  s += actArrow(col[2], 426, col[2], 475, "[Hợp lệ]");
  s += actArrow(col[2] - 45, 400, col[1] + 105, 400, "[Trái quy tắc]");
  s += actBox(col[1], 400, 200, 44, "Báo lỗi 400 Bad Request", "Chuyển trạng thái không hợp lệ", "#FCE8E6", "#D93025");

  s += actBox(col[2], 495, 215, 50, "Bắt đầu DB Transaction", "Áp dụng nghiệp vụ theo trạng thái");
  s += actArrow(col[2] + 107, 495, col[3] - 105, 495);

  s += actBox(col[3], 495, 210, 50, "UPDATE Order.Status", "INSERT INTO OrderStatusHistory");
  s += actArrow(col[3] - 105, 520, col[2] + 105, 570);

  s += actBox(col[2], 585, 215, 48, "Xử lý logic phụ", "Hoàn kho nếu Hủy, Tích điểm nếu Xong");
  s += actArrow(col[2] + 107, 585, col[3] - 105, 585);

  s += actBox(col[3], 585, 210, 48, "Cập nhật Stock / Points", "COMMIT Transaction vào DB");
  s += actArrow(col[3] - 105, 605, col[2] + 105, 655);

  s += actBox(col[2], 670, 215, 46, "Bắn Kafka OrderStatusUpdated", "Trả về 200 OK thành công");
  s += actArrow(col[2] - 107, 670, col[1] + 105, 670);

  s += actBox(col[1], 670, 210, 46, "Cập nhật badge trạng thái mới", "Hiển thị Toast thông báo thành công");
  s += actArrow(col[1] - 105, 670, col[0] + 105, 670);

  s += actBox(col[0], 670, 190, 44, "Thấy đơn hàng đã đổi trạng thái", "Lịch sử cập nhật thêm dòng mới");
  s += actArrow(col[0], 692, col[0], 735);

  s += actEnd(col[0], 755);

  return buildActivityDiagram("QUY TRÌNH QUẢN LÝ ĐƠN HÀNG VÀ CHUYỂN TRẠNG THÁI (ORDER STATUS)", s);
}

// ----------------------------------------------------
// WRITE ALL SVGS & RENDER TO PNG VIA CHROME
// ----------------------------------------------------
const diagrams = [
  { name: 'UseCase_TongQuan', dir: useCaseDir, w: 1480, h: 980, html: buildUseCaseTongQuan() },
  { name: 'UseCase_Web', dir: useCaseDir, w: 1450, h: 980, html: buildUseCaseWeb() },
  { name: 'UseCase_Admin', dir: useCaseDir, w: 1450, h: 980, html: buildUseCaseAdmin() },
  { name: 'Activity_DangNhap', dir: actDir, w: 1200, h: 1000, html: buildActDangNhap() },
  { name: 'Activity_GioHang', dir: actDir, w: 1200, h: 980, html: buildActGioHang() },
  { name: 'Activity_DatHang', dir: actDir, w: 1200, h: 1080, html: buildActDatHang() },
  { name: 'Activity_QuanLySanPham', dir: actDir, w: 1200, h: 1000, html: buildActQuanLySanPham() },
  { name: 'Activity_QuanLyDonHang', dir: actDir, w: 1200, h: 950, html: buildActQuanLyDonHang() }
];

console.log('Regenerating SVGs and rendering PNGs with clean labels & zero overlaps...');

for (const d of diagrams) {
  const htmlPath = path.join(d.dir, `${d.name}.html`);
  const svgPath = path.join(d.dir, `${d.name}.svg`);
  const pngPath = path.join(d.dir, `${d.name}.png`);

  fs.writeFileSync(htmlPath, d.html, 'utf8');

  const svgMatch = d.html.match(/<svg[\s\S]*<\/svg>/);
  if (svgMatch) {
    fs.writeFileSync(svgPath, svgMatch[0], 'utf8');
  }

  const chromePath = 'C:\\Program Files\\Google\\Chrome\\Application\\chrome.exe';
  const cmd = `"${chromePath}" --headless=new --screenshot="${pngPath}" --window-size=${d.w},${d.h} "file:///${htmlPath.replace(/\\/g, '/')}"`;
  try {
    execSync(cmd);
    console.log(`Rendered PNG: ${d.name}.png`);
  } catch (err) {
    console.error(`Error rendering ${d.name}:`, err.message);
  }
}

console.log('All diagrams regenerated successfully!');
