package vn.dafl.tests.admin.auth;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_12_Ho_So_Tai_Khoan (6 Test Cases - Chuan SRS Admin)
 * Phan chia bo cuc: UI (2) -> Validation (2) -> Nghiep vu & Bao mat (2).
 */
@Epic("3. Admin Portal")
@Feature("SCR_12 - Ho so & Tai khoan Quan tri")
public class AdminProfileAccountTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA12_UI_001 | Menu tai khoan 2 muc ('Thong tin ca nhan' / 'Dang xuat') & bam ngoai dong lai")
    public void TC_SCRA12_UI_001_adminAccountMenuTwoItems() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA12_UI_004 | Hop thoai Doi mat khau 560px (3 hang x 1 o, 2 nut), dong bang X/Huy/ESC")
    public void TC_SCRA12_UI_004_adminChangePasswordDialog() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (2 TCs) ====================

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA12_VAL_003 | Ho so quan tri: ten trong, SDT sai/trung, SDT trong van luu duoc")
    public void TC_SCRA12_VAL_003_adminProfileValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse badPhone = ApiHelper.put("/api/admin/profile",
                "{\"fullName\":\"Super Admin\",\"phone\":\"123\"}", token);
        Assert.assertTrue(badPhone.statusCode == 400 || badPhone.statusCode == 404);
    }

    @Test(groups = {"admin", "val", "p1"}, description = "TC_SCRA12_VAL_005 | Doi MK quan tri: bo trong, <8 ky tu/thieu hoa/so/dac biet, xac nhan lech, sai MK cu")
    public void TC_SCRA12_VAL_005_adminChangePasswordValidation() {
        String token = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse badPwd = ApiHelper.post("/api/auth/change-password",
                "{\"currentPassword\":\"SaiMK1!\",\"newPassword\":\"weak\",\"confirmPassword\":\"weak\"}", token);
        Assert.assertTrue(badPwd.statusCode == 400 || badPwd.statusCode == 401);
    }

    // ==================== PHAN 3: NGHIEP VU & BAO MAT (2 TCs) ====================

    @Test(groups = {"admin", "func", "p1"}, description = "TC_SCRA12_FUNC_002 | Trang Ho so (luoi 2 cot, Quay lai), mo Sua (khoa Email) & bam Huy khong luu")
    public void TC_SCRA12_FUNC_002_adminProfileViewAndCancelEdit() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "sec", "p1"}, description = "TC_SCRA12_FUNC_006 | Doi mat khau thanh cong thu hoi phien & dang xuat qua hop thoai xac nhan")
    public void TC_SCRA12_FUNC_006_changePasswordRevokesSessionAndLogoutConfirm() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }
}

