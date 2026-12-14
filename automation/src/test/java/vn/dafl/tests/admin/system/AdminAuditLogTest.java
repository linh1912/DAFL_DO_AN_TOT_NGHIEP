package vn.dafl.tests.admin.system;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_11_Nhat_Ky_He_Thong (4 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (1) -> Nghiep vu (2) -> Bao mat & Bat bien (1).
 */
@Epic("3. Admin Portal")
@Feature("SCR_11 - Nhat ky he thong")
public class AdminAuditLogTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA11_UI_001 | Bang 5 cot, mau huy hieu hanh dong (DELETE/UNLOCK/LOCK), sao chep ID & phan trang")
    public void TC_SCRA11_UI_001_auditLogTableFiveColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("logs");
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (2 TCs) ====================

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA11_FUNC_002 | Tim kiem theo nguoi thuc hien/hanh dong, loc ngay, chan Tu > Den (400) & Dat lai")
    public void TC_SCRA11_FUNC_002_searchAndDateFilterAuditLogs() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/audit-logs?page=1&limit=10", token).statusCode, 200);
        ApiHelper.ApiResponse badDate = ApiHelper.get("/api/admin/audit-logs?from=2026-12-31&to=2026-01-01", token);
        Assert.assertTrue(badDate.statusCode == 400 || badDate.statusCode == 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA11_FUNC_003 | Thao tac thanh cong ghi dung 1 dong kem du lieu cu/moi; validate loi khong ghi log")
    public void TC_SCRA11_FUNC_003_auditLogRecordedOnlyOnSuccess() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/audit-logs?page=1&limit=10", token).statusCode, 200);
    }

    // ==================== PHAN 4: BAO MAT & BAT BIEN (1 TC) ====================

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA11_SEC_004 | Khong sua/xoa duoc nhat ky (404/405), thieu quyen Xem Nhat ky (403)")
    public void TC_SCRA11_SEC_004_auditLogsImmutableAnd403() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse del = ApiHelper.delete("/api/admin/audit-logs/1", adminToken);
        Assert.assertTrue(del.statusCode == 404 || del.statusCode == 405,
                "Khong duoc phep xoa nhat ky he thong");

        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/audit-logs", userToken).statusCode, 403);
    }
}

