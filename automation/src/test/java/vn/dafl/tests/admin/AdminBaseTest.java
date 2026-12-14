package vn.dafl.tests.admin;

import org.openqa.selenium.By;
import org.testng.Assert;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.AdminPageObject;
import vn.dafl.pageObjects.AuthModalPageObject;

/**
 * Lop co so cho cac test class Admin (:3001).
 * Cung cap thao tac dang nhap Super Admin, mo trang Admin va helper kiem thu RBAC.
 */
public abstract class AdminBaseTest extends BaseTest {

    protected AdminPageObject openAdminPortal() {
        AdminPageObject admin = new AdminPageObject();
        admin.openAdminPage();
        admin.waitForAdminGateResolved();
        return admin;
    }

    protected AdminPageObject loginAsSuperAdmin() {
        AdminPageObject admin = openAdminPortal();
        if (getDriver().getCurrentUrl().contains("/login") || !admin.isAdminMenuDisplayed()) {
            AuthModalPageObject auth = new AuthModalPageObject();
            auth.loginAs(GlobalConstants.ADMIN_EMAIL, GlobalConstants.ADMIN_PASSWORD);
            admin.waitForAdminGateResolved();
        }
        Assert.assertTrue(admin.isAdminMenuDisplayed(), "Super Admin phai dang nhap thanh cong va thay menu quan tri");
        return admin;
    }

    protected AdminPageObject loginAdminWith(String emailOrUsername, String password) {
        AdminPageObject admin = openAdminPortal();
        AuthModalPageObject auth = new AuthModalPageObject();
        auth.loginAs(emailOrUsername, password);
        sleepInSecond(2);
        return admin;
    }

    protected boolean hasAdminSidebarNav(String navKey) {
        return !getDriver().findElements(By.cssSelector("[data-testid='admin-nav-" + navKey + "']")).isEmpty();
    }

    /**
     * Kiem tra 1 quyen RBAC theo chuan SRS:
     * - Du quyen (Super Admin) -> khong bi 403
     * - Thieu quyen (Customer / Staff khong co quyen) -> tra 403
     */
    protected void assertRbacEndpoint(String method, String path, String jsonBody,
                                      String superAdminToken, String unauthorizedToken,
                                      String permissionName) {
        ApiHelper.ApiResponse okResp = ApiHelper.request(method, path, jsonBody, superAdminToken);
        Assert.assertNotEquals(okResp.statusCode, 403,
                "Super Admin voi quyen '" + permissionName + "' khong duoc bi 403 tai " + method + " " + path);

        ApiHelper.ApiResponse deniedResp = ApiHelper.request(method, path, jsonBody, unauthorizedToken);
        Assert.assertTrue(deniedResp.statusCode == 403 || deniedResp.statusCode == 401,
                "Thieu quyen '" + permissionName + "' phai bi chan 403/401 tai " + method + " " + path
                        + ", thuc te: " + deniedResp.statusCode);
    }
}

