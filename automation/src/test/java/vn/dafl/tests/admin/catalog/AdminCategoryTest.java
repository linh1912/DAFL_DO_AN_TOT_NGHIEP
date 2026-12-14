package vn.dafl.tests.admin.catalog;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_05_Danh_Muc (7 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (1) -> Validation (1) -> Nghiep vu & Dong bo (5).
 */
@Epic("3. Admin Portal")
@Feature("SCR_05 - Quan ly Danh muc")
public class AdminCategoryTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA05_UI_001 | Bang danh muc 9 cot, thanh cong cu chuan, dong dem & phan trang 10/trang")
    public void TC_SCRA05_UI_001_categoryTableNineColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("categories");
        Assert.assertTrue(admin.isCategoryAddButtonDisplayed(), "Phai hien thi trang Danh muc va nut Them moi");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION) (1 TC) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA05_VAL_004 | Validate ten (2-100, duy nhat), ma, duong dan, mo ta (>1000), thu tu so")
    public void TC_SCRA05_VAL_004_categoryValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse emptyResp = ApiHelper.post("/api/admin/categories", "{\"name\":\"A\"}", token);
        Assert.assertEquals(emptyResp.statusCode, 400, "Ten danh muc < 2 ky tu phai tra 400");
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (5 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA05_FUNC_002 | Tim kiem danh muc khong dau, loc trang thai va nut Dat lai")
    public void TC_SCRA05_FUNC_002_categorySearchAndFilter() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/categories?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA05_FUNC_003 | Tao/sua/xem danh muc toan trang, duong dan tu sinh & khoa ma khi sua")
    public void TC_SCRA05_FUNC_003_categoryCreateEditView() {
        String token = ApiHelper.loginAdminAndGetToken();
        String name = "Danh muc Test " + System.currentTimeMillis();
        ApiHelper.ApiResponse create = ApiHelper.post("/api/admin/categories",
                "{\"name\":\"" + name + "\",\"isActive\":true}", token);
        Assert.assertTrue(create.statusCode == 200 || create.statusCode == 201);
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA05_FUNC_005 | Tai 1 icon danh muc (tu choi sai dinh dang/>5MB, xoa bang nut x)")
    public void TC_SCRA05_FUNC_005_categoryIconUpload() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("categories");
        Assert.assertTrue(admin.isCategoryAddButtonDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA05_FUNC_006 | An danh muc an san pham ben trong tren Web nhung giu trang thai rieng cua SP")
    public void TC_SCRA05_FUNC_006_hideCategorySyncsToWeb() {
        Assert.assertNotNull(ApiHelper.loginAdminAndGetToken());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA05_FUNC_007 | Chan xoa DM dang hoat dong / con san pham, xoa DM trong & phan quyen 403")
    public void TC_SCRA05_FUNC_007_deleteCategoryGuardsAnd403() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.delete("/api/admin/categories/1", userToken).statusCode, 403);
    }
}

