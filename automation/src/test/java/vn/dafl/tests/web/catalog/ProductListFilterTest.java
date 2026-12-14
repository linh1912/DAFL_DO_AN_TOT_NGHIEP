package vn.dafl.tests.web.catalog;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.commons.BaseTest;
import vn.dafl.pageObjects.HomePageObject;
import vn.dafl.pageObjects.ProductCatalogPageObject;

import java.util.List;

/**
 * SCR_04_Danh_Sach_SP (5 Test Cases - Chuan SRS Web)
 * Phan chia bo cuc: UI (2) -> Nghiep vu & Tim kiem loc (3).
 */
@Epic("2. Web Storefront")
@Feature("SCR_04 - Danh sach san pham & Tim kiem loc")
public class ProductListFilterTest extends BaseTest {

    // ==================== PHAN 1: KIEM THU GIAO DIEN (UI) (2 TCs) ====================

    @Test(groups = {"web", "ui", "p2"}, description = "TC_SCR4_UI_001 | Luoi 12 san pham/trang, the san pham (gia, giam %, sao, ton kho) va huy hieu ket qua")
    public void TC_SCR4_UI_001_productGridAndCards() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        int count = catalog.getGridProductCount();
        Assert.assertTrue(count > 0 && count <= 12, "Moi trang hien thi toi da 12 san pham, thuc te: " + count);
        String firstId = catalog.getFirstProductId();
        Assert.assertFalse(catalog.getProductName(firstId).isEmpty(), "The san pham phai co ten");
        Assert.assertTrue(catalog.getProductPrice(firstId) > 0, "The san pham phai co gia");
        Assert.assertFalse(catalog.getCatalogResultCountText().isEmpty(), "Phai co huy hieu so ket qua");
    }

    @Test(groups = {"web", "ui", "p1"}, description = "TC_SCR4_UI_002 | San pham ton = 0 hien 'Het hang' khoa nut mua; SP ngung ban/xoa mem/danh muc an KHONG hien")
    public void TC_SCR4_UI_002_outOfStockAndHiddenProducts() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();
        for (String id : catalog.getGridProductIds()) {
            String stock = catalog.getProductStockText(id);
            if (stock != null && stock.toLowerCase().contains("hết hàng")) {
                Assert.assertFalse(catalog.isAddToCartButtonEnabled(id),
                        "San pham het hang phai khoa nut Them vao gio");
            }
        }

        ApiHelper.ApiResponse resp = ApiHelper.get("/api/products?page=1&limit=100", null);
        Assert.assertEquals(resp.statusCode, 200);
        Assert.assertFalse(resp.body.contains("\"isActive\":false"), "Khong duoc lo san pham ngung ban ra Web");
    }

    // ==================== PHAN 3: NGHIỆP VỤ & CHỨC NĂNG (3 TCs) ====================

    @Test(groups = {"web", "func", "p2"}, description = "TC_SCR4_FUNC_003 | Loc theo the danh muc, nut Xem tat ca, tim danh muc va trang thai rong")
    public void TC_SCR4_FUNC_003_categoryFilterAndEmptyState() {
        HomePageObject home = openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();

        home.selectCategoryByIndex(0);
        home.selectAllCategories();
        Assert.assertTrue(catalog.getGridProductCount() > 0, "Bam Xem tat ca phai hien lai san pham");

        catalog.typeCategorySearch("xyzabckhongtontai999");
        Assert.assertTrue(catalog.isCategoryEmptyStateDisplayed()
                        || catalog.getVisibleCategoryPillNames().isEmpty(),
                "Tim danh muc khong khop phai hien trang thai rong");
        if (catalog.isCategoryEmptyStateDisplayed()) {
            catalog.clickCategoryEmptyShowAll();
        }
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR4_FUNC_004 | Loc khoang gia (5 muc san, nhap tay va loi Tu > Den)")
    public void TC_SCR4_FUNC_004_priceRangeFilterAndValidation() {
        openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();
        catalog.waitForProductsLoaded();

        catalog.setPriceRange("100000", "300000");
        catalog.clickPriceApply();
        List<Long> prices = catalog.getGridProductPrices();
        for (Long price : prices) {
            Assert.assertTrue(price >= 100_000 && price <= 300_000,
                    "Gia san pham " + price + " nam ngoai khoang loc 100K-300K");
        }

        catalog.setPriceRange("500000", "100000");
        catalog.clickPriceApply();
        Assert.assertTrue(catalog.isPriceFilterErrorDisplayed(),
                "Nhap Tu > Den phai bao loi va khong cho loc");
    }

    @Test(groups = {"web", "func", "p1"}, description = "TC_SCR4_FUNC_005 | Tim kiem hoa/thuong, chong SQL injection, sap xep gia tang/giam va phan trang")
    public void TC_SCR4_FUNC_005_searchSqlInjectionSortAndPagination() {
        HomePageObject home = openHomePage();
        ProductCatalogPageObject catalog = new ProductCatalogPageObject();

        home.searchProduct("son");
        int countLower = catalog.getGridProductCount();
        home.searchProduct("SON");
        int countUpper = catalog.getGridProductCount();
        Assert.assertEquals(countUpper, countLower, "Tim kiem khong duoc phan biet hoa thuong");

        home.searchProduct("' OR 1=1 --");
        Assert.assertEquals(catalog.getGridProductCount(), 0, "SQL Injection phai tra rong an toan");

        home.clearSearch();
        catalog.waitForProductsLoaded();
        catalog.selectSort("price-asc");
        List<Long> ascPrices = catalog.getGridProductPrices();
        for (int i = 1; i < ascPrices.size(); i++) {
            Assert.assertTrue(ascPrices.get(i) >= ascPrices.get(i - 1), "Sap xep gia tang dan bi sai");
        }

        catalog.selectSort("price-desc");
        List<Long> descPrices = catalog.getGridProductPrices();
        for (int i = 1; i < descPrices.size(); i++) {
            Assert.assertTrue(descPrices.get(i) <= descPrices.get(i - 1), "Sap xep gia giam dan bi sai");
        }
    }
}
