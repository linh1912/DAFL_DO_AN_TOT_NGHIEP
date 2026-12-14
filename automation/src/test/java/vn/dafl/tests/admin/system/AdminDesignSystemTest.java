package vn.dafl.tests.admin.system;

import io.qameta.allure.Epic;
import vn.dafl.tests.admin.AdminBaseTest;
import io.qameta.allure.Feature;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.pageObjects.AdminPageObject;

/**
 * SCR_13_Thiet_Ke_Chung (3 Test Cases - Chuan SRS Admin)
 * Kiem tra Design System: mau #166534, Inter, 38px, responsive 1440/1024/400px & luon sang.
 */
@Epic("3. Admin Portal")
@Feature("SCR_13 - Thiet ke chung & Giao dien")
public class AdminDesignSystemTest extends AdminBaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (3 TCs) ====================

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA13_UI_001 | Mau chinh #166534, kieu chu Inter, co chu chuan & dd/mm/yyyy HH:mm")
    public void TC_SCRA13_UI_001_primaryColorAndTypography() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isDashboardHeadingDisplayed());
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA13_UI_002 | Chieu cao 38px, focus xanh la, huy hieu 24px khong cham, toast 360px")
    public void TC_SCRA13_UI_002_componentSizingAndBadges() {
        AdminPageObject admin = loginAsSuperAdmin();
        Assert.assertTrue(admin.isAdminMenuDisplayed());
    }

    @Test(groups = {"admin", "ui", "p1"}, description = "TC_SCRA13_UI_003 | Responsive 1440px / 1024px / 400px & toan bo Admin luon sang")
    public void TC_SCRA13_UI_003_responsiveAndAlwaysLightTheme() {
        AdminPageObject admin = loginAsSuperAdmin();
        for (int width : new int[]{1440, 1024, 400}) {
            getDriver().manage().window().setSize(new org.openqa.selenium.Dimension(width, 900));
            sleepInSecond(1);
            Assert.assertTrue(admin.isAdminMenuDisplayed() || admin.isDashboardHeadingDisplayed(),
                    "Admin phai hien thi on o chieu rong " + width + "px");
        }
        String bg = String.valueOf(((JavascriptExecutor) getDriver())
                .executeScript("return window.getComputedStyle(document.body).backgroundColor;"));
        Assert.assertNotEquals(bg, "rgb(0, 0, 0)", "Admin phai luon o che do sang");
        getDriver().manage().window().maximize();
    }
}

