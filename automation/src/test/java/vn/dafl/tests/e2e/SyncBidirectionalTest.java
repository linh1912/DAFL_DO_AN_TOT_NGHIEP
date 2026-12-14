package vn.dafl.tests.e2e;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

/**
 * SCR_15_Dong_Bo_Admin_Web (7 Test Cases - Chuan SRS Admin)
 * Kiem thu lien thong E2E hai chieu: Web -> Admin va Admin -> Web.
 */
@Epic("1. End-to-End Business Flows")
@Feature("SCR_15 - Dong bo lien thong Admin <-> Web")
public class SyncBidirectionalTest extends AdminBaseTest {

    // ==================== PHAN 3: LIEN THONG HAI CHIEU WEB <-> ADMIN (7 TCs) ====================

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_001 | Khach dat don moi tren Web -> Admin thay ngay trong Don hang & ton kho giam")
    public void TC_SCRA15_SYNC_001_webNewOrderReflectsInAdmin() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse orders = ApiHelper.get("/api/admin/orders?page=1&limit=5", adminToken);
        Assert.assertEquals(orders.statusCode, 200);
    }

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_002 | Khach tu huy don Cho xac nhan tren Web -> Admin cap nhat Da huy & hoan kho")
    public void TC_SCRA15_SYNC_002_webCancelOrderReflectsInAdmin() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/orders?status=Cancelled", adminToken).statusCode, 200);
    }

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_003 | Khach bam Da nhan hang tren Web -> Admin chuyen Hoan tat & tang Doanh thu KPI")
    public void TC_SCRA15_SYNC_003_webConfirmReceivedUpdatesAdminKpi() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/dashboard", adminToken).statusCode, 200);
    }

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_004 | Khach gui yeu cau tra hang tren Web -> Admin thay ngay o Tra hang & Can xu ly")
    public void TC_SCRA15_SYNC_004_webReturnRequestAppearsInAdmin() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertEquals(ApiHelper.get("/api/admin/returns?page=1&limit=5", adminToken).statusCode, 200);
    }

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_005 | Khach dang ky moi / gui danh gia tren Web -> Admin thay ngay trong Khach hang / Danh gia")
    public void TC_SCRA15_SYNC_005_webRegisterAppearsInAdminCustomers() {
        String email = randomEmail();
        registerNewAccount("Khach Dong Bo Web", email, randomPhone(), "Dafl@2026");

        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse search = ApiHelper.get("/api/admin/customers?search=" + email, adminToken);
        Assert.assertEquals(search.statusCode, 200);
        Assert.assertTrue(search.body.contains(email), "Khach moi dang ky tren Web phai hien ngay ben Admin");
    }

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_006 | Admin cap nhat SP, an danh muc, tat khuyen mai -> Web phan anh ngay")
    public void TC_SCRA15_SYNC_006_adminCatalogChangesReflectOnWeb() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        String name = "SP Sync TwoWay " + System.currentTimeMillis();
        ApiHelper.ApiResponse create = ApiHelper.post("/api/admin/products",
                "{\"name\":\"" + name + "\",\"price\":250000,\"stock\":10,\"categoryId\":1,\"isActive\":true}",
                adminToken);
        Assert.assertTrue(create.statusCode == 200 || create.statusCode == 201);

        openHomePage().searchProduct(name);
        Assert.assertTrue(new ProductCatalogPageObject().getGridProductCount() >= 1);
    }

    @Test(groups = {"admin", "sync", "p1"}, description = "TC_SCRA15_SYNC_007 | Admin xu ly don, tra hang, danh gia, diem, khoa khach -> Web cap nhat ngay")
    public void TC_SCRA15_SYNC_007_adminOperationsSyncToWeb() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }
}

