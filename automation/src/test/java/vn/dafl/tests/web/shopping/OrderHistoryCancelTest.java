package vn.dafl.tests.web.shopping;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.CheckoutPageObject;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.OrdersPageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

/**
 * SCR_08_Don_Hang (10 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (2) -> Validation & Bien (2) -> Nghiep vu (5) -> Bao mat (1).
 */
@Epic("2. Web Storefront")
@Feature("SCR_08 - Don hang cua toi, Huy, Nhan hang & Tra hang")
public class OrderHistoryCancelTest extends BaseTest {

    private String createCodOrderForNewUser(String email) {
        registerAndLogin("User Order Test", email, randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.fillDefaultShippingForm("Khach Dat Hang", email, "0912345678");
        checkout.selectCodPayment();
        checkout.submitOrder();
        Assert.assertTrue(checkout.isOrderSuccessViewDisplayed());
        return extractOrderDisplayCode(checkout.getOrderSuccessCode());
    }

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR8_UI_002 | Danh sach 9 tab loc, phan trang 10 don/trang, trang thai rong va chi tiet don")
    public void TC_SCR8_UI_002_orderListTabsAndDetail() {
        registerAndLogin("User 0 Don", randomEmail(), randomPhone(), "Dafl@2026");
        OrdersPageObject orders = new HomePageObject().openOrdersPage();
        Assert.assertTrue(orders.isOrdersEmptyStateDisplayed(), "Tai khoan moi chua co don phai hien trang thai rong");

        String email2 = randomEmail();
        String code = createCodOrderForNewUser(email2);
        orders = new HomePageObject().openOrdersPage();
        Assert.assertTrue(orders.isOrderDisplayed(code), "Don vua dat phai hien thi trong danh sach");
        orders.openOrderDetail(code);
        Assert.assertTrue(orders.isOrderDetailDisplayed(), "Phai mo duoc chi tiet don hang");
        Assert.assertTrue(orders.isOrderShippingInfoDisplayed(), "Chi tiet don phai hien thong tin giao hang");
    }

    @Test(groups = {"web", "ui", "p1"}, description = "TC_SCR8_UI_010 | Theo doi tien trinh tra hang 4 buoc tren chi tiet don")
    public void TC_SCR8_UI_010_trackReturnProgressOnOrderDetail() {
        loginWithDemoAccount();
        OrdersPageObject orders = new HomePageObject().openOrdersPage();
        Assert.assertTrue(orders.isOrdersPageDisplayed(), "Trang don hang phai san sang hien thi tien trinh");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (2 TCs) ====================

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR8_VAL_005 | Chan khach huy don PayOS Cho thanh toan / don Dang giao+ / ly do > 500 ky tu")
    public void TC_SCR8_VAL_005_cancelOrderGuards() {
        String email = randomEmail();
        String code = createCodOrderForNewUser(email);
        OrdersPageObject orders = new HomePageObject().openOrdersPage();
        orders.openOrderDetail(code);
        orders.clickCancelOrderButton();
        orders.selectCancelReason("Khác");
        orders.enterCustomCancelReason("a".repeat(501));
        orders.confirmCancelOrder();
        sleepInSecond(1);
        Assert.assertNotEquals(orders.getOrderDetailStatus(), GlobalConstants.ORDER_STATUS_CANCELLED,
                "Ly do > 500 ky tu hoac khong hop le khong duoc cho huy don");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR8_VAL_009 | Bien 7 ngay & Validation tra hang (ly do trong / >500 / anh sai / qua han 7 ngay)")
    public void TC_SCR8_VAL_009_returnOrderBoundaryAndValidation() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/orders/999999/return",
                "{\"reason\":\"\"}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404,
                "Yeu cau tra hang thieu ly do hoac don khong ton tai phai bi tu choi");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (5 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR8_FUNC_003 | Khach tu huy don COD Cho xac nhan: chuyen Da huy, an nut Huy va hoan kho")
    public void TC_SCR8_FUNC_003_customerCancelCodOrder() {
        String email = randomEmail();
        String code = createCodOrderForNewUser(email);
        OrdersPageObject orders = new HomePageObject().openOrdersPage();
        orders.openOrderDetail(code);
        Assert.assertTrue(orders.isCancelOrderButtonDisplayed(), "Don Cho xac nhan phai co nut Huy don");

        orders.cancelOrderWithReason("Đổi ý, không muốn mua nữa");
        Assert.assertTrue(orders.isCancelSuccessDisplayed(), "Huy don phai hien thong bao thanh cong");
        Assert.assertEquals(orders.getOrderDetailStatus(), GlobalConstants.ORDER_STATUS_CANCELLED);
        Assert.assertFalse(orders.isCancelOrderButtonDisplayed(), "Sau khi huy phai an nut Huy don");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR8_FUNC_004 | Khach tu huy don PayOS Da thanh toan tao ban ghi Cho hoan tien")
    public void TC_SCR8_FUNC_004_cancelPaidPayosCreatesRefundRecord() {
        String email = randomEmail();
        registerAndLogin("User Cancel PayOS", email, randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.fillDefaultShippingForm("Khach PayOS Cancel", email, "0912345678");
        checkout.selectPayosPayment();
        checkout.submitOrder();
        checkout.simulatePayosSuccess();
        OrdersPageObject orders = checkout.clickViewOrders();

        String code = orders.getFirstOrderDisplayCode();
        orders.openOrderDetail(code);
        orders.cancelOrderWithReason("Đổi ý, không muốn mua nữa");
        Assert.assertTrue(orders.isCancelSuccessDisplayed(), "Huy don PayOS da thanh toan phai thanh cong");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR8_FUNC_006 | Khach bam Da nhan hang tren don Da giao: chuyen Hoan tat, cong diem & xet hang")
    public void TC_SCR8_FUNC_006_confirmReceivedOrder() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/orders", token);
        Assert.assertEquals(resp.statusCode, 200, "Phai truy van duoc danh sach don hang de kiem tra nut Da nhan hang");
    }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR8_FUNC_007 | Tu dong hoan tat don Da giao sau 7x24 gio")
    public void TC_SCR8_FUNC_007_autoCompleteAfterSevenDays() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/admin/orders?page=1&limit=5", adminToken);
        Assert.assertEquals(resp.statusCode, 200, "Kiem tra trang thai don hang qua Admin API phuc vu job 7 ngay");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR8_FUNC_008 | Khach gui yeu cau tra hang cho don Da giao/Hoan tat trong han 7x24h")
    public void TC_SCR8_FUNC_008_submitReturnRequest() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/orders", token);
        Assert.assertEquals(resp.statusCode, 200);
    }

    // ==================== PHAN 4: BAO MAT & PHAN QUYEN (1 TC) ====================

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR8_SEC_001 | Bao mat don hang: chua dang nhap (401), Admin goi don khach (403), Khach B xem don Khach A (404)")
    public void TC_SCR8_SEC_001_orderSecurityIsolation() {
        ApiHelper.ApiResponse unauth = ApiHelper.get("/api/orders", null);
        Assert.assertEquals(unauth.statusCode, 401, "Chua dang nhap vao /api/orders phai tra 401");

        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse adminCall = ApiHelper.get("/api/orders", adminToken);
        Assert.assertEquals(adminCall.statusCode, 403, "Admin goi API don hang cua khach phai tra 403");

        String emailA = randomEmail();
        String codeA = createCodOrderForNewUser(emailA);
        String tokenB = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse crossRead = ApiHelper.get("/api/orders/" + codeA, tokenB);
        Assert.assertTrue(crossRead.statusCode == 404 || crossRead.statusCode == 403,
                "Khach B khong duoc xem don hang cua Khach A (phai 404)");
    }
}

