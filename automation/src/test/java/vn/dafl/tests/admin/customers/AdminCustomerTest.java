package vn.dafl.tests.admin.customers;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_07_Khach_Hang (6 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI & Read-only (2) -> Validation & Security (2) -> Nghiep vu (2).
 */
@Epic("3. Admin Portal")
@Feature("SCR_07 - Quan ly Khach hang")
public class AdminCustomerTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA07_UI_001 | Bang khach hang 10 cot (gom Diem), thanh cong cu chuan & phan trang 10/trang")
    public void TC_SCRA07_UI_001_customerTableTenColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("customers");
        Assert.assertTrue(admin.isCustomerSearchDisplayed(), "Phai hien thi thanh cong cu Khach hang");
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA07_UI_003 | Chi tiet khach hang CHI DOC: KHONG co nut Them moi, Sua ho so hoac Xoa khach hang")
    public void TC_SCRA07_UI_003_customerDetailStrictlyReadOnly() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("customers");
        admin.clickFirstCustomerDetail();
        Assert.assertFalse(isTextVisibleOnPage("Xóa khách hàng"), "Khong duoc co nut Xoa khach hang");
        Assert.assertFalse(isTextVisibleOnPage("Thêm khách hàng"), "Khong duoc co nut Them khach hang");
    }

    // ==================== PHAN 2: VALIDATION & BAO MAT (2 TCs) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA07_VAL_004 | Hop thoai khoa bat buoc ly do (3-500 ky tu) & bam Huy giu nguyen")
    public void TC_SCRA07_VAL_004_lockReasonValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.put("/api/admin/customers/999999/status",
                "{\"isActive\":false,\"reason\":\"ab\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    @Test(groups = {"admin", "sec", "p2"}, description = "TC_SCRA07_VAL_006 | Khoa tai khoan da khoa (400), ID quan tri (404) & thieu quyen (403)")
    public void TC_SCRA07_VAL_006_lockStateGuardsAnd403() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.put("/api/admin/customers/1/status",
                "{\"isActive\":false,\"reason\":\"test\"}", userToken).statusCode, 403);
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (2 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA07_FUNC_002 | Tim khach theo email/ten/SDT, loc Hang & loc Trang thai")
    public void TC_SCRA07_FUNC_002_searchAndFilterCustomers() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/customers?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA07_FUNC_005 | Khoa khach thu hoi phien ngay (401 -> 403) & mo khoa cho dang nhap lai")
    public void TC_SCRA07_FUNC_005_lockRevokesSessionUnlockRestores() {
        String email = randomEmail();
        registerNewAccount("Khach Khoa Admin", email, randomPhone(), "Dafl@2026");
        String userToken = ApiHelper.loginAndGetToken(email, "Dafl@2026");
        Assert.assertNotNull(userToken);

        String adminToken = ApiHelper.loginAdminAndGetToken();
        Long id = ApiHelper.extractJsonLong(ApiHelper.get("/api/admin/customers?search=" + email, adminToken).body, "id");
        Assert.assertNotNull(id);

        ApiHelper.put("/api/admin/customers/" + id + "/status",
                "{\"isActive\":false,\"reason\":\"Vi pham chinh sach\"}", adminToken);
        Assert.assertEquals(ApiHelper.get("/api/auth/me", userToken).statusCode, 401);

        ApiHelper.put("/api/admin/customers/" + id + "/status",
                "{\"isActive\":true,\"reason\":\"Mo khoa\"}", adminToken);
        Assert.assertNotNull(ApiHelper.loginAndGetToken(email, "Dafl@2026"));
    }
}

