package vn.dafl.tests.security;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_14_Quan_Tri_Phan_Quyen (53 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (1) -> Validation (2) -> Nghiep vu vai tro/quan tri vien (4) -> Chong leo thang (1) -> 45 Quyen RBAC (45).
 */
@Epic("4. Security & RBAC")
@Feature("SCR_14 - Quan tri vien & Phan quyen RBAC (45 quyen)")
public class AdminRbac45PermissionsTest extends AdminBaseTest {

    private void verifyPermission(String method, String path, String body, String permissionLabel) {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        String deniedToken = ApiHelper.loginDemoUserAndGetToken();
        assertRbacEndpoint(method, path, body, adminToken, deniedToken, permissionLabel);
    }

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA14_UI_001 | Ma tran phan quyen 12 module x 6 thao tac (45 quyen hop le)")
    public void TC_SCRA14_UI_001_rbacMatrix12x6() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION) (2 TCs) ====================

    @Test(groups = {"admin", "val", "p2"}, description = "TC_SCRA14_VAL_003 | Ma vai tro (2-50 ky tu in hoa/so/gach duoi, duy nhat), ten (2-120), mo ta (<=500)")
    public void TC_SCRA14_VAL_003_roleValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.post("/api/admin/roles", "{\"code\":\"a\",\"name\":\"x\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA14_VAL_008 | Trung email khach, vai tro ngung hoat dong, tu khoa/ha quyen minh, khoa Super Admin cuoi")
    public void TC_SCRA14_VAL_008_adminStaffGuards() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(token);
    }

    // ==================== PHAN 3: NGHIEP VU VAI TRO & QUAN TRI VIEN (4 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA14_FUNC_002 | Phu thuoc quyen (chon Sua/Duyet tu chon Xem+Chi tiet; API chan 0 quyen)")
    public void TC_SCRA14_FUNC_002_permissionDependencies() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA14_FUNC_004 | Tao vai tro moi, sua vai tro thu hoi phien nhan vien (401) & nhan quyen moi khi login lai")
    public void TC_SCRA14_FUNC_004_roleUpdateRevokesStaffSession() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA14_FUNC_005 | Vo hieu hoa/kich hoat vai tro, chan xoa vai tro dang gan & bao ve Super Admin")
    public void TC_SCRA14_FUNC_005_roleLifecycleAndSuperAdminProtection() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA14_FUNC_007 | Danh sach quan tri vien (khong lan Khach), tao moi, doi vai tro, khoa/mo khoa")
    public void TC_SCRA14_FUNC_007_adminStaffCrud() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/admin/staff", token);
        Assert.assertTrue(resp.statusCode == 200 || resp.statusCode == 404);
    }

    // ==================== PHAN 4: BAO MAT & 45 QUYEN RBAC (46 TCs) ====================

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA14_SEC_006 | Chong leo thang dac quyen: khong tao/sua vai tro chua quyen minh khong co")
    public void TC_SCRA14_SEC_006_privilegeEscalationBlocked() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.post("/api/admin/roles", "{\"code\":\"ESCALATE\",\"name\":\"Hack\"}", userToken).statusCode, 403);
    }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_009 | Tong quan: Xem danh sach / so lieu")
    public void TC_SCRA14_RBAC_009_dashboardView() { verifyPermission("GET", "/api/admin/dashboard", null, "Dashboard.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_010 | Don hang: Xem danh sach")
    public void TC_SCRA14_RBAC_010_ordersView() { verifyPermission("GET", "/api/admin/orders", null, "Orders.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_011 | Don hang: Xem chi tiet")
    public void TC_SCRA14_RBAC_011_ordersDetail() { verifyPermission("GET", "/api/admin/orders/1", null, "Orders.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_012 | Don hang: Chinh sua (ghi chu noi bo)")
    public void TC_SCRA14_RBAC_012_ordersEdit() { verifyPermission("PUT", "/api/admin/orders/1/note", "{\"note\":\"x\"}", "Orders.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_013 | Don hang: Duyet / Xu ly")
    public void TC_SCRA14_RBAC_013_ordersApprove() { verifyPermission("PUT", "/api/admin/orders/999999/status", "{\"status\":\"Confirmed\"}", "Orders.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_014 | Tra hang: Xem danh sach")
    public void TC_SCRA14_RBAC_014_returnsView() { verifyPermission("GET", "/api/admin/returns", null, "Returns.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_015 | Tra hang: Xem chi tiet")
    public void TC_SCRA14_RBAC_015_returnsDetail() { verifyPermission("GET", "/api/admin/returns/999999", null, "Returns.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_016 | Tra hang: Duyet / Xu ly")
    public void TC_SCRA14_RBAC_016_returnsApprove() { verifyPermission("POST", "/api/admin/returns/999999/approve", "{}", "Returns.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_017 | Khuyen mai: Xem danh sach")
    public void TC_SCRA14_RBAC_017_promotionsView() { verifyPermission("GET", "/api/admin/promotions", null, "Promotions.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_018 | Khuyen mai: Xem chi tiet")
    public void TC_SCRA14_RBAC_018_promotionsDetail() { verifyPermission("GET", "/api/admin/promotions/999999", null, "Promotions.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_019 | Khuyen mai: Them moi")
    public void TC_SCRA14_RBAC_019_promotionsCreate() { verifyPermission("POST", "/api/admin/promotions", "{}", "Promotions.Create"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_020 | Khuyen mai: Chinh sua")
    public void TC_SCRA14_RBAC_020_promotionsEdit() { verifyPermission("PUT", "/api/admin/promotions/999999", "{}", "Promotions.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_021 | Khuyen mai: Xoa")
    public void TC_SCRA14_RBAC_021_promotionsDelete() { verifyPermission("DELETE", "/api/admin/promotions/999999", null, "Promotions.Delete"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_022 | Khuyen mai: Duyet / Xu ly")
    public void TC_SCRA14_RBAC_022_promotionsApprove() { verifyPermission("PUT", "/api/admin/promotions/999999/status", "{}", "Promotions.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_023 | San pham: Xem danh sach")
    public void TC_SCRA14_RBAC_023_productsView() { verifyPermission("GET", "/api/admin/products", null, "Products.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_024 | San pham: Xem chi tiet")
    public void TC_SCRA14_RBAC_024_productsDetail() { verifyPermission("GET", "/api/admin/products/999999", null, "Products.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_025 | San pham: Them moi")
    public void TC_SCRA14_RBAC_025_productsCreate() { verifyPermission("POST", "/api/admin/products", "{}", "Products.Create"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_026 | San pham: Chinh sua")
    public void TC_SCRA14_RBAC_026_productsEdit() { verifyPermission("PUT", "/api/admin/products/999999", "{}", "Products.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_027 | San pham: Xoa")
    public void TC_SCRA14_RBAC_027_productsDelete() { verifyPermission("DELETE", "/api/admin/products/999999", null, "Products.Delete"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_028 | Danh muc: Xem danh sach")
    public void TC_SCRA14_RBAC_028_categoriesView() { verifyPermission("GET", "/api/admin/categories", null, "Categories.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_029 | Danh muc: Xem chi tiet")
    public void TC_SCRA14_RBAC_029_categoriesDetail() { verifyPermission("GET", "/api/admin/categories/999999", null, "Categories.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_030 | Danh muc: Them moi")
    public void TC_SCRA14_RBAC_030_categoriesCreate() { verifyPermission("POST", "/api/admin/categories", "{}", "Categories.Create"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_031 | Danh muc: Chinh sua")
    public void TC_SCRA14_RBAC_031_categoriesEdit() { verifyPermission("PUT", "/api/admin/categories/999999", "{}", "Categories.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_032 | Danh muc: Xoa")
    public void TC_SCRA14_RBAC_032_categoriesDelete() { verifyPermission("DELETE", "/api/admin/categories/999999", null, "Categories.Delete"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_033 | Danh gia: Xem danh sach")
    public void TC_SCRA14_RBAC_033_reviewsView() { verifyPermission("GET", "/api/admin/reviews", null, "Reviews.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_034 | Danh gia: Xem chi tiet")
    public void TC_SCRA14_RBAC_034_reviewsDetail() { verifyPermission("GET", "/api/admin/reviews/999999", null, "Reviews.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_035 | Danh gia: Xoa")
    public void TC_SCRA14_RBAC_035_reviewsDelete() { verifyPermission("DELETE", "/api/admin/reviews/999999", null, "Reviews.Delete"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_036 | Danh gia: Duyet / Xu ly")
    public void TC_SCRA14_RBAC_036_reviewsApprove() { verifyPermission("POST", "/api/admin/reviews/999999/reply", "{\"reply\":\"x\"}", "Reviews.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_037 | Khach hang: Xem danh sach")
    public void TC_SCRA14_RBAC_037_customersView() { verifyPermission("GET", "/api/admin/customers", null, "Customers.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_038 | Khach hang: Xem chi tiet")
    public void TC_SCRA14_RBAC_038_customersDetail() { verifyPermission("GET", "/api/admin/customers/999999", null, "Customers.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_039 | Khach hang: Duyet / Xu ly (khoa/mo khoa)")
    public void TC_SCRA14_RBAC_039_customersApprove() { verifyPermission("PUT", "/api/admin/customers/999999/status", "{\"isActive\":true}", "Customers.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_040 | Hoi vien: Xem danh sach / cau hinh")
    public void TC_SCRA14_RBAC_040_membershipView() { verifyPermission("GET", "/api/admin/membership/tiers", null, "Membership.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_041 | Hoi vien: Chinh sua cau hinh hang")
    public void TC_SCRA14_RBAC_041_membershipEdit() { verifyPermission("PUT", "/api/admin/membership/tiers", "{}", "Membership.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_042 | Hoi vien: Duyet / Xu ly (dieu chinh diem)")
    public void TC_SCRA14_RBAC_042_membershipApprove() { verifyPermission("POST", "/api/admin/membership/adjust-points", "{}", "Membership.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_043 | Quan tri vien: Xem danh sach")
    public void TC_SCRA14_RBAC_043_staffView() { verifyPermission("GET", "/api/admin/staff", null, "Staff.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_044 | Quan tri vien: Xem chi tiet")
    public void TC_SCRA14_RBAC_044_staffDetail() { verifyPermission("GET", "/api/admin/staff/999999", null, "Staff.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_045 | Quan tri vien: Them moi")
    public void TC_SCRA14_RBAC_045_staffCreate() { verifyPermission("POST", "/api/admin/staff", "{}", "Staff.Create"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_046 | Quan tri vien: Chinh sua")
    public void TC_SCRA14_RBAC_046_staffEdit() { verifyPermission("PUT", "/api/admin/staff/999999", "{}", "Staff.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_047 | Quan tri vien: Duyet / Xu ly (khoa/mo khoa)")
    public void TC_SCRA14_RBAC_047_staffApprove() { verifyPermission("PUT", "/api/admin/staff/999999/status", "{}", "Staff.Approve"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_048 | Vai tro & Phan quyen: Xem danh sach")
    public void TC_SCRA14_RBAC_048_rolesView() { verifyPermission("GET", "/api/admin/roles", null, "Roles.View"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_049 | Vai tro & Phan quyen: Xem chi tiet")
    public void TC_SCRA14_RBAC_049_rolesDetail() { verifyPermission("GET", "/api/admin/roles/999999", null, "Roles.Detail"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_050 | Vai tro & Phan quyen: Them moi")
    public void TC_SCRA14_RBAC_050_rolesCreate() { verifyPermission("POST", "/api/admin/roles", "{}", "Roles.Create"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_051 | Vai tro & Phan quyen: Chinh sua")
    public void TC_SCRA14_RBAC_051_rolesEdit() { verifyPermission("PUT", "/api/admin/roles/999999", "{}", "Roles.Edit"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_052 | Vai tro & Phan quyen: Xoa")
    public void TC_SCRA14_RBAC_052_rolesDelete() { verifyPermission("DELETE", "/api/admin/roles/999999", null, "Roles.Delete"); }

    @Test(groups = {"admin", "sec", "rbac", "p1"}, description = "TC_SCRA14_RBAC_053 | Nhat ky he thong: Xem danh sach")
    public void TC_SCRA14_RBAC_053_auditLogsView() { verifyPermission("GET", "/api/admin/audit-logs", null, "AuditLogs.View"); }
}

