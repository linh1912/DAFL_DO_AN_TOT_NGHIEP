package vn.dafl.commons;

/**
 * Factory tao du lieu test doc lap (qua API) cho cac luong E2E va kiem thu chuc nang.
 * Giam lap lai code setup va dam bao moi test case chay doc lap, khong xung dot du lieu.
 */
public class TestDataFactory {

    private TestDataFactory() {
    }

    public static String uniqueEmail(String prefix) {
        return prefix + "_" + System.currentTimeMillis() + "@dafl.vn";
    }

    public static String uniquePhone() {
        String tail = String.valueOf(System.nanoTime());
        return "09" + tail.substring(tail.length() - 8);
    }

    /** Tao san pham moi qua Admin API va tra ve response. */
    public static ApiHelper.ApiResponse createProductAsAdmin(String adminToken, String name, long price, int stock) {
        String body = String.format(
                "{\"name\":\"%s\",\"price\":%d,\"stock\":%d,\"categoryId\":1,\"isActive\":true}",
                ApiHelper.escapeJson(name), price, stock);
        return ApiHelper.post("/api/admin/products", body, adminToken);
    }

    /** Tao danh muc moi qua Admin API. */
    public static ApiHelper.ApiResponse createCategoryAsAdmin(String adminToken, String name, boolean isActive) {
        String body = String.format("{\"name\":\"%s\",\"isActive\":%s}", ApiHelper.escapeJson(name), isActive);
        return ApiHelper.post("/api/admin/categories", body, adminToken);
    }

    /** Khoa hoac mo khoa tai khoan khach hang qua Admin API. */
    public static ApiHelper.ApiResponse setCustomerStatus(String adminToken, long customerId, boolean isActive, String reason) {
        String body = String.format("{\"isActive\":%s,\"reason\":\"%s\"}", isActive, ApiHelper.escapeJson(reason));
        return ApiHelper.put("/api/admin/customers/" + customerId + "/status", body, adminToken);
    }
}

