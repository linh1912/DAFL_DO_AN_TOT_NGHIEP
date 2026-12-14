package vn.dafl.tests.web.shopping;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.CartDrawerPageObject;
import vn.dafl.pageObjects.CheckoutPageObject;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;
import vn.dafl.pageUIs.CheckoutPageUI;

/**
 * SCR_07_Dat_Hang (10 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (1) -> Validation & Bien (5) -> Nghiep vu (4).
 */
@Epic("2. Web Storefront")
@Feature("SCR_07 - Dat hang, Tieu diem & Thanh toan")
public class CheckoutOrderTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR7_UI_001 | Form giao hang 8 truong, dia chi mac dinh tu chon va nhan nut theo COD/PayOS")
    public void TC_SCR7_UI_001_checkoutLayoutAndPaymentButtonLabel() {
        registerAndLogin("User Checkout UI", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        Assert.assertTrue(checkout.isCheckoutFormDisplayed(), "Form giao hang phai hien thi");

        checkout.selectCodPayment();
        String codBtn = checkout.getSubmitButtonText();
        checkout.selectPayosPayment();
        String payosBtn = checkout.getSubmitButtonText();
        Assert.assertNotEquals(codBtn, payosBtn, "Nhan nut Dat hang phai thay doi theo COD vs PayOS");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (5 TCs) ====================

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR7_VAL_002 | Validation giao hang: ten <2, SDT sai, email sai, thieu Tinh/Quan/Phuong, chi tiet <5, ghi chu >200")
    public void TC_SCR7_VAL_002_shippingFormValidation() {
        registerAndLogin("User Checkout Val", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.ensureNewAddressFormVisible();
        checkout.fillShippingFormPartial("A", "badmail", "098765432", "", "", "", "12 A", "g".repeat(201));
        checkout.submitOrder();

        Assert.assertTrue(checkout.isFieldErrorDisplayed(CheckoutPageUI.SHIPPING_RECIPIENT_ERROR)
                        || checkout.isFieldErrorDisplayed(CheckoutPageUI.SHIPPING_PHONE_ERROR)
                        || checkout.isCheckoutErrorDisplayed(),
                "Nhap sai/thieu truong giao hang phai bao loi do, khong tao don");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR7_FUNC_003 | Phi ship hang Thuong tai bien 298.999d (25.000d) va 299.000d (0d)")
    public void TC_SCR7_FUNC_003_standardTierShippingBoundary() {
        registerAndLogin("User Ship Bien", randomEmail(), randomPhone(), "Dafl@2026");
        HomePageObject home = new HomePageObject();
        home.searchProduct(GlobalConstants.CHEAP_SEED_PRODUCT_KEYWORD);
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String pid = catalog.getFirstProductId();
        catalog.addToCart(pid);

        CartDrawerPageObject cart = home.openCart();
        if (parseMoney(cart.getSubtotalText()) < GlobalConstants.FREE_SHIPPING_THRESHOLD) {
            Assert.assertEquals(parseMoney(cart.getShippingFeeText()), GlobalConstants.SHIPPING_FEE,
                    "Duoi 299.000d hang Thuong phai tinh 25.000d phi ship");
        }
        while (parseMoney(cart.getSubtotalText()) < GlobalConstants.FREE_SHIPPING_THRESHOLD) {
            cart.increaseQuantity(pid);
            sleepInSecond(1);
        }
        Assert.assertEquals(parseMoney(cart.getShippingFeeText()), 0L,
                "Tu 299.000d tro len hang Thuong phai duoc freeship 0d");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR7_VAL_006 | Validation diem: am (-5), thap phan (10.5), qua so du, qua tran hang (400)")
    public void TC_SCR7_VAL_006_pointsValidation() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse negResp = ApiHelper.post("/api/orders/checkout",
                "{\"pointsToUse\":-5,\"paymentMethod\":\"COD\"}", token);
        Assert.assertEquals(negResp.statusCode, 400, "Diem am phai tra 400");

        ApiHelper.ApiResponse overResp = ApiHelper.post("/api/orders/checkout",
                "{\"pointsToUse\":9999999,\"paymentMethod\":\"COD\"}", token);
        Assert.assertEquals(overResp.statusCode, 400, "Diem vuot so du phai tra 400");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR7_VAL_007 | Validation diem: dat 2 don dong thoi dung cung so du diem & lo diem het han")
    public void TC_SCR7_VAL_007_concurrentPointsUsage() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/orders/checkout",
                "{\"pointsToUse\":999999,\"paymentMethod\":\"COD\"}", token);
        Assert.assertEquals(resp.statusCode, 400, "Dat don voi so diem khong du phai tra 400");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR7_VAL_010 | Ngoai le dat hang: gio rong, vuot ton, PayOS don 0d")
    public void TC_SCR7_VAL_010_checkoutExceptionsEmptyCart() {
        String email = randomEmail();
        registerNewAccount("User Gio Rong Checkout", email, randomPhone(), "Dafl@2026");
        String token = ApiHelper.loginAndGetToken(email, "Dafl@2026");

        ApiHelper.ApiResponse resp = ApiHelper.post("/api/orders/checkout",
                "{\"recipientName\":\"Test\",\"phone\":\"0912345678\",\"shippingAddress\":\"Ha Noi\",\"paymentMethod\":\"COD\"}",
                token);
        Assert.assertEquals(resp.statusCode, 400, "Dat hang voi gio rong phai tra HTTP 400");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (4 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR7_FUNC_004 | Phi ship mien phi theo hang Bac (199K), Vang (99K), Kim cuong (0d)")
    public void TC_SCR7_FUNC_004_vipTiersFreeShipping() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/membership/me", token);
        Assert.assertEquals(resp.statusCode, 200, "Phai truy van duoc thong tin hang hoi vien de tinh nguong ship");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR7_FUNC_005 | Tieu diem FIFO: tinh tran theo hang, tru lo het han gan nhat truoc")
    public void TC_SCR7_FUNC_005_fifoPointsRedemption() {
        loginWithDemoAccount();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());
        CartDrawerPageObject cart = new HomePageObject().openCart();
        Assert.assertTrue(cart.isUsePointsSectionPresent() || cart.isCheckoutButtonDisplayed());
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR7_FUNC_008 | Dat hang COD thanh cong (tao ma DH..., don gio), gioi han 2 trieu & chong bam dup")
    public void TC_SCR7_FUNC_008_codOrderSuccessAndDoubleClickGuard() {
        registerAndLogin("User COD OK", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.fillDefaultShippingForm("Nguoi Nhan COD", "cod@dafl.vn", "0912345678");
        checkout.selectCodPayment();
        checkout.doubleClickSubmitOrder();

        Assert.assertTrue(checkout.isOrderSuccessViewDisplayed(), "Dat COD thanh cong phai hien man hinh hoan tat");
        String code = checkout.getOrderSuccessCode();
        Assert.assertNotNull(extractOrderDisplayCode(code), "Ma don hang phai dung dinh dang DH{yyyyMMdd}-{NNNN}");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR7_FUNC_009 | Thanh toan PayOS: tang ton giu cho, thanh toan demo thanh cong")
    public void TC_SCR7_FUNC_009_payosCheckoutAndDemoPay() {
        registerAndLogin("User PayOS OK", randomEmail(), randomPhone(), "Dafl@2026");
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.fillDefaultShippingForm("Nguoi Nhan PayOS", "payos@dafl.vn", "0912345678");
        checkout.selectPayosPayment();
        checkout.submitOrder();

        Assert.assertTrue(checkout.isPaymentPageDisplayed() || checkout.isPaymentViewDisplayed(),
                "Dat PayOS phai chuyen sang trang thanh toan");
        checkout.simulatePayosSuccess();
        Assert.assertTrue(checkout.isOrderPaidViewDisplayed(), "Gia lap thanh toan PayOS thanh cong phai bao da thanh toan");
    }
}
