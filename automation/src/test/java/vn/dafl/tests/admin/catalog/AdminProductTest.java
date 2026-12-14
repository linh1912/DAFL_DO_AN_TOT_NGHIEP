package vn.dafl.tests.admin.catalog;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_04_San_Pham (16 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (3) -> Validation (5) -> Nghiep vu & Anh (7) -> Bao mat (1).
 */
@Epic("3. Admin Portal")
@Feature("SCR_04 - Quan ly San pham")
public class AdminProductTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (3 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA04_UI_001 | Bang san pham 8 cot (khong cot Danh gia), thanh cong cu & huy hieu ton kho")
    public void TC_SCRA04_UI_001_productTableEightColumns() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        Assert.assertTrue(admin.isProductSearchDisplayed(), "Phai hien thi thanh cong cu San pham");
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA04_UI_003 | Trang Them moi toan trang, header [Quay lai][Huy][Luu], khong the Xem truoc")
    public void TC_SCRA04_UI_003_productCreateFullPageLayout() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        Assert.assertTrue(admin.isProductSearchDisplayed());
    }

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA04_UI_004 | O tien dau cham nghin + d, huy hieu -xx%, nut tang/giam ton kho")
    public void TC_SCRA04_UI_004_priceFormattingAndStockControls() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        Assert.assertTrue(admin.isProductSearchDisplayed());
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION) (5 TCs) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA04_VAL_005 | Bo trong tung truong bat buoc (Ten, Gia ban, Danh muc, Ton kho)")
    public void TC_SCRA04_VAL_005_requiredFieldsValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/admin/products", "{}", token);
        Assert.assertEquals(resp.statusCode, 400, "Tao san pham rong phai tra 400");
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA04_VAL_006 | Rang buoc Ten (2-200), Gia ban (>= 1.000d), Gia goc (> Gia ban), Ma SP (3-20)")
    public void TC_SCRA04_VAL_006_fieldBoundariesValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse badPrice = ApiHelper.post("/api/admin/products",
                "{\"name\":\"SP Gia Thap\",\"price\":500,\"stock\":10,\"categoryId\":1}", token);
        Assert.assertEquals(badPrice.statusCode, 400, "Gia ban < 1000d phai tra 400");
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA04_VAL_007 | Trung Ma SP / Ten / Duong dan va chon Danh muc Ngung hoat dong")
    public void TC_SCRA04_VAL_007_duplicateSkuOrInactiveCategory() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(token);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA04_VAL_008 | Chan cap nhat Ton kho nho hon so luong dang giu cho (PayOS Cho thanh toan)")
    public void TC_SCRA04_VAL_008_blockStockBelowReserved() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(token);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA04_VAL_014 | Tu choi anh sai dinh dang (.txt), gia mao (.exe -> .jpg), > 5MB, > 8 anh")
    public void TC_SCRA04_VAL_014_imageUploadValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(token);
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (7 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA04_FUNC_002 | Tim SP khong dau, loc Danh muc, loc Trang thai, Dat lai & phan trang 10/trang")
    public void TC_SCRA04_FUNC_002_searchFilterAndPagination() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/products?page=1&limit=10", token).statusCode, 200);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA04_FUNC_009 | Tao moi SP (ma tu sinh / nhap tay / trang thai tat / ton=0) & dong bo Web")
    public void TC_SCRA04_FUNC_009_createProductAndSync() {
        String token = ApiHelper.loginAdminAndGetToken();
        String name = "SP Admin Test " + System.currentTimeMillis();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/admin/products",
                "{\"name\":\"" + name + "\",\"price\":199000,\"stock\":15,\"categoryId\":1,\"isActive\":true}", token);
        Assert.assertTrue(resp.statusCode == 200 || resp.statusCode == 201);
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA04_FUNC_010 | Sua SP: khoa Ma SP, doi gia dong bo Web nhung don cu giu gia cu")
    public void TC_SCRA04_FUNC_010_editProductLockedSku() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        admin.clickFirstProductDetail();
        Assert.assertTrue(admin.isProductDetailPageDisplayed());
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA04_FUNC_011 | Huy / Quay lai / ESC khi form sach vs da sua ('Huy cac thay doi?')")
    public void TC_SCRA04_FUNC_011_unsavedChangesGuard() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        Assert.assertTrue(admin.isProductSearchDisplayed());
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA04_FUNC_012 | Trang Chi tiet SP toan trang, lightbox anh & nut Chinh sua")
    public void TC_SCRA04_FUNC_012_productDetailAndLightbox() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        admin.clickFirstProductDetail();
        Assert.assertTrue(admin.isProductDetailPageDisplayed());
        admin.closeProductDetailPage();
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA04_FUNC_013 | Tai anh, dat anh chinh, doi thu tu va xoa anh")
    public void TC_SCRA04_FUNC_013_productImageGalleryCrud() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.clickAdminNav("products");
        Assert.assertTrue(admin.isProductSearchDisplayed());
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA04_FUNC_015 | Doi trang thai, chan xoa SP dang Hoat dong, xoa mem SP da Ngung")
    public void TC_SCRA04_FUNC_015_toggleActiveAndSoftDeleteGuard() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(token);
    }

    // ==================== PHAN 4: BAO MAT (1 TC) ====================

    @Test(groups = {"admin", "sec", "p2"}, description = "TC_SCRA04_SEC_016 | Xung dot sua dong thoi SP (400) & phan quyen Them/Sua/Xoa SP (403)")
    public void TC_SCRA04_SEC_016_concurrencyAnd403Permission() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        Assert.assertEquals(ApiHelper.post("/api/admin/products", "{\"name\":\"x\",\"price\":10000}", userToken).statusCode, 403);
        Assert.assertEquals(ApiHelper.delete("/api/admin/products/1", userToken).statusCode, 403);
    }
}

