package vn.dafl.tests.e2e;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.commons.TestDataFactory;
import vn.dafl.pageObjects.CartDrawerPageObject;
import vn.dafl.pageObjects.CheckoutPageObject;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.OrdersPageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

/**
 * E2E Flow 1: Luong mua hang hoan chinh cua Khach hang (End-to-End).
 * Dang ky -> Dang nhap -> Tim kiem SP -> Them vao gio -> Ap voucher -> Dat hang COD / PayOS -> Xem & Huy don.
 */
@Epic("1. End-to-End Business Flows")
@Feature("E2E-01 - Luong mua hang khach hang")
public class E2E_CustomerPurchaseFlowTest extends BaseTest {

    @Story("Mua hang COD hoan chinh tu Dang ky den Quan ly don")
    @Test(groups = {"e2e", "smoke", "web", "p1"}, description = "E2E_01 | Dang ky -> Dang nhap -> Tim SP -> Them gio -> Ap ma -> Dat COD -> Xem don -> Huy don")
    public void E2E_01_fullCodPurchaseAndCancelFlow() {
        String email = TestDataFactory.uniqueEmail("e2e_cod");
        String phone = TestDataFactory.uniquePhone();
        HomePageObject home = registerAndLogin("Khach E2E COD", email, phone, "Dafl@2026");

        home.searchProduct(GlobalConstants.CHEAP_SEED_PRODUCT_KEYWORD);
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        String productId = catalog.getFirstProductId();
        catalog.addToCart(productId);

        CartDrawerPageObject cart = home.openCart();
        Assert.assertTrue(cart.isItemDisplayed(productId), "San pham phai co trong gio hang");
        while (parseMoney(cart.getSubtotalText()) < 120_000) {
            cart.increaseQuantity(productId);
            sleepInSecond(1);
        }
        cart.applyVoucher(GlobalConstants.VOUCHER_PERCENT_10);
        Assert.assertTrue(cart.isVoucherAppliedBannerDisplayed(), "Ma giam gia phai duoc ap dung");

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.fillDefaultShippingForm("Khach E2E COD", email, phone);
        checkout.selectCodPayment();
        checkout.submitOrder();

        Assert.assertTrue(checkout.isOrderSuccessViewDisplayed(), "Dat don COD phai thanh cong");
        String orderCode = extractOrderDisplayCode(checkout.getOrderSuccessCode());
        Assert.assertNotNull(orderCode, "Phai sinh ma don dang DHyyyyMMdd-NNNN");

        OrdersPageObject orders = checkout.clickViewOrders();
        Assert.assertTrue(orders.isOrderDisplayed(orderCode), "Don vua dat phai xuat hien trong Lich su don");
        orders.openOrderDetail(orderCode);
        orders.cancelOrderWithReason("Đổi ý, không muốn mua nữa");
        Assert.assertEquals(orders.getOrderDetailStatus(), GlobalConstants.ORDER_STATUS_CANCELLED);
    }

    @Story("Mua hang PayOS demo tu Dang nhap den Thanh toan thanh cong")
    @Test(groups = {"e2e", "smoke", "web", "p1"}, description = "E2E_02 | Dang nhap -> Them gio -> Checkout PayOS -> Gia lap thanh toan thanh cong")
    public void E2E_02_fullPayosPurchaseFlow() {
        String email = TestDataFactory.uniqueEmail("e2e_payos");
        String phone = TestDataFactory.uniquePhone();
        registerAndLogin("Khach E2E PayOS", email, phone, "Dafl@2026");

        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        catalog.addToCart(catalog.getFirstProductId());

        CheckoutPageObject checkout = new CheckoutPageObject();
        checkout.openCheckoutPage();
        checkout.fillDefaultShippingForm("Khach E2E PayOS", email, phone);
        checkout.selectPayosPayment();
        checkout.submitOrder();

        Assert.assertTrue(checkout.isPaymentPageDisplayed() || checkout.isPaymentViewDisplayed(),
                "Phai mo trang thanh toan PayOS");
        checkout.simulatePayosSuccess();
        Assert.assertTrue(checkout.isOrderPaidViewDisplayed(), "Thanh toan PayOS demo phai thanh cong");
    }
}

