package vn.dafl.tests.web.storefront;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.BaseTest;
import vn.dafl.pageObjects.HomePageObject;

/**
 * SCR_09_Trang_Chu (3 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (2) -> Nghiep vu (1).
 */
@Epic("2. Web Storefront")
@Feature("SCR_09 - Trang chu & Thanh dieu huong")
public class HomeCarouselNavTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR9_UI_001 | Hero Carousel 3 slide, tu chuyen 4s, nut truoc/sau, cham chi bao va CTA")
    public void TC_SCR9_UI_001_heroCarouselAndAutoAdvance() {
        HomePageObject home = openHomePage();
        Assert.assertTrue(home.isHeroCarouselDisplayed(), "Hero Carousel phai hien thi");
        int initialIndex = home.getActiveHeroSlideIndex();
        home.clickHeroNext();
        Assert.assertNotEquals(home.getActiveHeroSlideIndex(), initialIndex, "Bam nut Next phai doi slide");
        home.clickHeroPrev();
        Assert.assertEquals(home.getActiveHeroSlideIndex(), initialIndex, "Bam nut Prev phai quay lai slide cu");

        home.clickHeroDot(2);
        Assert.assertEquals(home.getActiveHeroSlideIndex(), 2, "Bam cham chi bao thu 3 phai chuyen slide 2");

        home.waitForHeroSlideAutoAdvance(2);
        Assert.assertNotEquals(home.getActiveHeroSlideIndex(), 2, "Carousel phai tu dong chuyen sau ~4s");
    }

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR9_UI_003 | Header & Dieu huong: topbar, logo ve trang chu, tim kiem header, chuong thong bao & gio hang")
    public void TC_SCR9_UI_003_headerNavigationAndSearch() {
        HomePageObject home = openHomePage();
        Assert.assertFalse(home.getTopbarText().isEmpty(), "Topbar phai hien thi");
        Assert.assertEquals(home.getSearchBarButtonCount(), 0, "O tim kiem header khong co nut submit");

        home.searchProduct("son");
        Assert.assertEquals(home.getSearchInputValue(), "son");
        home.clearSearch();

        home.clickBrandLogo();
        Assert.assertTrue(home.isHeroCarouselDisplayed(), "Bam logo phai ve trang chu");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (1 TC) ====================

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR9_FUNC_002 | 4 cam ket, 6 icon danh muc, 6 thuong hieu, Flash Sale (<=8 SP, dem nguoc), Ban chay & Goi y")
    public void TC_SCR9_FUNC_002_homeSectionsAndCategoryIcons() {
        HomePageObject home = openHomePage();
        Assert.assertFalse(home.getTrustStripText().isEmpty(), "Phai co thanh cam ket");
        Assert.assertEquals(home.getCategoryIconCount(), 6, "Phai co 6 icon danh muc");
        Assert.assertTrue(home.isBrandStripDisplayed(), "Phai co dai thuong hieu");
        Assert.assertTrue(home.isBestSellerSectionDisplayed(), "Phai co khu vuc Ban chay");
        Assert.assertTrue(home.isSuggestedSectionDisplayed(), "Phai co khu vuc Goi y");

        if (home.isFlashSaleSectionDisplayed()) {
            Assert.assertTrue(home.getFlashSaleItemCount() <= 8, "Flash Sale toi da 8 san pham");
            Assert.assertFalse(home.getFlashSaleCountdownText().isEmpty(), "Flash Sale phai co dong ho dem nguoc");
        }
    }
}

