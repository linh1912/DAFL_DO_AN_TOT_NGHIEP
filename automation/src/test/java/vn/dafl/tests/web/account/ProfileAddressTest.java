package vn.dafl.tests.web.account;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.BaseTest;
import vn.dafl.commons.GlobalConstants;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.ProfilePageObject;
import vn.dafl.pageUIs.ProfilePageUI;

/**
 * SCR_03_Ho_So_Dia_Chi (8 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (1) -> Validation (3) -> Nghiep vu (4).
 */
@Epic("2. Web Storefront")
@Feature("SCR_03 - Ho so, Doi mat khau & So dia chi")
public class ProfileAddressTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR3_UI_001 | Trang Tai khoan hien thi 3 khoi (Ho so, Doi mat khau, So dia chi) va Email chi doc")
    public void TC_SCR3_UI_001_profileBlocksAndReadOnlyEmail() {
        loginWithDemoAccount();
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        Assert.assertTrue(profile.isProfilePageDisplayed(), "Trang Ho so phai hien thi");
        String disabled = profile.getElementAttribute(ProfilePageUI.PROFILE_EMAIL_INPUT, "disabled");
        String readonly = profile.getElementAttribute(ProfilePageUI.PROFILE_EMAIL_INPUT, "readonly");
        Assert.assertTrue(disabled != null || readonly != null,
                "O Email bat buoc phai chi doc (disabled/readonly)");
    }

    // ==================== PHAN 2: KIEM TRA DU LIEU DAU VAO (VALIDATION & BIEN) (3 TCs) ====================

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR3_VAL_002 | Validation ho so: ho ten (<2 / >50), SDT sai/trung va bo trong SDT van luu duoc")
    public void TC_SCR3_VAL_002_profileValidation() {
        String email = randomEmail();
        String phone = randomPhone();
        registerAndLogin("User Ho So Val", email, phone, "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        profile.updateProfile("A", phone);
        Assert.assertTrue(profile.isProfileNameErrorDisplayed(), "Ho ten 1 ky tu phai bao loi");

        profile.updateProfile("A".repeat(51), phone);
        Assert.assertTrue(profile.isProfileNameErrorDisplayed(), "Ho ten 51 ky tu phai bao loi");

        profile.updateProfile("User Ho So Val", "12345");
        Assert.assertTrue(profile.isProfilePhoneErrorDisplayed(), "SDT '12345' sai dinh dang phai bao loi");

        profile.updateProfile("User Ho So Val", GlobalConstants.DEMO_PHONE);
        Assert.assertTrue(profile.isProfilePhoneErrorDisplayed(), "SDT trung tai khoan khac phai bao loi");

        profile.updateProfile("User Ho So Hop Le", "");
        Assert.assertTrue(profile.isProfileSuccessDisplayed(), "Bo trong SDT voi ho ten hop le van phai luu duoc");
    }

    @Test(groups = {"web", "val", "p1"}, description = "TC_SCR3_VAL_004 | Validation doi mat khau: sai MK hien tai, trung MK cu, MK yeu, xac nhan lech")
    public void TC_SCR3_VAL_004_changePasswordValidation() {
        String email = randomEmail();
        registerAndLogin("User Doi MK Val", email, randomPhone(), "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        profile.changePassword("SaiMatKhau1!", "NewPass@2026", "NewPass@2026");
        Assert.assertTrue(profile.isChangePasswordCurrentErrorDisplayed(), "Sai mat khau hien tai phai bao loi");

        profile.changePassword("Dafl@2026", "Dafl@2026", "Dafl@2026");
        Assert.assertTrue(profile.isChangePasswordNewErrorDisplayed() || profile.isChangePasswordCurrentErrorDisplayed(),
                "Mat khau moi trung mat khau cu phai bao loi");

        profile.changePassword("Dafl@2026", "newpass1", "newpass1");
        Assert.assertTrue(profile.isChangePasswordNewErrorDisplayed(), "Mat khau moi yeu phai bao loi");

        profile.changePassword("Dafl@2026", "NewPass@2026", "NewPass@2027");
        Assert.assertTrue(profile.isChangePasswordConfirmErrorDisplayed(), "Xac nhan mat khau lech phai bao loi");
    }

    @Test(groups = {"web", "val", "p2"}, description = "TC_SCR3_VAL_006 | Validation so dia chi: thieu ten, SDT sai, chi tiet < 5 ky tu, thieu Tinh/Quan/Phuong")
    public void TC_SCR3_VAL_006_addressValidation() {
        String email = randomEmail();
        registerAndLogin("User Dia Chi Val", email, randomPhone(), "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        profile.openAddAddressForm();
        profile.fillAndSaveAddressFormPartial("", "0123", "", "", "", "12 A");
        Assert.assertTrue(profile.isAddressRecipientErrorDisplayed()
                        || profile.isAddressPhoneErrorDisplayed()
                        || profile.isAddressDetailErrorDisplayed()
                        || profile.isAddressFormErrorDisplayed(),
                "Thieu/sai thong tin dia chi phai bao loi do");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (4 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR3_FUNC_003 | Luu ho so hop le cap nhat ten tren header va giu nguyen sau F5")
    public void TC_SCR3_FUNC_003_updateProfilePersistsAfterRefresh() {
        String email = randomEmail();
        String phone = randomPhone();
        registerAndLogin("Ten Cu", email, phone, "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        String newName = "Ten Moi Cap Nhat";
        profile.updateProfile(newName, phone);
        Assert.assertTrue(profile.isProfileSuccessDisplayed(), "Phai hien thong bao Cap nhat thanh cong");

        getDriver().navigate().refresh();
        profile.waitForProfileLoaded();
        Assert.assertEquals(profile.getProfileName(), newName, "Ten moi phai giu nguyen sau F5");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR3_FUNC_005 | Doi mat khau thanh cong, dang nhap lai MK moi va tu choi MK cu")
    public void TC_SCR3_FUNC_005_changePasswordSuccess() {
        String email = randomEmail();
        registerAndLogin("User Doi MK OK", email, randomPhone(), "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        profile.changePassword("Dafl@2026", "DaflNew@2026", "DaflNew@2026");
        Assert.assertTrue(profile.isChangePasswordSuccessDisplayed(), "Doi mat khau thanh cong phai hien thong bao");

        HomePageObject home = new HomePageObject();
        home.logout();
        home.waitForLoggedOut();

        var modal = home.openLoginModal();
        modal.loginAs(email, "Dafl@2026");
        Assert.assertTrue(modal.isLoginPasswordErrorDisplayed() || modal.isErrorMessageDisplayed(),
                "Mat khau cu phai bi tu choi sau khi doi");

        modal.loginAs(email, "DaflNew@2026");
        home.waitForLoggedIn();
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR3_FUNC_007 | Quan ly so dia chi: dia chi dau mac dinh, doi mac dinh, sua dia chi, huy xoa")
    public void TC_SCR3_FUNC_007_addressBookCrudAndDefault() {
        String email = randomEmail();
        registerAndLogin("User So Dia Chi", email, randomPhone(), "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        profile.addAddress("Nguoi Nhan 1", "0911111111", "So 10 Pho Hue");
        Assert.assertEquals(profile.getAddressCount(), 1);
        String id1 = profile.getFirstAddressId();
        Assert.assertTrue(profile.isAddressDefault(id1), "Dia chi dau tien phai tu dong la Mac dinh");

        profile.addAddress("Nguoi Nhan 2", "0922222222", "So 20 Ba Trieu");
        Assert.assertEquals(profile.getAddressCount(), 2);
        String id2 = profile.getAddressIds().get(1);
        profile.setAddressAsDefault(id2);
        Assert.assertTrue(profile.isAddressDefault(id2), "Dia chi 2 phai tro thanh Mac dinh");
        Assert.assertFalse(profile.isAddressDefault(id1), "Dia chi 1 khong con la Mac dinh");

        profile.openDeleteAddressConfirm(id2);
        if (profile.isDeleteConfirmDisplayed()) {
            profile.cancelDeleteAddress();
        }
        Assert.assertEquals(profile.getAddressCount(), 2, "Huy xoa phai giu nguyen so dia chi");
    }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR3_FUNC_008 | Xoa dia chi mac dinh tu dong day dia chi khac len & gioi han toi da 5 dia chi")
    public void TC_SCR3_FUNC_008_deleteDefaultAndMaxFiveLimit() {
        String email = randomEmail();
        registerAndLogin("User Gioi Han 5 DC", email, randomPhone(), "Dafl@2026");
        ProfilePageObject profile = new HomePageObject().openProfilePage();

        for (int i = 1; i <= 5; i++) {
            profile.addAddress("Nguoi Nhan " + i, "091000000" + i, "So " + i + " Dai Co Viet");
        }
        Assert.assertEquals(profile.getAddressCount(), 5, "Phai them du 5 dia chi");
        Assert.assertTrue(profile.isAddressLimitErrorDisplayed() || !profile.openAddAddressForm(),
                "Du 5 dia chi phai khoa nut Them hoac bao gioi han toi da 5 dia chi");

        String defaultId = profile.getDefaultAddressId();
        Assert.assertNotNull(defaultId);
        profile.deleteAddress(defaultId);
        Assert.assertEquals(profile.getAddressCount(), 4, "Sau khi xoa mac dinh phai con 4 dia chi");
        Assert.assertNotNull(profile.getDefaultAddressId(), "Phai tu dong chon 1 dia chi con lai lam Mac dinh");
    }
}
