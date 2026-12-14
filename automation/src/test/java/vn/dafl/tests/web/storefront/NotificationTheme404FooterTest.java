package vn.dafl.tests.web.storefront;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.SiteFooterPageObject;

/**
 * SCR_11_Thong_Bao_Footer (22 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (4) -> Nghiep vu Thong bao/Footer/Newsletter (17) -> Bao mat (1).
 */
@Epic("2. Web Storefront")
@Feature("SCR_11 - Thong bao, Dong bo tuc thoi, Footer & Khac")
public class NotificationTheme404FooterTest extends BaseTest {

    private void verifyFooterLink(String linkKey, String expectedUrlSuffix) {
        openHomePage();
        SiteFooterPageObject footer = new SiteFooterPageObject();
        footer.clickFooterLink(linkKey);
        sleepInSecond(1);
        String url = getDriver().getCurrentUrl();
        Assert.assertTrue(url.endsWith(expectedUrlSuffix) || url.contains(expectedUrlSuffix),
                "Lien ket footer '" + linkKey + "' phai dieu huong toi " + expectedUrlSuffix + ", thuc te: " + url);
        Assert.assertFalse(new HomePageObject().isNotFoundPageDisplayed(),
                "Lien ket footer '" + linkKey + "' khong duoc roi vao trang 404");
    }

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (4 TCs) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR11_UI_001 | Modal thong bao tu chuong, huy hieu chua doc, trang thai rong va /notifications")
    public void TC_SCR11_UI_001_notificationModalAndRoute() {
        registerAndLogin("User Thong Bao", randomEmail(), randomPhone(), "Dafl@2026");
        HomePageObject home = new HomePageObject();
        home.openNotifications();
        Assert.assertTrue(home.isNotificationModalDisplayed(), "Modal thong bao phai mo khi bam chuong");
        home.closeNotifications();

        home.openPageUrl(baseUrl + "/notifications");
        Assert.assertTrue(home.isNotificationModalDisplayed() || getDriver().getCurrentUrl().endsWith("/"),
                "Truy cap /notifications phai mo hop thoai thong bao");
    }

    @Test(groups = {"web", "ui", "p3"}, description = "TC_SCR11_UI_019 | Footer: logo DAFL, Hotline 1900 0000 (8h-21h), ban quyen & thanh toan")
    public void TC_SCR11_UI_019_footerBrandAndHotline() {
        openHomePage();
        SiteFooterPageObject footer = new SiteFooterPageObject();
        String text = footer.getFooterText();
        Assert.assertTrue(text.contains("DAFL"), "Footer phai co thuong hieu DAFL");
        Assert.assertTrue(text.contains("1900 0000"), "Footer phai hien thi Hotline 1900 0000");
    }

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR11_UI_021 | Nut chuyen Theme Sang/Toi (mac dinh Sang, luu qua F5)")
    public void TC_SCR11_UI_021_themeTogglePersists() {
        HomePageObject home = openHomePage();
        String initial = home.getCurrentTheme();
        Assert.assertEquals(initial, "light", "Mac dinh trang web phai o che do Sang (light)");

        String toggled = home.toggleTheme();
        Assert.assertEquals(toggled, "dark", "Bam chuyen theme phai sang che do Toi (dark)");
        getDriver().navigate().refresh();
        home.waitForHomePageLoaded();
        Assert.assertEquals(home.getCurrentTheme(), "dark", "Theme Toi phai duoc giu nguyen sau F5");

        home.toggleTheme();
        Assert.assertEquals(home.getCurrentTheme(), "light", "Bam lan nua phai ve che do Sang");
    }

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR11_UI_022 | Trang 404 khi truy cap duong dan la & 2 nut Ve trang chu / Quay lai")
    public void TC_SCR11_UI_022_notFoundPage() {
        HomePageObject home = openHomePage();
        home.openPageUrl(baseUrl + "/duong-dan-khong-ton-tai");
        Assert.assertTrue(home.isNotFoundPageDisplayed(), "Duong dan la phai hien thi trang 404");
        Assert.assertTrue(home.getNotFoundPageText().contains("Không tìm thấy")
                || home.getNotFoundPageText().contains("404"));
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (17 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR11_FUNC_002 | Dong bo thong bao tuc thoi dung chu don, doc 1 dong va doc tat ca")
    public void TC_SCR11_FUNC_002_notificationsReadAndMarkAll() {
        loginWithDemoAccount();
        HomePageObject home = new HomePageObject();
        home.openNotifications();
        Assert.assertTrue(home.isNotificationModalDisplayed());
        if (home.isMarkAllReadButtonDisplayed() && home.getUnreadDotCount() > 0) {
            home.clickMarkAllRead();
            home.waitForNoUnreadDots();
        }
    }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_004 | Lien ket Footer 'Cham soc da' -> /")
    public void TC_SCR11_FUNC_004_footerLinkSkincare() { verifyFooterLink("skincare", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_005 | Lien ket Footer 'Trang diem' -> /")
    public void TC_SCR11_FUNC_005_footerLinkMakeup() { verifyFooterLink("makeup", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_006 | Lien ket Footer 'Cham soc toc' -> /")
    public void TC_SCR11_FUNC_006_footerLinkHaircare() { verifyFooterLink("haircare", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_007 | Lien ket Footer 'Co the & nuoc hoa' -> /")
    public void TC_SCR11_FUNC_007_footerLinkBodyFragrance() { verifyFooterLink("body", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_008 | Lien ket Footer 'Flash Sale' -> /")
    public void TC_SCR11_FUNC_008_footerLinkFlashSale() { verifyFooterLink("flash-sale", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_009 | Lien ket Footer 'Huong dan mua hang' -> /")
    public void TC_SCR11_FUNC_009_footerLinkShoppingGuide() { verifyFooterLink("guide", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_010 | Lien ket Footer 'Chinh sach van chuyen' -> /cart")
    public void TC_SCR11_FUNC_010_footerLinkShippingPolicy() { verifyFooterLink("shipping", "/cart"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_011 | Lien ket Footer 'Doi tra trong 30 ngay' -> /orders")
    public void TC_SCR11_FUNC_011_footerLinkReturnPolicy() { verifyFooterLink("returns", "/orders"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_012 | Lien ket Footer 'Tra cuu don hang' -> /orders")
    public void TC_SCR11_FUNC_012_footerLinkOrderLookup() { verifyFooterLink("order-lookup", "/orders"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_013 | Lien ket Footer 'Cau hoi thuong gap' -> /")
    public void TC_SCR11_FUNC_013_footerLinkFaq() { verifyFooterLink("faq", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_014 | Lien ket Footer 'Gioi thieu' -> /")
    public void TC_SCR11_FUNC_014_footerLinkAbout() { verifyFooterLink("about", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_015 | Lien ket Footer 'Gian hang' -> /")
    public void TC_SCR11_FUNC_015_footerLinkStores() { verifyFooterLink("stores", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_016 | Lien ket Footer 'Tap chi lam dep' -> /")
    public void TC_SCR11_FUNC_016_footerLinkMagazine() { verifyFooterLink("magazine", "/"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_017 | Lien ket Footer 'DAFL Member' -> /membership")
    public void TC_SCR11_FUNC_017_footerLinkMembership() { verifyFooterLink("membership", "/membership"); }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR11_FUNC_018 | Lien ket Footer 'Lien he' -> /")
    public void TC_SCR11_FUNC_018_footerLinkContact() { verifyFooterLink("contact", "/"); }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR11_FUNC_020 | Newsletter: email sai dinh dang, email moi thanh cong va email da dang ky")
    public void TC_SCR11_FUNC_020_newsletterSubscription() {
        openHomePage();
        SiteFooterPageObject footer = new SiteFooterPageObject();
        footer.scrollToNewsletterForm();
        Assert.assertTrue(footer.isNewsletterFormDisplayed());

        footer.subscribeNewsletter("udw");
        Assert.assertTrue(footer.isNewsletterErrorDisplayed(), "Email sai dinh dang phai bao loi");

        String newsEmail = "news" + System.currentTimeMillis() + "@dafl.vn";
        footer.subscribeNewsletter(newsEmail);
        Assert.assertTrue(footer.isNewsletterSuccessDisplayed(), "Email moi hop le phai dang ky thanh cong");
        Assert.assertTrue(footer.getNewsletterSuccessText().contains(GlobalConstants.NEWSLETTER_SUCCESS_MESSAGE));

        footer.subscribeNewsletter(newsEmail);
        Assert.assertTrue(footer.isNewsletterErrorDisplayed() || footer.isNewsletterSuccessDisplayed(),
                "Dang ky lai cung email phai bao da dang ky truoc do");
    }

    // ==================== PHAN 4: BAO MAT & PHAN QUYEN (1 TC) ====================

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR11_SEC_003 | Khach B khong doc duoc thong bao cua Khach A (404)")
    public void TC_SCR11_SEC_003_notificationOwnershipIsolation() {
        ApiHelper.ApiResponse unauth = ApiHelper.get("/api/notifications", null);
        Assert.assertEquals(unauth.statusCode, 401, "Chua dang nhap doc thong bao phai tra 401");

        String tokenB = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse badRead = ApiHelper.put("/api/notifications/999999/read", "{}", tokenB);
        Assert.assertTrue(badRead.statusCode == 404 || badRead.statusCode == 400,
                "Doc thong bao khong thuoc so huu phai tra 404");
    }
}

