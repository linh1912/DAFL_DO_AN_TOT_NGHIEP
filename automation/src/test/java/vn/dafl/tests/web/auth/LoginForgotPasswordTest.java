package vn.dafl.tests.web.auth;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.AuthModalPageObject;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageUIs.AuthModalPageUI;

/**
 * SCR_02_Dang_Nhap (12 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (2) -> Validation (3) -> Nghiep vu (3) -> Bao mat & Phan quyen (4).
 */
@Epic("2. Web Storefront")
@Feature("SCR_02 - Dang nhap & Quen mat khau")
public class LoginForgotPasswordTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR2_UI_001 | Form Dang nhap: khong nut Google/Facebook/tai khoan mau/OTP, co lien ket Quen mat khau")
    public void TC_SCR2_UI_001_loginFormCleanSpec() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.switchToLoginTab();

        Assert.assertTrue(auth.isLoginFormDisplayed(), "Form Dang nhap phai hien thi");
        Assert.assertTrue(auth.isForgotPasswordLinkDisplayed(), "Phai co lien ket Quen mat khau?");
        Assert.assertFalse(isTextVisibleOnPage("Google"), "Khong duoc co nut Google");
        Assert.assertFalse(isTextVisibleOnPage("Facebook"), "Khong duoc co nut Facebook");
        Assert.assertFalse(isTextVisibleOnPage("Tài khoản mẫu"), "Khong duoc co nut tai khoan mau");
        Assert.assertFalse(isTextVisibleOnPage("OTP"), "Khong duoc co dang nhap OTP");
    }

    @Test(groups = {"web", "ui", "p3"}, description = "TC_SCR2_UI_002 | Bieu tuong hien/an mat khau tai man hinh Dang nhap")
    public void TC_SCR2_UI_002_toggleLoginPasswordVisibility() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.switchToLoginTab();
        auth.enterLoginPassword("Dafl@2026");

        Assert.assertEquals(auth.getLoginPasswordInputType(), "password");
        auth.toggleLoginPasswordVisibility();
        Assert.assertEquals(auth.getLoginPasswordInputType(), "text");
        auth.toggleLoginPasswordVisibility();
        Assert.assertEquals(auth.getLoginPasswordInputType(), "password");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (3 TCs) ====================

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR2_VAL_003 | Bo trong Email va Mat khau khi Dang nhap")
    public void TC_SCR2_VAL_003_emptyEmailAndPassword() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.loginAs("", "");

        Assert.assertTrue(auth.isLoginEmailErrorDisplayed(), "Phai bao loi duoi o Email");
        Assert.assertTrue(auth.isLoginPasswordErrorDisplayed(), "Phai bao loi duoi o Mat khau");
        Assert.assertNull(getAuthToken(), "Khong duoc cap token");
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR2_VAL_004 | Nhap email sai dinh dang hoac nhap ten 'admin' o cong Web khach")
    public void TC_SCR2_VAL_004_invalidEmailFormatOnWebPortal() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        for (String badEmail : new String[]{"demo.dafl", "admin"}) {
            auth.loginAs(badEmail, "Password123!");
            Assert.assertTrue(auth.isLoginEmailErrorDisplayed(),
                    "Nhap '" + badEmail + "' o cong Web khach phai bao loi dinh dang Email");
            Assert.assertNull(getAuthToken());
        }
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR2_VAL_011 | Quen mat khau Buoc 2: ma < 6 so, mat khau moi yeu, xac nhan lech, ma sai")
    public void TC_SCR2_VAL_011_forgotPasswordStep2Validation() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.clickForgotPasswordLink();
        auth.submitForgotPasswordEmail(GlobalConstants.DEMO_EMAIL);
        Assert.assertTrue(auth.isResetPasswordFormDisplayed(), "Phai chuyen sang buoc 2 nhap ma dat lai");

        // Ma < 6 so
        auth.submitResetPassword("1234", "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isResetCodeErrorDisplayed(), "Ma < 6 so phai bao loi");

        // Mat khau moi yeu
        auth.submitResetPassword("123456", "weak", "weak");
        Assert.assertTrue(auth.isResetNewPasswordErrorDisplayed() || auth.isErrorMessageDisplayed(),
                "Mat khau moi yeu phai bao loi");

        // Xac nhan lech
        auth.submitResetPassword("123456", "Dafl@2026", "Dafl@2027");
        Assert.assertTrue(auth.isResetConfirmPasswordErrorDisplayed() || auth.isErrorMessageDisplayed(),
                "Xac nhan lech phai bao loi");
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (3 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR2_FUNC_005 | Dang nhap thanh cong, hien menu tai khoan va dang xuat xoa phien")
    public void TC_SCR2_FUNC_005_loginSuccessAndLogoutClearsSession() {
        HomePageObject homePage = loginWithDemoAccount();
        Assert.assertNotNull(getAuthToken(), "Phai luu JWT token sau khi dang nhap");

        homePage.openPageUrl(baseUrl + "/orders");
        homePage.logout();
        homePage.waitForLoggedOut();
        Assert.assertNull(getAuthToken(), "Dang xuat phai xoa sach token trong localStorage");

        getDriver().navigate().back();
        sleepInSecond(1);
        Assert.assertNull(getAuthToken(), "Bam Back sau dang xuat khong duoc khoi phuc phien");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR2_FUNC_010 | Quen mat khau Buoc 1: validate email, email khong ton tai tra cau chung chong do")
    public void TC_SCR2_FUNC_010_forgotPasswordStep1AntiEnumeration() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.clickForgotPasswordLink();
        Assert.assertTrue(auth.isForgotPasswordFormDisplayed());

        auth.submitForgotPasswordEmail("");
        Assert.assertTrue(auth.isForgotPasswordEmailErrorDisplayed(), "Email trong phai bao loi");

        auth.submitForgotPasswordEmail("udw");
        Assert.assertTrue(auth.isForgotPasswordEmailErrorDisplayed(), "Email sai dinh dang phai bao loi");

        auth.submitForgotPasswordEmail("khongtontai" + System.currentTimeMillis() + "@dafl.vn");
        Assert.assertTrue(auth.isForgotPasswordNoticeDisplayed(),
                "Email khong ton tai phai tra cau thong bao chung chong do tai khoan");
    }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR2_FUNC_012 | Gioi han gui ma quen mat khau 3 lan/gio & xu ly loi may chu")
    public void TC_SCR2_FUNC_012_forgotPasswordRateLimit() {
        String testEmail = "ratelimit" + System.currentTimeMillis() + "@dafl.vn";
        for (int i = 1; i <= 4; i++) {
            ApiHelper.ApiResponse resp = ApiHelper.post("/api/auth/forgot-password",
                    "{\"email\":\"" + testEmail + "\"}", null);
            if (i <= 3) {
                Assert.assertTrue(resp.statusCode == 200 || resp.statusCode == 204,
                        "Lan gui " + i + "/3 phai duoc chap nhan");
            } else {
                Assert.assertTrue(resp.statusCode == 429 || resp.statusCode == 400,
                        "Lan thu 4 trong 1 gio phai bi chan (429/400) thay vi " + resp.statusCode);
            }
        }
    }

    // ==================== PHAN 4: BAO MAT & PHAN QUYEN (4 TCs) ====================

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR2_FUNC_006 | Sai mat khau hoac email chua dang ky tra cung 1 thong bao chung (401)")
    public void TC_SCR2_FUNC_006_wrongPasswordAndUnknownEmailSameMessage() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.loginAs(GlobalConstants.DEMO_EMAIL, "SaiMatKhau123!");
        Assert.assertTrue(auth.isLoginPasswordErrorDisplayed() || auth.isErrorMessageDisplayed());
        String errWrongPwd = auth.isLoginPasswordErrorDisplayed() ? auth.getLoginPasswordError() : auth.getErrorMessage();

        auth.loginAs("chuadangky" + System.currentTimeMillis() + "@dafl.vn", "Password123!");
        Assert.assertTrue(auth.isLoginPasswordErrorDisplayed() || auth.isErrorMessageDisplayed());
        String errUnknownEmail = auth.isLoginPasswordErrorDisplayed() ? auth.getLoginPasswordError() : auth.getErrorMessage();

        Assert.assertEquals(errWrongPwd.trim(), errUnknownEmail.trim(),
                "Sai mat khau va email chua dang ky phai tra cung 1 thong bao chung");

        auth.loginAs(GlobalConstants.DEMO_EMAIL, GlobalConstants.DEMO_PASSWORD);
        homePage.waitForLoggedIn();
    }

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR2_SEC_007 | Tai khoan Quan tri dang nhap o Website khach bi tu choi (403 - Sai cong)")
    public void TC_SCR2_SEC_007_adminBlockedOnCustomerWebPortal() {
        ApiHelper.ApiResponse apiResp = ApiHelper.post("/api/auth/login",
                String.format("{\"email\":\"%s\",\"password\":\"%s\",\"portal\":\"web\"}",
                        GlobalConstants.ADMIN_EMAIL, GlobalConstants.ADMIN_PASSWORD),
                null);
        Assert.assertEquals(apiResp.statusCode, 403,
                "Admin dang nhap cong Web khach phai bi tu choi HTTP 403");

        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.loginAs(GlobalConstants.ADMIN_EMAIL, GlobalConstants.ADMIN_PASSWORD);
        sleepInSecond(2);
        Assert.assertNull(getAuthToken(), "Khong duoc luu phien Admin tren Web khach");
        Assert.assertFalse(getDriver().getCurrentUrl().contains("/admin"),
                "Khong duoc tu dong chuyen huong sang /admin");
    }

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR2_SEC_008 | Tai khoan Khach hang bi khoa bi tu choi dang nhap (403)")
    public void TC_SCR2_SEC_008_lockedCustomerRejected403() {
        String email = randomEmail();
        registerNewAccount("Khach Bi Khoa", email, randomPhone(), "Dafl@2026");

        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken, "Can token Admin de khoa tai khoan test");

        // Tim user ID va khoa qua API Admin
        ApiHelper.ApiResponse listResp = ApiHelper.get("/api/admin/customers?search=" + email, adminToken);
        Long userId = ApiHelper.extractJsonLong(listResp.body, "id");
        Assert.assertNotNull(userId, "Phai tim thay user vua tao trong danh sach khach hang");

        ApiHelper.ApiResponse lockResp = ApiHelper.put("/api/admin/customers/" + userId + "/status",
                "{\"isActive\":false,\"reason\":\"Test khoa tai khoan\"}", adminToken);
        Assert.assertTrue(lockResp.statusCode >= 200 && lockResp.statusCode < 300,
                "Khoa tai khoan qua Admin API phai thanh cong");

        ApiHelper.ApiResponse loginResp = ApiHelper.post("/api/auth/login",
                String.format("{\"email\":\"%s\",\"password\":\"Dafl@2026\"}", email), null);
        Assert.assertEquals(loginResp.statusCode, 403,
                "Tai khoan da bi khoa phai bi tu choi HTTP 403");
    }

    @Test(groups = {"web", "sec", "p1"}, description = "TC_SCR2_SEC_009 | Thu hoi phien khi token bi sua/het han & chan truy cap /orders khi chua dang nhap")
    public void TC_SCR2_SEC_009_sessionRevokedAndPrivateRouteProtected() {
        HomePageObject homePage = openHomePage();
        homePage.openPageUrl(baseUrl + "/orders");
        sleepInSecond(1);
        Assert.assertNull(getAuthToken(), "Chua dang nhap vao /orders khong duoc co du lieu phien");

        loginWithDemoAccount();
        corruptAuthToken();
        homePage.openPageUrl(baseUrl + "/orders");
        sleepInSecond(2);
        Assert.assertTrue(getDriver().findElements(By.cssSelector("[data-testid='auth-modal']")).size() > 0
                        || getAuthToken() == null
                        || isTextVisibleOnPage(GlobalConstants.SESSION_EXPIRED_MESSAGE)
                        || isTextVisibleOnPage("Đăng nhập"),
                "Token bi sua/het han phai bi thu hoi phien va yeu cau dang nhap lai");
    }
}

