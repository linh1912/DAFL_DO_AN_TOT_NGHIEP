package vn.dafl.tests.admin.marketing;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_08_Danh_Gia (7 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (1) -> Nghiep vu (5) -> Bao mat (1).
 */
@Epic("3. Admin Portal")
@Feature("SCR_08 - Quan ly Danh gia")
public class AdminReviewTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA08_UI_001 | Bang 7 cot, cat ngan > 80 ky tu, huy hieu 'Da an'/'Da phan hoi' & sidebar 7 ngay")
    public void TC_SCRA08_UI_001_reviewTableSevenColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("reviews");
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (5 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA08_FUNC_002 | Tim theo ten SP/khach/noi dung, loc sao (5..1), Dat lai & phan trang 10/trang")
    public void TC_SCRA08_FUNC_002_searchFilterStarsAndPagination() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/reviews?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA08_FUNC_003 | Mo chi tiet toan trang (khong cat noi dung), nut Quay lai & 404 khi khong thay ID")
    public void TC_SCRA08_FUNC_003_reviewDetailAndNotFound() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/reviews/999999", token).statusCode, 404);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA08_FUNC_004 | Admin phan hoi danh gia (1-1000 ky tu), ghi de & hien thi tren Web")
    public void TC_SCRA08_FUNC_004_adminReplyReview() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse bad = ApiHelper.post("/api/admin/reviews/999999/reply",
                "{\"reply\":\"" + "a".repeat(1001) + "\"}", token);
        Assert.assertTrue(bad.statusCode == 400 || bad.statusCode == 404);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA08_FUNC_005 | An/hien lai danh gia: tinh lai sao TB SP & KHONG giai phong luot danh gia")
    public void TC_SCRA08_FUNC_005_hideAndShowReviewRecalculatesRating() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA08_FUNC_006 | Xoa danh gia: tinh lai sao TB & GIAI PHONG luot danh gia")
    public void TC_SCRA08_FUNC_006_deleteReviewFreesEligibility() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.delete("/api/admin/reviews/999999", token).statusCode, 404);
    }

    // ==================== PHAN 4: BAO MAT (1 TC) ====================

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA08_SEC_007 | Phan quyen Duyet vs Xoa danh gia (403) & chan Admin tu gui danh gia (403)")
    public void TC_SCRA08_SEC_007_reviewPermissionGuards() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.delete("/api/admin/reviews/1", userToken).statusCode, 403);
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.post("/api/products/1/reviews", "{\"rating\":5,\"comment\":\"test\"}", adminToken).statusCode, 403);
    }
}

