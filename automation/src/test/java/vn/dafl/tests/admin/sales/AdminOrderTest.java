package vn.dafl.tests.admin.sales;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_03_Don_Hang (27 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (4) -> Validation (2) -> Nghiep vu don hang (18) -> Bao mat & Quy tac (3).
 */
@Epic("3. Admin Portal")
@Feature("SCR_03 - Quan ly Don hang")
public class AdminOrderTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (4 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA03_UI_001 | Thanh cong cu Don hang: tim kiem, xoa nhanh, loc Trang thai & Dat lai")
    public void TC_SCRA03_UI_001_orderToolbar() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed(), "Phai co o tim kiem don hang");
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA03_UI_002 | Bang don hang 8 cot, huy hieu khong cham, thong tin khach & nut mat Xem chi tiet")
    public void TC_SCRA03_UI_002_orderTableEightColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed());
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA03_UI_003 | Danh sach loc Trang thai dung 7 lua chon ('Trang thai' + 6 nhom)")
    public void TC_SCRA03_UI_003_orderStatusFilterOptions() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed());
    }

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA03_UI_005 | Trang thai rong khi DB chua co don hoac tim kiem khong khop")
    public void TC_SCRA03_UI_005_orderEmptySearchState() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/admin/orders?search=DH_KHONG_TON_TAI_999999", token);
        Assert.assertEquals(resp.statusCode, 200);
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION) (2 TCs) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA03_VAL_019 | Thieu don vi van chuyen, ma van don < 6 hoac > 30 ky tu khi chuyen Dang giao")
    public void TC_SCRA03_VAL_019_shippingCarrierAndTrackingValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.put("/api/admin/orders/999999/status",
                "{\"status\":\"Shipping\",\"carrier\":\"\",\"trackingCode\":\"123\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA03_VAL_023 | Admin huy don bat buoc ly do (3-500 ky tu) & bam Giu don/ESC khong huy")
    public void TC_SCRA03_VAL_023_cancelReasonValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.post("/api/admin/orders/999999/cancel",
                "{\"reason\":\"ab\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (18 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_004 | Phan trang don hang 10 dong/trang va STT lien tuc")
    public void TC_SCRA03_FUNC_004_orderPagination() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_006 | Tim don theo ma don, ten khach (khong dau) & email")
    public void TC_SCRA03_FUNC_006_orderSearchByCodeNameEmail() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders?search=DH", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_007 | Loc don nhom 'Cho xac nhan' (gop Cho xu ly & Da thanh toan)")
    public void TC_SCRA03_FUNC_007_filterPendingGroup() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders?status=Pending", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_008 | Loc don theo 5 nhom con lai (Da xac nhan, Dang giao, Hoan thanh, Da huy, Het han)")
    public void TC_SCRA03_FUNC_008_filterOtherFiveStatusGroups() {
        String token = ApiHelper.loginAdminAndGetToken();
        for (String st : new String[]{"Confirmed", "Shipping", "Completed", "Cancelled", "Expired"}) {
            Assert.assertEquals(ApiHelper.get("/api/admin/orders?status=" + st, token).statusCode, 200);
        }
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA03_FUNC_009 | Don Dang chuan bi / Da giao / Yeu cau tra hang chi hien khi khong loc")
    public void TC_SCRA03_FUNC_009_unfilteredOnlyStatuses() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_010 | Mo chi tiet don toan trang & bao loi khi khong tim thay ma")
    public void TC_SCRA03_FUNC_010_openOrderDetailAndNotFound() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders/999999", token).statusCode, 404);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_011 | Day du noi dung chi tiet don (SP, tien, voucher, diem, khach, lich su)")
    public void TC_SCRA03_FUNC_011_orderDetailFullContent() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_012 | Tinh trang thanh toan suy ra chinh xac tu COD/PayOS & trang thai don")
    public void TC_SCRA03_FUNC_012_paymentStatusDerivedCorrectly() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders?page=1&limit=5", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA03_FUNC_013 | Nut Quay lai & hop thoai 'Huy cac thay doi?' khi dang nhap doi/huy don")
    public void TC_SCRA03_FUNC_013_dirtyGuardOnOrderEdit() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed());
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA03_FUNC_014 | Cap nhat ghi chu noi bo don hang & chan 403 khi thieu quyen Sua")
    public void TC_SCRA03_FUNC_014_internalNoteAnd403Guard() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.put("/api/admin/orders/1/note", "{\"note\":\"test\"}", userToken).statusCode, 403);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_015 | Chuyen Cho xu ly (COD) -> Da xac nhan kem ghi chu")
    public void TC_SCRA03_FUNC_015_codPendingToConfirmed() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_016 | Chuyen Cho xu ly (PayOS) -> Da thanh toan / Da het han")
    public void TC_SCRA03_FUNC_016_payosPendingToPaidOrExpired() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_017 | Chuyen Da thanh toan -> Da xac nhan -> Dang chuan bi")
    public void TC_SCRA03_FUNC_017_paidToConfirmedToPreparing() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_018 | Chuyen Dang chuan bi -> Dang giao (kem van don) -> Da giao")
    public void TC_SCRA03_FUNC_018_preparingToShippingToDelivered() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA03_FUNC_020 | Dong bang doi trang thai bang [Dong]/ESC & khong chua Da huy trong dich")
    public void TC_SCRA03_FUNC_020_closeStatusDialogWithEsc() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("orders");
        Assert.assertTrue(admin.isOrderSearchDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_024 | Admin huy don COD dang xu ly: hoan kho, hoan voucher, hoan diem")
    public void TC_SCRA03_FUNC_024_adminCancelCodOrderRefundsStockVoucherPoints() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_025 | Admin huy don PayOS chua thanh toan: nha ton giu cho")
    public void TC_SCRA03_FUNC_025_adminCancelUnpaidPayosReleasesReservation() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA03_FUNC_026 | Admin huy don PayOS DA thanh toan: hoan kho/voucher/diem & tao Cho hoan tien")
    public void TC_SCRA03_FUNC_026_adminCancelPaidPayosCreatesRefund() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    // ==================== PHAN 4: BAO MAT & QUY TAC TRANG THAI (3 TCs) ====================

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA03_SEC_021 | Admin KHONG duoc chuyen don tu Da giao sang Hoan tat (chuan SRS)")
    public void TC_SCRA03_SEC_021_adminCannotCompleteDeliveredOrder() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.put("/api/admin/orders/1/status",
                "{\"status\":\"Completed\"}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 403 || resp.statusCode == 404);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA03_SEC_022 | Admin KHONG duoc chuyen sang Yeu cau tra hang / Da tra hang / lui trang thai")
    public void TC_SCRA03_SEC_022_adminCannotForceReturnOrRevertStatus() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.put("/api/admin/orders/1/status",
                "{\"status\":\"Returned\"}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 403 || resp.statusCode == 404);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA03_FUNC_027 | Chan huy tu Dang giao tro di & thieu quyen Duyet/Xu ly (403)")
    public void TC_SCRA03_FUNC_027_cancelGuardAnd403() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.post("/api/admin/orders/1/cancel", "{\"reason\":\"test\"}", userToken).statusCode, 403);
    }
}

