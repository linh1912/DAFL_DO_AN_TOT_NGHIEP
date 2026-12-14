package vn.dafl.tests.web.auth;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.AuthModalPageObject;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageUIs.AuthModalPageUI;

/**
 * SCR_01_Dang_Ky (13 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (4) -> Validation & Bien (8) -> Nghiep vu (1).
 */
@Epic("2. Web Storefront")
@Feature("SCR_01 - Dang ky tai khoan")
public class RegisterTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (4 TCs) ====================

    @Test(groups = {"web", "ui", "p3"}, description = "TC_SCR1_UI_001 | Hien thi tong the man hinh Dang ky (2 cot, logo DAFL, du truong va tab)")
    public void TC_SCR1_UI_001_registerLayout() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.switchToRegisterTab();

        Assert.assertTrue(auth.isRegisterFormDisplayed(), "Form Dang ky phai hien thi");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.AUTH_TAB_LOGIN), "Phai co tab Dang nhap");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.AUTH_TAB_REGISTER), "Phai co tab Dang ky");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.REGISTER_NAME_INPUT), "Thieu o Ho va ten");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.REGISTER_EMAIL_INPUT), "Thieu o Email");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.REGISTER_PHONE_INPUT), "Thieu o So dien thoai");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.REGISTER_PASSWORD_INPUT), "Thieu o Mat khau");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.REGISTER_CONFIRM_PASSWORD_INPUT), "Thieu o Nhap lai mat khau");
        Assert.assertTrue(auth.isElementDisplayed(AuthModalPageUI.REGISTER_SUBMIT_BTN), "Thieu nut Dang ky ngay");
        Assert.assertTrue(isTextVisibleOnPage("DAFL"), "Phai hien thi thuong hieu/logo DAFL");
    }

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR1_UI_002 | Bang kiem dieu kien mat khau 2x2 chuyen xanh theo tien do nhap")
    public void TC_SCR1_UI_002_passwordChecklistRealtime() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.enterRegisterPassword("dafl");
        Assert.assertFalse(auth.isLengthRuleSatisfied(), "'dafl' chua du 8 ky tu");
        Assert.assertFalse(auth.isUppercaseRuleSatisfied(), "'dafl' chua co chu hoa");

        auth.enterRegisterPassword("Dafl");
        Assert.assertTrue(auth.isUppercaseRuleSatisfied(), "'Dafl' phai dat quy tac chu hoa");

        auth.enterRegisterPassword("Dafl1");
        Assert.assertTrue(auth.isDigitRuleSatisfied(), "'Dafl1' phai dat quy tac chu so");

        auth.enterRegisterPassword("Dafl@2026");
        Assert.assertTrue(auth.isLengthRuleSatisfied(), "'Dafl@2026' phai dat >= 8 ky tu");
        Assert.assertTrue(auth.isUppercaseRuleSatisfied(), "'Dafl@2026' phai dat chu hoa");
        Assert.assertTrue(auth.isDigitRuleSatisfied(), "'Dafl@2026' phai dat chu so");
        Assert.assertTrue(auth.isSpecialRuleSatisfied(), "'Dafl@2026' phai dat ky tu dac biet");
    }

    @Test(groups = {"web", "ui", "p3"}, description = "TC_SCR1_UI_003 | Bieu tuong hien/an mat khau doc lap tai 2 o Mat khau va Nhap lai")
    public void TC_SCR1_UI_003_togglePasswordVisibilityIndependently() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.enterRegisterPassword("Dafl@2026");
        auth.enterRegisterConfirmPassword("Dafl@2026");
        Assert.assertEquals(auth.getRegisterPasswordInputType(), "password");
        Assert.assertEquals(auth.getRegisterConfirmPasswordInputType(), "password");

        auth.toggleRegisterPasswordVisibility();
        Assert.assertEquals(auth.getRegisterPasswordInputType(), "text", "O Mat khau phai hien chu");
        Assert.assertEquals(auth.getRegisterConfirmPasswordInputType(), "password", "O Nhap lai van phai an");

        auth.toggleRegisterConfirmPasswordVisibility();
        Assert.assertEquals(auth.getRegisterConfirmPasswordInputType(), "text", "O Nhap lai phai hien chu");

        auth.toggleRegisterPasswordVisibility();
        Assert.assertEquals(auth.getRegisterPasswordInputType(), "password", "O Mat khau phai an lai");
        Assert.assertEquals(auth.getRegisterConfirmPasswordInputType(), "text", "O Nhap lai van doc lap");
    }

    @Test(groups = {"web", "ui", "p3"}, description = "TC_SCR1_UI_004 | Chuyen tab Dang nhap <-> Dang ky lam sach toan bo thong bao loi cu")
    public void TC_SCR1_UI_004_switchTabClearsErrors() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.submitLogin();
        Assert.assertTrue(auth.isLoginEmailErrorDisplayed() || auth.isLoginPasswordErrorDisplayed(),
                "Can co loi o form Dang nhap truoc khi doi tab");

        auth.switchToRegisterTab();
        Assert.assertFalse(auth.isAnyRegisterFieldErrorVisible(), "Form Dang ky moi mo khong duoc co loi");

        auth.switchToLoginTab();
        Assert.assertFalse(auth.isLoginPasswordErrorVisible(), "Quay lai tab Dang nhap phai sach loi cu");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (8 TCs) ====================

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR1_VAL_005 | Bo trong tat ca cac truong bat buoc khi Dang ky")
    public void TC_SCR1_VAL_005_emptyAllRequiredFields() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.register("", "", "", "", "");

        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_NAME_ERROR), "Phai bao loi o Ho ten");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_EMAIL_ERROR), "Phai bao loi o Email");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_PHONE_ERROR), "Phai bao loi o SDT");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_PASSWORD_ERROR), "Phai bao loi o Mat khau");
        Assert.assertTrue(auth.isModalStillOpen(), "Khong duoc dong modal / tao tai khoan");
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR1_VAL_006 | Ho ten ngan hon 2 ky tu (1) hoac dai hon 50 ky tu (51)")
    public void TC_SCR1_VAL_006_nameLengthBoundary() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.register("A", randomEmail(), randomPhone(), "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_NAME_ERROR),
                "Ho ten 1 ky tu phai bao loi");

        String name51 = "A".repeat(51);
        auth.register(name51, randomEmail(), randomPhone(), "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_NAME_ERROR),
                "Ho ten 51 ky tu phai bao loi");
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR1_VAL_007 | Bo trong Email hoac nhap Email sai dinh dang khi Dang ky")
    public void TC_SCR1_VAL_007_emailEmptyOrInvalidFormat() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.register("Nguyen Van A", "", randomPhone(), "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_EMAIL_ERROR),
                "Email trong phai bao loi");

        auth.register("Nguyen Van A", "udw", randomPhone(), "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_EMAIL_ERROR),
                "Email sai dinh dang 'udw' phai bao loi");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR1_VAL_008 | Dang ky bang email da ton tai cua Khach hoac Quan tri (khong phan biet hoa thuong)")
    public void TC_SCR1_VAL_008_duplicateEmailAcrossSystem() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.register("Nguyen Van Test", GlobalConstants.DEMO_EMAIL.toUpperCase(), randomPhone(), "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_EMAIL_ERROR),
                "Email trung Khach (hoa/thuong) phai bao loi");
        Assert.assertTrue(auth.getRegisterEmailError().contains(GlobalConstants.DUPLICATE_EMAIL_MESSAGE),
                "Thong diep phai bao Email da duoc su dung");
        Assert.assertEquals(auth.getRegisterPasswordValue(), "", "Phai xoa trong o mat khau khi loi");
        Assert.assertEquals(auth.getRegisterConfirmPasswordValue(), "", "Phai xoa trong o xac nhan mat khau");

        auth.register("Nguyen Van Test", GlobalConstants.ADMIN_EMAIL.toUpperCase(), randomPhone(), "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_EMAIL_ERROR),
                "Email trung Quan tri phai bi tu choi toan he thong");
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR1_VAL_009 | SDT trong hoac sai dinh dang (9 so / khong bat dau bang 0)")
    public void TC_SCR1_VAL_009_phoneInvalidFormat() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        String[] invalidPhones = {"", "098765432", "1987654321"};
        for (String phone : invalidPhones) {
            auth.register("Nguyen Van Test", randomEmail(), phone, "Dafl@2026", "Dafl@2026");
            Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_PHONE_ERROR),
                    "SDT khong hop le '" + phone + "' phai bao loi");
        }
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR1_VAL_010 | Dang ky bang so dien thoai da ton tai")
    public void TC_SCR1_VAL_010_duplicatePhone() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.register("Nguyen Van Test", randomEmail(), GlobalConstants.DEMO_PHONE, "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_PHONE_ERROR),
                "SDT trung phai bao loi duoi o SDT");
        Assert.assertTrue(auth.getRegisterPhoneError().contains(GlobalConstants.DUPLICATE_PHONE_MESSAGE),
                "Thong diep phai bao So dien thoai da duoc su dung");
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR1_VAL_011 | Mat khau thieu chu hoa, thieu so, thieu ky tu dac biet hoac < 8 ky tu")
    public void TC_SCR1_VAL_011_weakPasswordRejected() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        String[] weakPasswords = {"dafl@2026", "Dafl@abc", "Dafl2026", "Da@26"};
        for (String pwd : weakPasswords) {
            auth.register("Nguyen Van Test", randomEmail(), randomPhone(), pwd, pwd);
            Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_PASSWORD_ERROR),
                    "Mat khau yeu '" + pwd + "' phai bi tu choi");
        }
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR1_VAL_012 | Bo trong Nhap lai mat khau hoac nhap lai khong khop")
    public void TC_SCR1_VAL_012_confirmPasswordMismatch() {
        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();

        auth.register("Nguyen Van Test", randomEmail(), randomPhone(), "Dafl@2026", "");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_CONFIRM_PASSWORD_ERROR),
                "Bo trong nhap lai mat khau phai bao loi");

        auth.register("Nguyen Van Test", randomEmail(), randomPhone(), "Dafl@2026", "Dafl@2027");
        Assert.assertTrue(auth.isFieldErrorDisplayed(AuthModalPageUI.REGISTER_CONFIRM_PASSWORD_ERROR),
                "Nhap lai mat khau khong khop phai bao loi");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (1 TC) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR1_FUNC_013 | Dang ky hop le: khong tu dang nhap, chuyen ve Dang nhap dien san email va dang nhập thanh cong")
    public void TC_SCR1_FUNC_013_registerSuccessAndLogin() {
        String email = randomEmail();
        String phone = randomPhone();
        String fullName = "Khach Hang Moi SRS";
        String password = "Dafl@2026";

        HomePageObject homePage = openHomePage();
        AuthModalPageObject auth = homePage.openLoginModal();
        auth.register(fullName, email, phone, password, password);

        Assert.assertTrue(auth.isRegisterSuccessDisplayed(), "Phai hien thong bao Dang ky thanh cong");
        Assert.assertNull(getAuthToken(), "Sau dang ky KHONG duoc tu dong dang nhap (chua co token)");
        Assert.assertTrue(auth.isLoginFormDisplayed(), "Phai tu dong chuyen ve tab Dang nhap");

        auth.loginAs(email, password);
        homePage.waitForLoggedIn();
        Assert.assertNotNull(getAuthToken(), "Dang nhap ngay sau dang ky phai cap JWT token");
        Assert.assertTrue(homePage.getAccountDisplayName().contains(fullName),
                "Ten hien thi tren header phai dung ten vua dang ky");
    }
}

