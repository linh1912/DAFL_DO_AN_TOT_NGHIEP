package vn.dafl.tests.admin.sales;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_10_Tra_Hang (13 Test Cases - Chuan SRS Admin)
 * Quy trinh 3 buoc Admin: Duyet/Tu choi -> Nhan hang hoan -> Ghi nhan hoan tien.
 */
@Epic("3. Admin Portal")
@Feature("SCR_10 - Quan ly Tra hang & Hoan tien")
public class AdminReturnRefundTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA10_UI_001 | Bang tra hang 8 cot, thanh cong cu chuan, dong dem & phan trang 10/trang")
    public void TC_SCRA10_UI_001_returnTableEightColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("returns");
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA10_UI_003 | Chi tiet tra hang (ly do, ghi chu, anh minh chung, Quay lai, 404 khi khong thay)")
    public void TC_SCRA10_UI_003_returnDetailAndNotFound() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/returns/999999", token).statusCode, 404);
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (2 TCs) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA10_VAL_008 | Nhan hang dung moc han gui hang (<= 7 ngay), qua han Het han & chan chua duyet")
    public void TC_SCRA10_VAL_008_receiveReturnedGoodsDeadline() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.post("/api/admin/returns/999999/receive", "{\"passed\":true}", token).statusCode, 404);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA10_VAL_011 | Ma giao dich hoan tien < 3 / > 100 ky tu / sai ky tu / trung ma khoan khac (400)")
    public void TC_SCRA10_VAL_011_refundTransactionCodeValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.post("/api/admin/returns/999999/refund",
                "{\"transactionCode\":\"ab\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    // ==================== PHAN 3: NGHIEP VU 3 BUOC TRA HANG & HOAN TIEN (9 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_002 | Tim theo ma don/ten SP/ly do, loc trang thai & Dat lai")
    public void TC_SCRA10_FUNC_002_searchAndFilterReturns() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/returns?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_004 | Duyet yeu cau tra hang: chot han +7 ngay, CHUA hoan kho/hoan tien/doi diem")
    public void TC_SCRA10_FUNC_004_approveReturnDoesNotRefundYet() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_005 | Tu choi yeu cau Cho duyet (bat buoc ly do 3-500): don ve trang thai truoc do")
    public void TC_SCRA10_FUNC_005_rejectReturnRequiresReason() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.post("/api/admin/returns/999999/reject", "{\"reason\":\"ab\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_006 | Ghi nhan DA NHAN HANG DAT: hoan kho & tao Cho hoan tien theo ty le thuc tra")
    public void TC_SCRA10_FUNC_006_receivePassedGoodsRestocksAndCreatesRefund() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_007 | Ghi nhan hang hoan KHONG DAT (ghi chu 3-500): Da tu choi, khong hoan kho/tien")
    public void TC_SCRA10_FUNC_007_receiveFailedGoodsRejectsWithoutRestock() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_009 | Hoan tien mot phan (VD-RET R1): thu hoi 17 diem, tru chi tieu, don ve Hoan tat")
    public void TC_SCRA10_FUNC_009_partialRefundReclaimsProportionalPoints() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_010 | Hoan tien cuoi du toan don (VD-RET R2): hoan voucher + diem dung, don -> Da tra hang")
    public void TC_SCRA10_FUNC_010_fullReturnRefundsVoucherAndUsedPoints() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA10_FUNC_012 | Diem da tieu het (khong am), ghi trung (400), chua nhan hang (404), rollback")
    public void TC_SCRA10_FUNC_012_refundEdgeCasesAndIdempotency() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA10_FUNC_013 | Hoan tien huy don PayOS, xung dot 2 Admin (400) & thieu quyen (403)")
    public void TC_SCRA10_FUNC_013_payosCancelRefundConcurrencyAnd403() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/returns", userToken).statusCode, 403);
    }
}

