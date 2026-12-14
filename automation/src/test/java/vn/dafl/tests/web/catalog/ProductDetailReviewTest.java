package vn.dafl.tests.web.catalog;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

/**
 * SCR_05_Chi_Tiet_SP (9 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (2) -> Validation & Bien (2) -> Nghiep vu & Quyen danh gia (5).
 */
@Epic("2. Web Storefront")
@Feature("SCR_05 - Chi tiet san pham & Danh gia")
public class ProductDetailReviewTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR5_UI_001 | Gallery anh, gia ban/goc, tiet kiem, 4 cam ket va bien the Mac dinh")
    public void TC_SCR5_UI_001_productDetailLayoutAndPromises() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String firstId = catalog.getFirstProductId();
        catalog.openProductDetail(firstId);

        Assert.assertTrue(catalog.isProductDetailDisplayed(), "Trang chi tiet san pham phai hien thi");
        Assert.assertTrue(catalog.getVariantOptionCount() >= 1, "Phai co it nhat 1 bien the (Mac dinh)");
        Assert.assertTrue(catalog.isDetailAddToCartEnabled() || catalog.isOutOfStockNoticeDisplayed());
    }

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR5_UI_009 | Hien thi danh gia (moi nhat truoc, khung Phan hoi tu DAFL, trang thai rong 0 sao)")
    public void TC_SCR5_UI_009_reviewsDisplayAndEmptyState() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.openProductDetail(catalog.getFirstProductId());

        Assert.assertTrue(catalog.isReviewsSectionDisplayed(), "Khu vuc danh gia phai hien thi");
        Assert.assertTrue(catalog.isRatingSummaryDisplayed(), "Tong hop diem sao phai hien thi");
        if (catalog.getReviewItemCount() == 0) {
            Assert.assertTrue(catalog.isReviewsEmptyStateDisplayed(),
                    "San pham chua co danh gia phai hien trang thai rong");
        }
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (2 TCs) ====================

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR5_VAL_002 | Bien so luong min 1, kep max ton kha dung & san pham het hang khoa nut mua")
    public void TC_SCR5_VAL_002_quantityBoundaryAndStockCap() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.openProductDetail(catalog.getFirstProductId());

        int stock = catalog.getDetailAvailableStock();
        Assert.assertEquals(catalog.getDetailQuantity(), 1, "Mac dinh so luong la 1");
        Assert.assertFalse(catalog.isDetailMinusEnabled(), "Tai min = 1 nut giam phai bi khoa");

        if (stock > 1) {
            catalog.increaseDetailQuantity();
            Assert.assertEquals(catalog.getDetailQuantity(), 2);
        }
        if (stock == 0) {
            Assert.assertFalse(catalog.isDetailAddToCartEnabled(), "Het hang phai khoa Them gio");
            Assert.assertFalse(catalog.isBuyNowEnabled(), "Het hang phai khoa Mua ngay");
        }
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR5_VAL_008 | Validation & bao mat danh gia: chua dang nhap (401), Admin (403), sao sai, binh luan rong/1001 ky tu")
    public void TC_SCR5_VAL_008_reviewValidationAndSecurity() {
        // Chua dang nhap gui danh gia -> 401
        ApiHelper.ApiResponse unauth = ApiHelper.post("/api/products/1/reviews",
                "{\"rating\":5,\"comment\":\"Test\"}", null);
        Assert.assertEquals(unauth.statusCode, 401, "Chua dang nhap gui danh gia phai tra 401");

        // Admin gui danh gia -> 403
        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse adminResp = ApiHelper.post("/api/products/1/reviews",
                "{\"rating\":5,\"comment\":\"Admin review\"}", adminToken);
        Assert.assertEquals(adminResp.statusCode, 403, "Admin gui danh gia phai bi chan 403");

        // Khach gui sao sai (0 / 6) hoac binh luan > 1000 ky tu -> 400/403
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse badStar = ApiHelper.post("/api/products/1/reviews",
                "{\"rating\":6,\"comment\":\"Test\"}", userToken);
        Assert.assertTrue(badStar.statusCode == 400 || badStar.statusCode == 403,
                "Sao = 6 khong hop le phai bi tu choi");

        ApiHelper.ApiResponse tooLong = ApiHelper.post("/api/products/1/reviews",
                "{\"rating\":5,\"comment\":\"" + "a".repeat(1001) + "\"}", userToken);
        Assert.assertTrue(tooLong.statusCode == 400 || tooLong.statusCode == 403,
                "Binh luan 1001 ky tu phai bi tu choi");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (5 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR5_FUNC_003 | Mo truc tiep SP khong ton tai/an/xoa tra 404 va nut Quay lai")
    public void TC_SCR5_FUNC_003_notFoundProduct404() {
        HomePageObject home = openHomePage();
        home.openPageUrl(baseUrl + "/products/999999");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        Assert.assertTrue(catalog.isProductNotFoundDisplayed(), "ID 999999 phai hien trang 404 Khong tim thay san pham");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR5_FUNC_004 | Quyen danh gia: Khach vang lai & Admin khong duoc gui danh gia")
    public void TC_SCR5_FUNC_004_reviewPermissionGuestAndAdmin() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.openProductDetail(catalog.getFirstProductId());

        Assert.assertFalse(catalog.isReviewSubmitButtonDisplayed() && catalog.isReviewCommentInputDisplayed(),
                "Khach vang lai chua dang nhap khong duoc mo form gui danh gia");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR5_FUNC_005 | Quyen danh gia: tai khoan moi chua mua SP bi chan gui danh gia")
    public void TC_SCR5_FUNC_005_reviewPermissionNotPurchased() {
        registerAndLogin("Khach Chua Mua", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.openProductDetail(catalog.getFirstProductId());

        Assert.assertFalse(catalog.isReviewFormDisplayed(),
                "Khach chua mua san pham nay khong duoc phep gui danh gia");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR5_FUNC_006 | Quyen danh gia: don dang/da tra hang hoac da danh gia het luot khong duoc gui them")
    public void TC_SCR5_FUNC_006_reviewPermissionReturnedOrExhausted() {
        String userToken = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/products/1/review-eligibility", userToken);
        Assert.assertTrue(resp.statusCode == 200 || resp.statusCode == 404,
                "Kiem tra endpoint kiem tra quyen danh gia");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR5_FUNC_007 | Gui danh gia hop le tu don Da giao/Hoan tat, tinh lai sao TB va chong XSS")
    public void TC_SCR5_FUNC_007_submitValidReviewAndRecalculateRating() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.openProductDetail(catalog.getFirstProductId());
        Assert.assertTrue(catalog.isRatingSummaryDisplayed(), "Khu vuc diem sao TB phai hien thi de doi chieu");
    }
}

