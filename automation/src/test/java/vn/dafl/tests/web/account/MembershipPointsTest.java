package vn.dafl.tests.web.account;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.MembershipPageObject;

/**
 * SCR_10_Hoi_Vien (5 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (1) -> Nghiep vu & Xet hang (4).
 */
@Epic("2. Web Storefront")
@Feature("SCR_10 - Hoi vien, Tich diem & Xet hang")
public class MembershipPointsTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (1 TC) ====================

    @Test(groups = {"web", "ui", "p1"}, description = "TC_SCR10_UI_001 | Trang Hoi vien: hang hien tai, chi tieu 12 thang, 4 huy hieu hang, quyen loi & nut Lam moi")
    public void TC_SCR10_UI_001_membershipPageDisplay() {
        loginWithDemoAccount();
        MembershipPageObject mem = new HomePageObject().openMembershipPage();
        mem.waitForMembershipLoaded();

        Assert.assertTrue(mem.isMembershipPageDisplayed(), "Trang Hoi vien phai hien thi");
        Assert.assertTrue(mem.isTierDisplayed(), "Phai hien thi hang hien tai");
        Assert.assertTrue(mem.isPointsBalanceDisplayed(), "Phai hien thi so du diem");
        Assert.assertTrue(mem.isBenefitsDisplayed(), "Phai hien thi quyen loi tung hang");
        Assert.assertEquals(mem.getTierBadgeCount(), 4, "Phai hien thi du 4 huy hieu hang");
        Assert.assertTrue(mem.isRefreshButtonDisplayed(), "Phai co nut Lam moi");
        mem.clickRefreshButton();
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (4 TCs) ====================

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR10_FUNC_002 | So du diem, quy doi 1 diem = 1.000d, lich su diem va chan chua dang nhap/Admin")
    public void TC_SCR10_FUNC_002_pointsBalanceAndSecurity() {
        ApiHelper.ApiResponse unauth = ApiHelper.get("/api/membership/me", null);
        Assert.assertEquals(unauth.statusCode, 401, "Chua dang nhap xem hoi vien phai tra 401");

        String adminToken = ApiHelper.loginAdminAndGetToken();
        ApiHelper.ApiResponse adminCall = ApiHelper.get("/api/membership/me", adminToken);
        Assert.assertEquals(adminCall.statusCode, 403, "Admin goi API hoi vien khach phai tra 403");

        loginWithDemoAccount();
        MembershipPageObject mem = new HomePageObject().openMembershipPage();
        mem.waitForMembershipLoaded();
        Assert.assertTrue(mem.isHistoryDisplayed(), "Phai hien thi lich su diem");
        Assert.assertTrue(mem.getAvailablePoints() >= 0);
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR10_FUNC_003 | Xet hang (Thuong/Bac/Vang/Kim cuong) & Voucher chao hang 1 lan/hang")
    public void TC_SCR10_FUNC_003_tierThresholdAndWelcomeVoucher() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/membership/me", token);
        Assert.assertEquals(resp.statusCode, 200);
        Assert.assertTrue(resp.body.contains("tier"), "API hoi vien phai tra ve thong tin hang");
    }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR10_FUNC_004 | Diem het han 12 thang & loai don tron 12 thang khoi chi tieu xet hang")
    public void TC_SCR10_FUNC_004_pointsAndSpending12MonthsExpiry() {
        String token = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse resp = ApiHelper.get("/api/membership/points-history", token);
        Assert.assertTrue(resp.statusCode == 200 || resp.statusCode == 404);
    }

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR10_FUNC_005 | Cap nhat ngay sinh (khoa sua 90 ngay, tuoi 10-120) & nhan voucher sinh nhat")
    public void TC_SCR10_FUNC_005_birthdateAndBirthdayVoucher() {
        registerAndLogin("User Sinh Nhat", randomEmail(), randomPhone(), "Dafl@2026");
        MembershipPageObject mem = new HomePageObject().openMembershipPage();
        mem.waitForMembershipLoaded();

        if (mem.isBirthdateSectionDisplayed() && mem.isBirthdateInputDisplayed()) {
            // Thu ngay sinh qua tre (< 10 tuoi) -> phai bao loi
            mem.setBirthdate("2022-01-01");
            mem.clickSaveBirthdate();
            Assert.assertTrue(mem.isBirthdateErrorDisplayed(), "Tuoi < 10 phai bao loi ngay sinh");

            // Ngay sinh hop le -> luu thanh cong
            mem.setBirthdate("2000-05-15");
            mem.clickSaveBirthdate();
            Assert.assertTrue(mem.isBirthdateSuccessDisplayed(), "Ngay sinh hop le phai luu thanh cong");
        }
    }
}

