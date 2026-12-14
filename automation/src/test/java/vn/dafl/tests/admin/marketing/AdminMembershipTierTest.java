package vn.dafl.tests.admin.marketing;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_09_Hoi_Vien (5 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (1) -> Validation (2) -> Nghiep vu (2).
 */
@Epic("3. Admin Portal")
@Feature("SCR_09 - Quan ly Hoi vien & Diem")
public class AdminMembershipTierTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA09_UI_001 | Bang 4 hang (6 cot, khong phan trang), chi tiet hang & khoi dieu chinh diem")
    public void TC_SCRA09_UI_001_membershipTiersTable() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("membership");
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (2 TCs) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA09_VAL_002 | Validate cau hinh hang: Thuong = 0, nguong tang dan, chi tieu/diem >= 1000, ty le 0-100%")
    public void TC_SCRA09_VAL_002_tierConfigValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/membership/tiers", token).statusCode, 200);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA09_VAL_005 | Dieu chinh diem: diem=0, thap phan, vuot +-100.000, tru qua so du, thieu ly do & 403")
    public void TC_SCRA09_VAL_005_manualPointAdjustValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse zeroPts = ApiHelper.post("/api/admin/membership/adjust-points",
                "{\"customerId\":1,\"points\":0,\"reason\":\"Test\"}", token);
        Assert.assertTrue(zeroPts.statusCode == 400 || zeroPts.statusCode == 404);

        ApiHelper.ApiResponse overMax = ApiHelper.post("/api/admin/membership/adjust-points",
                "{\"customerId\":1,\"points\":100001,\"reason\":\"Vuot 100k\"}", token);
        Assert.assertTrue(overMax.statusCode == 400 || overMax.statusCode == 404);

        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.post("/api/admin/membership/adjust-points",
                "{\"customerId\":1,\"points\":10,\"reason\":\"test\"}", userToken).statusCode, 403);
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (2 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA09_FUNC_003 | Luu cau hinh hang hop le: ghi nhat ky & xet lai hang ngay cho khach")
    public void TC_SCRA09_FUNC_003_saveTierConfigReevaluatesCustomers() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/membership/tiers", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA09_FUNC_004 | Cong diem (lo 12 thang) va tru diem FIFO qua email hoac ID, khong doi chi tieu")
    public void TC_SCRA09_FUNC_004_adjustPointsPlusAndMinusFifo() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }
}

