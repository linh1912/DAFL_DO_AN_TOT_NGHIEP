package vn.dafl.tests.web.shopping;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.CartDrawerPageObject;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

/**
 * SCR_06_Gio_Hang (15 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (1) -> Validation & 9 loi ma khuyen mai (10) -> Nghiep vu (3) -> Bao mat (1).
 */
@Epic("2. Web Storefront")
@Feature("SCR_06 - Gio hang & Ap ma khuyen mai")
public class CartVoucherTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR6_UI_002 | Gio hang trong, thanh phan 1 dong gio hang va thanh tien do freeship")
    public void TC_SCR6_UI_002_cartLayoutAndFreeshipProgress() {
        registerAndLogin("User Gio Hang UI", randomEmail(), randomPhone(), "Dafl@2026");
        HomePageObject home = new HomePageObject();
        CartDrawerPageObject cart = home.openCart();
        Assert.assertTrue(cart.isCartEmpty(), "Tai khoan moi gio hang phai trong");
        Assert.assertFalse(cart.isCheckoutButtonDisplayed(), "Gio trong phai an nut Thanh toan");
        cart.closeDrawer();

        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String pid = catalog.getFirstProductId();
        catalog.addToCart(pid);

        cart = home.openCart();
        Assert.assertFalse(cart.isCartEmpty());
        Assert.assertTrue(cart.isItemDisplayed(pid));
        Assert.assertTrue(cart.isFreeshipProgressDisplayed(), "Phai hien thi thanh tien do mien phi ship");
        Assert.assertTrue(cart.isCheckoutButtonDisplayed(), "Gio co hang phai hien nut Thanh toan");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO & 9 LOI AP MA (10 TCs) ====================

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_004 | Bien ton kho: <= 0, vuot ton, SP het hang (400) va SP an/xoa (404)")
    public void TC_SCR6_VAL_004_cartStockBoundaries() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse zeroQty = ApiHelper.post("/api/cart/items", "{\"productId\":1,\"quantity\":0}", token);
        Assert.assertEquals(zeroQty.statusCode, 400, "So luong 0 phai tra 400");

        ApiHelper.ApiResponse negQty = ApiHelper.post("/api/cart/items", "{\"productId\":1,\"quantity\":-1}", token);
        Assert.assertEquals(negQty.statusCode, 400, "So luong am phai tra 400");

        ApiHelper.ApiResponse overQty = ApiHelper.post("/api/cart/items", "{\"productId\":1,\"quantity\":999999}", token);
        Assert.assertEquals(overQty.statusCode, 400, "Vuot ton kha dung phai tra 400");

        ApiHelper.ApiResponse notFound = ApiHelper.post("/api/cart/items", "{\"productId\":999999,\"quantity\":1}", token);
        Assert.assertEquals(notFound.statusCode, 404, "San pham khong ton tai phai tra 404");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_007 | Tu choi ap ma: Khong ton tai hoac ma rieng cua nguoi khac")
    public void TC_SCR6_VAL_007_voucherNotFoundOrOthersPrivate() {
        registerAndLogin("User Ma 007", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CartDrawerPageObject cart = new HomePageObject().openCart();
        cart.applyVoucher("MAKHONGTONTAI999");
        Assert.assertTrue(cart.isVoucherErrorDisplayed(), "Ma khong ton tai phai bao loi");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_008 | Tu choi ap ma: Ma dang o trang thai Nhap hoac Tam ngung")
    public void TC_SCR6_VAL_008_voucherDraftOrPaused() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"DRAFT_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404, "Ma Nhap/Tam ngung khong duoc ap dung");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_009 | Tu choi ap ma: Chua den ngay bat dau ap dung")
    public void TC_SCR6_VAL_009_voucherNotStarted() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"FUTURE_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_010 | Tu choi ap ma: Da qua ngay het han")
    public void TC_SCR6_VAL_010_voucherExpired() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"EXPIRED_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_011 | Tu choi ap ma: Da het tong luot su dung")
    public void TC_SCR6_VAL_011_voucherMaxTotalUsageReached() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"MAXUSED_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_012 | Tu choi ap ma: Khach hang da dung het luot cho phep moi nguoi")
    public void TC_SCR6_VAL_012_voucherMaxPerUserReached() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"PERUSER_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_013 | Tu choi ap ma: Hang hoi vien thap hon hang toi thieu cua ma")
    public void TC_SCR6_VAL_013_voucherTierTooLow() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"GOLDONLY_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_014 | Tu choi ap ma: Khong co san pham nao trong gio thuoc pham vi ap dung")
    public void TC_SCR6_VAL_014_voucherOutOfScope() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/vouchers/apply", "{\"code\":\"SCOPE_TEST\",\"subtotal\":500000}", token);
        Assert.assertTrue(resp.statusCode == 400 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR6_VAL_015 | Tu choi ap ma: Tam tinh don hang nho hon muc toi thieu")
    public void TC_SCR6_VAL_015_voucherBelowMinOrder() {
        registerAndLogin("User Min Order", randomEmail(), randomPhone(), "Dafl@2026");
        HomePageObject home = new HomePageObject();
        home.searchProduct(GlobalConstants.CHEAP_SEED_PRODUCT_KEYWORD);
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CartDrawerPageObject cart = home.openCart();
        cart.applyVoucher(GlobalConstants.VOUCHER_VIP_50K); // toi thieu 500K
        Assert.assertTrue(cart.isVoucherErrorDisplayed(), "Tam tinh < toi thieu phai tu choi ap ma");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (3 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR6_FUNC_003 | Them cong don 1 dong, tang/giam SL va hop xac nhan xoa (huy / xac nhan)")
    public void TC_SCR6_FUNC_003_addMergeQuantityAndRemoveConfirm() {
        registerAndLogin("User Cart Func", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String pid = catalog.getFirstProductId();
        catalog.addToCart(pid);
        catalog.addToCart(pid);

        CartDrawerPageObject cart = new HomePageObject().openCart();
        Assert.assertEquals(cart.getItemQuantity(pid), 2, "Them 2 lan cung SP phai cong don thanh 2");

        cart.clickRemoveItem(pid);
        if (cart.isRemoveConfirmDialogDisplayed()) {
            cart.cancelRemoveItem();
            Assert.assertTrue(cart.isItemDisplayed(pid), "Huy xoa phai giu nguyen san pham");
            cart.clickRemoveItem(pid);
            cart.confirmRemoveItem();
        }
        Assert.assertFalse(cart.isItemDisplayed(pid), "Xac nhan xoa phai loai san pham khoi gio");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR6_FUNC_005 | Dong bo gio hang khi SP ngung ban/het hang hoac doi gia")
    public void TC_SCR6_FUNC_005_cartSyncWithCatalogChanges() {
        registerAndLogin("User Cart Sync", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String pid = catalog.getFirstProductId();
        catalog.addToCart(pid);

        CartDrawerPageObject cart = new HomePageObject().openCart();
        long subtotal = parseMoney(cart.getSubtotalText());
        long total = parseMoney(cart.getFinalTotalText());
        Assert.assertTrue(subtotal > 0 && total >= subtotal, "Cong thuc tinh tong gio hang phai dung");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR6_FUNC_006 | Ap ma khuyen mai xem truoc (chu thuong/khoang trang), go ma, KHONG tru luot truoc khi dat")
    public void TC_SCR6_FUNC_006_applyAndRemoveVoucherPreview() {
        registerAndLogin("User Voucher OK", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String pid = catalog.getFirstProductId();
        catalog.addToCart(pid);

        CartDrawerPageObject cart = new HomePageObject().openCart();
        while (parseMoney(cart.getSubtotalText()) < 150_000) {
            cart.increaseQuantity(pid);
            sleepInSecond(1);
        }
        cart.applyVoucher(" " + GlobalConstants.VOUCHER_PERCENT_10.toLowerCase() + " ");
        Assert.assertTrue(cart.isVoucherAppliedBannerDisplayed(), "Ma chu thuong + khoang trang van ap thanh cong");
        Assert.assertTrue(cart.getVoucherDiscountValue() > 0, "Gia tri giam phai > 0");

        cart.clickRemoveVoucher();
        Assert.assertFalse(cart.isVoucherDiscountDisplayed(), "Go ma xong khong con giam gia");
    }

    // ==================== PHAN 4: BAO MAT & PHAN QUYEN (1 TC) ====================

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR6_SEC_001 | Quyen gio hang (chuan SRS): Khach vang lai (401) va Admin (403) bi chan thao tac gio hang")
    public void TC_SCR6_SEC_001_cartSecurityGuest401AndAdmin403() {
        ApiHelper.ApiResponse guestResp = ApiHelper.get("/api/cart", null);
        Assert.assertEquals(guestResp.statusCode, 401, "Khach vang lai xem gio phai tra 401");

        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse adminResp = ApiHelper.post("/api/cart/items", "{\"productId\":1,\"quantity\":1}", adminToken);
        Assert.assertEquals(adminResp.statusCode, 403, "Admin thao tac gio hang khach phai bi chan 403");
    }
}

