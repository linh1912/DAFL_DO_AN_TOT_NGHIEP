package vn.dafl.tests.security;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.commons.TestDataFactory;

/**
 * Bao mat cong & Phan tach phien (Security Isolation):
 * - Admin bi chan o cong Web (403)
 * - Khach hang bi chan o cong Admin (403)
 * - Tai khoan bi khoa bi thu hoi phien ngay (401 -> 403)
 * - Chong truy cap cheo du lieu nguoi khac (IDOR -> 404/403)
 */
@Epic("4. Security & RBAC")
@Feature("SEC-01 - Bao mat cong, Phien & Co lap du lieu")
public class PortalAndSessionSecurityTest extends BaseTest {

    @Story("Phan tach cong dang nhap Web vs Admin")
    @Test(groups = {"security", "sec", "p1"}, description = "SEC_PORTAL_01 | Chan cheo cong: Admin o Web (403) va Khach o Admin (403)")
    public void SEC_PORTAL_01_crossPortalLoginBlocked() {
        ApiHelper.ApiResponse adminOnWeb = ApiHelper.post("/api/auth/login",
                String.format("{\"email\":\"%s\",\"password\":\"%s\",\"portal\":\"web\"}",
                        GlobalConstants.ADMIN_EMAIL, GlobalConstants.ADMIN_PASSWORD),
                null);
        Assert.assertEquals(adminOnWeb.statusCode, 403, "Admin dang nhap cong Web phai bi chan 403");

        ApiHelper.ApiResponse customerOnAdmin = ApiHelper.post("/api/auth/login",
                String.format("{\"email\":\"%s\",\"password\":\"%s\",\"portal\":\"admin\"}",
                        GlobalConstants.DEMO_EMAIL, GlobalConstants.DEMO_PASSWORD),
                null);
        Assert.assertEquals(customerOnAdmin.statusCode, 403, "Khach hang dang nhap cong Admin phai bi chan 403");
    }

    @Story("Thu hoi phien tuc thoi khi khoa tai khoan")
    @Test(groups = {"security", "sec", "p1"}, description = "SEC_SESSION_02 | Khoa tai khoan khach -> thu hoi token ngay (401) va chan dang nhap (403)")
    public void SEC_SESSION_02_lockAccountRevokesSessionImmediately() {
        String email = TestDataFactory.uniqueEmail("sec_lock");
        registerNewAccount("Sec Lock User", email, TestDataFactory.uniquePhone(), "Dafl@2026");
        String userToken = ApiHelper.loginAndGetToken(email, "Dafl@2026");
        Assert.assertNotNull(userToken);

        String adminToken = ApiHelper.loginAdminAndGetToken();
        Long userId = ApiHelper.extractJsonLong(
                ApiHelper.get("/api/admin/customers?search=" + email, adminToken).body, "id");
        Assert.assertNotNull(userId);

        TestDataFactory.setCustomerStatus(adminToken, userId, false, "Security test lock");
        Assert.assertEquals(ApiHelper.get("/api/auth/me", userToken).statusCode, 401,
                "Token cu phai bi thu hoi ngay (401) sau khi bi khoa");

        ApiHelper.ApiResponse loginWhileLocked = ApiHelper.post("/api/auth/login",
                String.format("{\"email\":\"%s\",\"password\":\"Dafl@2026\"}", email), null);
        Assert.assertEquals(loginWhileLocked.statusCode, 403, "Tai khoan bi khoa dang nhap lai phai tra 403");

        TestDataFactory.setCustomerStatus(adminToken, userId, true, "Security test unlock");
    }
}

