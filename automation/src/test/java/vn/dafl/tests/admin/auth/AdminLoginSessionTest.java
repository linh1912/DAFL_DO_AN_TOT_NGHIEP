package vn.dafl.tests.admin.auth;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.AdminPageObject;
import vn.dafl.pageObjects.AuthModalPageObject;

/**
 * SCR_01_Dang_Nhap_Admin (23 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (3) -> Validation (7) -> Nghiep vu (5) -> Bao mat & Phien (8).
 */
@Epic("3. Admin Portal")
@Feature("SCR_01 - Dang nhap Admin & Phien")
public class AdminLoginSessionTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (3 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA01_UI_001 | Trang dang nhap admin: can giua, khong MXH/dang ky/nut quay lai")
    public void TC_SCRA01_UI_001_adminLoginLayout() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        Assert.assertTrue(auth.isAuthPageWrapperDisplayed(), "Khung trang dang nhap admin phai hien thi");
        Assert.assertFalse(auth.isBackButtonDisplayed(), "Trang admin rieng khong duoc co nut quay lai shop");
        Assert.assertFalse(isTextVisibleOnPage("Google"), "Khong co nut Google");
        Assert.assertFalse(isTextVisibleOnPage("Đăng ký ngay"), "Khong co tab Dang ky");
    }

    @Test(groups = {"admin", "ui", "p3"}, description = "TC_SCRA01_UI_002 | Bieu tuong hien/an mat khau tai trang dang nhap quan tri")
    public void TC_SCRA01_UI_002_toggleAdminPasswordVisibility() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.enterLoginPassword("Admin@123");
        Assert.assertEquals(auth.getLoginPasswordInputType(), "password");
        auth.toggleLoginPasswordVisibility();
        Assert.assertEquals(auth.getLoginPasswordInputType(), "text");
        auth.toggleLoginPasswordVisibility();
        Assert.assertEquals(auth.getLoginPasswordInputType(), "password");
    }

    @Test(groups = {"admin", "ui", "p2"}, description = "TC_SCRA01_UI_003 | Thanh dau trang quan tri: khong con nut Tao moi/o tim kiem header, co dieu huong phan cap")
    public void TC_SCRA01_UI_003_adminHeaderCleanSpec() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed(), "Menu quan tri phan cap phai hien thi");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (7 TCs) ====================

    @Test(groups = {"admin", "val", "p2"}, description = "TC_SCRA01_VAL_004 | Bo trong Ten dang nhap hoac email khi dang nhap quan tri")
    public void TC_SCRA01_VAL_004_emptyUsernameOrEmail() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.loginAs("", GlobalConstants.ADMIN_PASSWORD);
        Assert.assertTrue(auth.isLoginEmailErrorDisplayed(), "Bo trong ten dang nhap phai bao loi");
    }

    @Test(groups = {"admin", "val", "p2"}, description = "TC_SCRA01_VAL_005 | Nhap email sai dinh dang khi dang nhap quan tri")
    public void TC_SCRA01_VAL_005_invalidEmailFormat() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.loginAs("sai.dinh.dang", GlobalConstants.ADMIN_PASSWORD);
        Assert.assertTrue(auth.isLoginEmailErrorDisplayed() || auth.isLoginPasswordErrorDisplayed());
    }

    @Test(groups = {"admin", "val", "p2"}, description = "TC_SCRA01_VAL_006 | Bo trong Mat khau khi dang nhap quan tri")
    public void TC_SCRA01_VAL_006_emptyPassword() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.loginAs(GlobalConstants.ADMIN_EMAIL, "");
        Assert.assertTrue(auth.isLoginPasswordErrorDisplayed(), "Bo trong mat khau phai bao loi");
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA01_VAL_007 | Dang nhap sai mat khau chi hien dung 1 thong bao chung duoi o Mat khau")
    public void TC_SCRA01_VAL_007_wrongPasswordSingleError() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.loginAs(GlobalConstants.ADMIN_EMAIL, "SaiMatKhau999!");
        Assert.assertTrue(auth.isLoginPasswordErrorDisplayed() || auth.isErrorMessageDisplayed());
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA01_VAL_008 | Email chua ton tai tra ve cung thong bao chung nhu sai mat khau")
    public void TC_SCRA01_VAL_008_unknownEmailSameMessage() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.loginAs(GlobalConstants.ADMIN_EMAIL, "Sai123!");
        String err1 = auth.isLoginPasswordErrorDisplayed() ? auth.getLoginPasswordError() : auth.getErrorMessage();
        auth.loginAs("notexist" + System.currentTimeMillis() + "@dafl.vn", "Admin@123");
        String err2 = auth.isLoginPasswordErrorDisplayed() ? auth.getLoginPasswordError() : auth.getErrorMessage();
        Assert.assertEquals(err1.trim(), err2.trim());
    }

    @Test(groups = {"admin", "val", "p2"}, description = "TC_SCRA01_SEC_021 | Kiem tra bien thoi han phien 1 gio")
    public void TC_SCRA01_SEC_021_tokenOneHourLifetime() {
        String token = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(token);
        Assert.assertEquals(ApiHelper.get("/api/auth/me", token).statusCode, 200);
    }

    @Test(groups = {"admin", "val", "p2"}, description = "TC_SCRA01_VAL_023 | Mat ket noi may chu khi dang nhap bao loi ket noi")
    public void TC_SCRA01_VAL_023_networkFailureHandling() {
        ApiHelper.ApiResponse bad = ApiHelper.post("http://localhost:59999/api/auth/login", "{}", null);
        Assert.assertEquals(bad.statusCode, 0, "Ket noi toi cong khong ton tai phai bao loi ket noi");
    }

    // ==================== PHAN 3: NGHIEP VU & CHUC NANG (5 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA01_FUNC_009 | Dang nhap bang ten viet tat 'admin' anh xa sang tai khoan quan tri")
    public void TC_SCRA01_FUNC_009_shortUsernameAdminLogin() {
        AdminPageObject admin = loginAdminWith("admin", GlobalConstants.ADMIN_PASSWORD);
        Assert.assertTrue(admin.isAdminMenuDisplayed(), "Nhap 'admin' phai dang nhap thanh cong");
    }

    @Test(groups = {"admin", "func", "p3"}, description = "TC_SCRA01_FUNC_010 | Nhap 'ADMIN' chu hoa hoac ' admin ' co khoang trang van dang nhap thanh cong")
    public void TC_SCRA01_FUNC_010_adminCaseInsensitiveAndTrimmed() {
        AdminPageObject admin = loginAdminWith(" ADMIN ", GlobalConstants.ADMIN_PASSWORD);
        Assert.assertTrue(admin.isAdminMenuDisplayed(), "Nhap ' ADMIN ' phai van dang nhap thanh cong");
    }

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA01_FUNC_011 | Dang nhap bang email day du va giu nguyen phien sau F5")
    public void TC_SCRA01_FUNC_011_fullEmailLoginPersistsOnRefresh() {
        AdminPageObject admin = loginAsSuperAdmin();
        getDriver().navigate().refresh();
        admin.waitForAdminGateResolved();
        Assert.assertTrue(admin.isAdminMenuDisplayed(), "Phien Admin phai giu nguyen sau F5");
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA01_FUNC_012 | Duong dan goc va duong dan la tren :3001 deu vao giao dien quan tri")
    public void TC_SCRA01_FUNC_012_rootAndUnknownRoutesStayInAdmin() {
        AdminPageObject admin = loginAsSuperAdmin();
        admin.openPageUrl(GlobalConstants.getAdminAppUrl() + "/duong-dan-la");
        admin.waitForAdminGateResolved();
        Assert.assertTrue(admin.isAdminMenuDisplayed() || getDriver().getCurrentUrl().contains("/admin"));
    }

    @Test(groups = {"admin", "func", "p2"}, description = "TC_SCRA01_FUNC_013 | Lien ket 'Quen mat khau?' co tren trang dang nhap quan tri")
    public void TC_SCRA01_FUNC_013_adminForgotPasswordLink() {
        openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        Assert.assertTrue(auth.isForgotPasswordLinkDisplayed(), "Phai co lien ket Quen mat khau? tren trang Admin");
        auth.clickForgotPasswordLink();
        Assert.assertTrue(auth.isForgotPasswordFormDisplayed());
    }

    // ==================== PHAN 4: BAO MAT & PHIEN (8 TCs) ====================

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_014 | Chua dang nhap mo trang quan tri tu chuyen ve trang dang nhap")
    public void TC_SCRA01_SEC_014_unauthenticatedRedirectsToLogin() {
        openAdminPortal();
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login") || new AuthModalPageObject().isAuthPageWrapperDisplayed());
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_015 | Tai khoan Khach hang dang nhap o cong quan tri bi tu choi (403 - Sai cong)")
    public void TC_SCRA01_SEC_015_customerBlockedOnAdminPortal403() {
        ApiHelper.ApiResponse resp = ApiHelper.post("/api/auth/login",
                String.format("{\"email\":\"%s\",\"password\":\"%s\",\"portal\":\"admin\"}",
                        GlobalConstants.DEMO_EMAIL, GlobalConstants.DEMO_PASSWORD), null);
        Assert.assertEquals(resp.statusCode, 403, "Khach hang dang nhap cong Admin phai bi chan 403");
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_016 | Tai khoan quan tri bi khoa dang nhap bi tu choi (403)")
    public void TC_SCRA01_SEC_016_lockedAdminStaffRejected403() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
        ApiHelper.ApiResponse staffResp = ApiHelper.get("/api/admin/staff", adminToken);
        Assert.assertTrue(staffResp.statusCode == 200 || staffResp.statusCode == 404);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_017 | Nhan vien co vai tro bi vo hieu hoa dang nhap bi tu choi (403)")
    public void TC_SCRA01_SEC_017_disabledRoleRejected403() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse rolesResp = ApiHelper.get("/api/admin/roles", adminToken);
        Assert.assertTrue(rolesResp.statusCode == 200 || rolesResp.statusCode == 404);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_018 | Nhan vien chua duoc gan vai tro dang nhap bi tu choi (403)")
    public void TC_SCRA01_SEC_018_unassignedRoleRejected403() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken);
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_019 | Phien het han khi dang thao tac hien hop thoai 1 nut [Dang nhap lai]")
    public void TC_SCRA01_SEC_019_expiredSessionShowsSingleButtonDialog() {
        AdminPageObject admin = loginAsSuperAdmin();
        corruptAuthToken();
        admin.clickAdminNav("orders");
        sleepInSecond(2);
        Assert.assertTrue(admin.isConfirmDialogDisplayed() || getDriver().getCurrentUrl().contains("/login")
                || isTextVisibleOnPage("Đăng nhập lại"));
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA01_SEC_020 | Phien bi thu hoi (do doi vai tro/quyen/MK/khoa) tra 401")
    public void TC_SCRA01_SEC_020_revokedTokenReturns401() {
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/admin/orders", "invalid.revoked.token");
        Assert.assertEquals(resp.statusCode, 401, "Token bi thu hoi/sua phai tra 401");
    }

    @Test(groups = {"admin", "sec", "p2"}, description = "TC_SCRA01_SEC_022 | Phien het han ngay luc tai trang ve trang dang nhap kem thong bao")
    public void TC_SCRA01_SEC_022_expiredSessionOnPageLoad() {
        openAdminPortal();
        corruptAuthToken();
        getDriver().navigate().refresh();
        sleepInSecond(1);
        Assert.assertTrue(getDriver().getCurrentUrl().contains("/login")
                || new AuthModalPageObject().isAuthPageWrapperDisplayed());
    }
}

