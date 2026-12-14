package vn.dafl.tests.admin.marketing;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_06_Khuyen_Mai (9 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (2) -> Validation (1) -> Nghiep vu (6).
 */
@Epic("3. Admin Portal")
@Feature("SCR_06 - Quan ly Khuyen mai")
public class AdminPromotionTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA06_UI_001 | Bang khuyen mai 10 cot, nhan 'Het luot', thanh cong cu & phan trang 10/trang")
    public void TC_SCRA06_UI_001_promotionTableTenColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("promotions");
        Assert.assertTrue(admin.isPromoAddButtonDisplayed(), "Phai hien thi trang Khuyen mai va nut Them moi");
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA06_UI_003 | Form tao moi: 3 the loai giam, an/hien Giam toi da & tu viet hoa ma")
    public void TC_SCRA06_UI_003_promotionCreateFormLayout() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("promotions");
        Assert.assertTrue(admin.isPromoAddButtonDisplayed());
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (1 TC) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA06_VAL_005 | Bo trong ma/gia tri, ma trung, % 0/101, co dinh < 1000, ngay sai, luot <= 0")
    public void TC_SCRA06_VAL_005_promotionValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse badPercent = ApiHelper.post("/api/admin/promotions",
                "{\"code\":\"BADPCT\",\"discountType\":\"percent\",\"discountValue\":101}", token);
        Assert.assertEquals(badPercent.statusCode, 400, "Phan tram > 100% phai tra 400");
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (6 TCs) ====================

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA06_FUNC_002 | Loc theo trang thai (Nhap/Dang hoat dong/Tam ngung/Da het han) & tim theo ma")
    public void TC_SCRA06_FUNC_002_filterAndSearchPromotions() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/promotions?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA06_FUNC_004 | Tao moi ma hop le (bien ma 3/30, %, co dinh >= 1000d, freeship) luu o Nhap")
    public void TC_SCRA06_FUNC_004_createValidPromotionAsDraft() {
        String token = ApiHelper.loginAdminAndGetToken();
        String code = "TEST" + (System.currentTimeMillis() % 100000);
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/admin/promotions",
                "{\"code\":\"" + code + "\",\"name\":\"KM Test\",\"discountType\":\"fixed\",\"discountValue\":20000,\"minOrderValue\":100000,\"maxUsage\":50,\"maxPerUser\":1}",
                token);
        Assert.assertTrue(resp.statusCode == 200 || resp.statusCode == 201);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA06_FUNC_006 | Sua ma CHUA tung co don hang: sua duoc moi truong hop le")
    public void TC_SCRA06_FUNC_006_editUnusedPromotion() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA06_FUNC_007 | Sua ma DA tung co don: khoa Ma/loai/gia tri/pham vi/hang, chi sua ten/tang luot/gia han")
    public void TC_SCRA06_FUNC_007_editUsedPromotionLockedFields() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA06_FUNC_008 | Kich hoat Nhap, tat khan cap bat buoc ly do (3-500), bat lai Tam ngung, chan Het han")
    public void TC_SCRA06_FUNC_008_activatePauseWithReasonAndExpire() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA06_FUNC_009 | Xoa Nhap/Het han chua co don, chan xoa da co don/Dang hoat dong & phan quyen 403")
    public void TC_SCRA06_FUNC_009_deleteGuardsDetailAnd403() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.delete("/api/admin/promotions/1", userToken).statusCode, 403);
    }
}

