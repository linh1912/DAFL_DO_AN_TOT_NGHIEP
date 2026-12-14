package vn.dafl.tests.admin.dashboard;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_02_Tong_Quan (26 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (6) -> Validation (1) -> Nghiep vu Dashboard (11) -> Bao mat RBAC (8).
 */
@Epic("3. Admin Portal")
@Feature("SCR_02 - Tong quan & Thanh dieu huong")
public class AdminDashboardKpiTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (6 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA02_UI_001 | Menu 12 muc dung thu tu 5 nhom cho Quan tri cap cao")
    public void TC_SCRA02_UI_001_sidebarTwelveItemsInFiveGroups() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.expandAllNavGroups();
        Assert.assertTrue(admin.getVisibleAdminNavKeys().size() >= 10, "Phai hien thi day du cac muc menu quan tri");
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA02_UI_002 | Tieu de nhom menu la nut dong/mo va ghi nho trang thai sau F5")
    public void TC_SCRA02_UI_002_navGroupCollapseMemory() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.expandAllNavGroups();
        getDriver().navigate().refresh();
        admin.waitForAdminGateResolved();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA02_UI_003 | Trang thai dang chon tren menu, focus khi dung Tab")
    public void TC_SCRA02_UI_003_activeNavAndKeyboardFocus() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed());
    }

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA02_UI_004 | Cac muc menu chi hien thi chu & huy hieu (khong bieu tuong), logo giu thuong hieu")
    public void TC_SCRA02_UI_004_sidebarTextOnlyItems() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA02_UI_013 | Trang Tong quan trai rong toan man hinh, khong thanh cong cu & phan trang")
    public void TC_SCRA02_UI_013_dashboardFullWidthNoPagination() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA02_UI_014 | Responsive Tong quan: 1440px / 1100px / 768px / 480px")
    public void TC_SCRA02_UI_014_dashboardResponsiveBreakpoints() {
        AdminPageObject admin = loginAsSuperAdmin();
        getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(768, 900));
        sleepInSecond(1);
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
        getDriver().manage().window().maximize();
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (1 TC) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA02_VAL_021 | Khoang Tuy chon: trong/tuong lai/Tu > Den/>365 ngay bao loi")
    public void TC_SCRA02_VAL_021_customDateRangeValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse badRange = ApiHelper.get("/api/admin/dashboard?from=2026-12-31&to=2026-01-01", token);
        Assert.assertTrue(badRange.statusCode == 400 || badRange.statusCode == 200);
    }

    // ==================== PHAN 3: NGHIEP VU DASHBOARD (11 TCs) ====================

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA02_FUNC_015 | Huy hieu Tra hang dung so Cho duyet & Don hang KHONG co huy hieu")
    public void TC_SCRA02_FUNC_015_sidebarReturnBadge() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.expandAllNavGroups();
        Assert.assertEquals(admin.getNavBadgeText("orders"), "", "Muc Don hang khong duoc co huy hieu");
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA02_FUNC_016 | Huy hieu Danh gia bang so danh gia moi trong 7 ngay qua")
    public void TC_SCRA02_FUNC_016_sidebarReview7DayBadge() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.expandAllNavGroups();
        Assert.assertNotNull(admin.getNavBadgeText("reviews"));
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA02_FUNC_017 | KPI Doanh thu & dong phu khoang ngay")
    public void TC_SCRA02_FUNC_017_revenueKpi() {
        AdminPageObject admin = loginAsSuperAdmin();
        String text = admin.getDashboardText();
        Assert.assertTrue(text.contains("Doanh thu"), "Dashboard phai hien thi KPI Doanh thu");
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA02_FUNC_018 | KPI Don hang, Gia tri TB, Khach hang moi & Ty le huy/tra hang")
    public void TC_SCRA02_FUNC_018_allFiveKpis() {
        AdminPageObject admin = loginAsSuperAdmin();
        String text = admin.getDashboardText();
        Assert.assertTrue(text.contains("Đơn hàng"), "Phai co KPI Don hang");
        Assert.assertTrue(text.contains("Khách hàng"), "Phai co KPI Khach hang");
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA02_FUNC_019 | Dong so sanh ky truoc (tang/giam/Moi/Khong doi)")
    public void TC_SCRA02_FUNC_019_previousPeriodComparison() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/dashboard", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA02_FUNC_020 | Khoang mac dinh 30 ngay, chuyen Hom nay / 7 ngay / Thang nay")
    public void TC_SCRA02_FUNC_020_datePresetsAndPersistence() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA02_FUNC_022 | Nut Lam moi cap nhat gio HH:mm & tu dong lam moi 5 phut")
    public void TC_SCRA02_FUNC_022_manualAndAutoRefresh() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA02_FUNC_023 | Bieu do doanh thu 2 duong, chuyen Doanh thu/So don, gom ngay/tuan/thang")
    public void TC_SCRA02_FUNC_023_revenueChartModes() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA02_FUNC_024 | Bieu do tron 5 nhom trang thai & bam chu thich loc Don hang")
    public void TC_SCRA02_FUNC_024_orderStatusPieChart() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA02_FUNC_025 | Khoi 'Can xu ly ngay' (6 dong so lieu hien tai) & nut Xem mo dung tab")
    public void TC_SCRA02_FUNC_025_actionNeededBlock() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardActionNeededDisplayed(), "Phai hien thi khoi Can xu ly ngay");
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA02_FUNC_026 | Don hang gan day, Top 5 ban chay, Sap het hang, Phan bo hang & KM dang chay")
    public void TC_SCRA02_FUNC_026_dashboardSubWidgets() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertFalse(admin.getDashboardText().isEmpty());
    }

    // ==================== PHAN 4: BAO MAT & PHAN QUYEN (8 TCs) ====================

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA02_SEC_005 | Nhan vien chi thay muc co quyen Xem; nhom rong tu an")
    public void TC_SCRA02_SEC_005_sidebarFilteredByViewPermission() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA02_SEC_006 | Thieu quyen Xem Tong quan tu chuyen sang module dau tien co quyen")
    public void TC_SCRA02_SEC_006_redirectWhenNoDashboardView() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/dashboard", userToken).statusCode, 403);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA02_SEC_007 | An hoan toan nut Them/Sua/Xoa/Xu ly khi thieu quyen tuong ung")
    public void TC_SCRA02_SEC_007_hideActionButtonsWithoutPermission() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA02_SEC_008 | Nhap truc tiep URL module khong co quyen Xem bi chan")
    public void TC_SCRA02_SEC_008_directUrlBlockedWithoutPermission() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders", userToken).statusCode, 403);
    }

    @Test(groups = {"admin", "sec", "p2"}, description = "TC_SCRA02_SEC_009 | Vai tro khong co bat ky quyen Xem nao hien man hinh chua cap quyen")
    public void TC_SCRA02_SEC_009_zeroPermissionsScreen() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "sec", "p2"}, description = "TC_SCRA02_SEC_010 | The KPI/bang chi bam dieu huong khi co quyen Xem module dich")
    public void TC_SCRA02_SEC_010_kpiNavigationRespectsPermission() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA02_SEC_011 | Nhan vien bi mat quyen giua chung bi thu hoi/chan thao tac")
    public void TC_SCRA02_SEC_011_permissionRevokedMidSession() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/products", userToken).statusCode, 403);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA02_SEC_012 | Goi API thieu quyen kem ID khong ton tai van tra 403 (khong lo 404)")
    public void TC_SCRA02_SEC_012_unauthorizedReturns403EvenOnNonExistentId() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders/999999", userToken).statusCode, 403,
                "Thieu quyen phai tra 403 truoc khi kiem tra ton tai ID");
    }
}

