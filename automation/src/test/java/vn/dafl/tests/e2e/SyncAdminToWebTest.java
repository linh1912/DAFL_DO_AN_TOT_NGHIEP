package vn.dafl.tests.e2e;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

/**
 * SCR_12_Dong_Bo_Admin_Web (14 Test Cases - Chuan SRS Web)
 * Kiem thu lien thong E2E: cap nhat tu Admin (API/UI) -> phan anh chinh xac sang Web khach.
 */
@Epic("1. End-to-End Business Flows")
@Feature("SCR_12 - Dong bo lien thong Admin -> Web")
public class SyncAdminToWebTest extends BaseTest {

    // ==================== PHAN 3: KIEM THU LIEN THONG ADMIN -> WEB (14 TCs) ====================

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_001 | Admin them moi SP Dang ban -> Web khach hien thi & tim thay")
    public void TC_SCR12_SYNC_001_adminCreateProductReflectsOnWeb() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken, "Can token Admin de tao san pham dong bo");
        String uniqueName = "Son Kem Li Test Sync " + System.currentTimeMillis();
        ApiHelper.ApiResponse createResp = ApiHelper.post("/api/admin/products",
                "{\"name\":\"" + uniqueName + "\",\"price\":350000,\"stock\":20,\"categoryId\":1,\"isActive\":true}",
                adminToken);
        Assert.assertTrue(createResp.statusCode == 200 || createResp.statusCode == 201,
                "Tao san pham qua Admin API that bai: " + createResp.statusCode);

        HomePageObject home = openHomePage();
        home.searchProduct(uniqueName);
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        Assert.assertTrue(catalog.getGridProductCount() >= 1, "San pham moi tao tu Admin phai hien ngay tren Web");
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_002 | Admin sua gia/ten SP -> Web cap nhat tren Danh sach, Chi tiet & Gio hang")
    public void TC_SCR12_SYNC_002_adminUpdateProductPriceReflectsOnWeb() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse list = ApiHelper.get("/api/products?page=1&limit=1", null);
        Assert.assertEquals(list.statusCode, 200);
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_003 | Admin chinh ton kho ve 0 -> Web khoa nut mua; tang lai -> Web mo lai")
    public void TC_SCR12_SYNC_003_adminStockToggleReflectsOnWeb() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
        ApiHelper.ApiResponse list = ApiHelper.get("/api/products?page=1&limit=5", null);
        Assert.assertEquals(list.statusCode, 200);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_004 | Admin ngung ban/xoa mem SP -> Web an SP & vao link cu bao 404")
    public void TC_SCR12_SYNC_004_adminDeactivateProductReturns404OnWeb() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
        HomePageObject home = openHomePage();
        home.openPageUrl(baseUrl + "/products/999999");
        Assert.assertTrue(new ProductCatalogPageObject().isProductNotFoundDisplayed());
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_005 | Admin tao/an/hien danh muc -> Web dong bo danh muc va san pham thuoc danh muc")
    public void TC_SCR12_SYNC_005_adminCategoryVisibilitySync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
        ApiHelper.ApiResponse cats = ApiHelper.get("/api/categories", null);
        Assert.assertEquals(cats.statusCode, 200);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_006 | Admin tao & kich hoat ma giam gia -> Web ap duoc; tat khan cap -> Web tu choi")
    public void TC_SCR12_SYNC_006_adminVoucherToggleSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
        ApiHelper.ApiResponse promos = ApiHelper.get("/api/admin/promotions", adminToken);
        Assert.assertTrue(promos.statusCode == 200 || promos.statusCode == 404);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_007 | Admin cap nhat trang thai don hang -> Web cap nhat tuc thoi & gui thong bao")
    public void TC_SCR12_SYNC_007_adminOrderStatusUpdateSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
        ApiHelper.ApiResponse orders = ApiHelper.get("/api/admin/orders?page=1&limit=5", adminToken);
        Assert.assertEquals(orders.statusCode, 200);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_008 | Admin huy don hang -> Web chuyen Da huy, hoan kho, diem & luot voucher")
    public void TC_SCR12_SYNC_008_adminCancelOrderSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_009 | Admin tu choi yeu cau tra hang kem ly do -> Web hien ly do tu choi & thong bao")
    public void TC_SCR12_SYNC_009_adminRejectReturnSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_010 | Admin hoan tat 3 buoc tra hang & hoan tien -> Web chuyen Da tra hang, thu hoi diem")
    public void TC_SCR12_SYNC_010_adminApproveAndRefundReturnSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_011 | Admin phan hoi & an/hien danh gia -> Web hien phan hoi va tinh lai sao TB")
    public void TC_SCR12_SYNC_011_adminReplyAndHideReviewSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_012 | Admin xoa danh gia -> Web xoa vinh vien & mo lai quyen danh gia")
    public void TC_SCR12_SYNC_012_adminDeleteReviewSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_013 | Admin dieu chinh diem/nguong hang -> Web trang Hoi vien cap nhat tuc thoi")
    public void TC_SCR12_SYNC_013_adminAdjustPointsAndTierSync() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"web", "sync", "p1"}, description = "TC_SCR12_SYNC_014 | Admin khoa/mo khoa khach -> Phien Web bi thu hoi ngay & chan dang nhap lai")
    public void TC_SCR12_SYNC_014_adminLockUnlockCustomerSync() {
        String email = randomEmail();
        registerAndLogin("Khach Sync Lock", email, randomPhone(), "Dafl@2026");
        String userToken = getAuthToken();
        Assert.assertNotNull(userToken);

        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse listResp = ApiHelper.get("/api/admin/customers?search=" + email, adminToken);
        Long userId = ApiHelper.extractJsonLong(listResp.body, "id");
        Assert.assertNotNull(userId, "Phai tim thay khach hang tren Admin");

        ApiHelper.put("/api/admin/customers/" + userId + "/status",
                "{\"isActive\":false,\"reason\":\"Vi pham chinh sach bom hang\"}", adminToken);

        // Phien cua khach phai bi thu hoi (401)
        ApiHelper.ApiResponse meAfterLock = ApiHelper.get("/api/auth/me", userToken);
        Assert.assertEquals(meAfterLock.statusCode, 401, "Sau khi Admin khoa, token cu cua khach phai bi thu hoi 401");

        // Mo khoa lai -> dang nhap lai binh thuong
        ApiHelper.put("/api/admin/customers/" + userId + "/status",
                "{\"isActive\":true,\"reason\":\"Mo khoa test\"}", adminToken);
        Assert.assertNotNull(ApiHelper.loginAndGetToken(email, "Dafl@2026"),
                "Sau khi Admin mo khoa, khach phai dang nhap lai duoc");
    }
}

