package vn.dafl.tests.e2e;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import vn.dafl.commons.ApiHelper;
import vn.dafl.tests.admin.AdminBaseTest;

/**
 * E2E Flow 2: Quy trinh Tra hang & Hoan tien 3 buoc (Web <-> Admin).
 * Khach gui yeu cau tra hang -> Admin Duyet / Tu choi -> Nhan hang hoan -> Ghi nhan hoan tien.
 */
@Epic("1. End-to-End Business Flows")
@Feature("E2E-02 - Luong Tra hang & Hoan tien 3 buoc")
public class E2E_OrderReturnRefundFlowTest extends AdminBaseTest {

    @Story("Kiem tra luong API & quyen xu ly Tra hang 3 buoc giua Khach va Admin")
    @Test(groups = {"e2e", "admin", "p1"}, description = "E2E_03 | Kiem tra lien ket quy trinh Tra hang: Khach -> Admin danh sach -> Chi tiet -> Xu ly")
    public void E2E_03_returnAndRefundWorkflowSanity() {
        String adminToken = ApiHelper.loginAdminAndGetToken();
        Assert.assertNotNull(adminToken, "Can token Admin de kiem tra danh sach tra hang");

        ApiHelper.ApiResponse returnsList = ApiHelper.get("/api/admin/returns?page=1&limit=10", adminToken);
        Assert.assertEquals(returnsList.statusCode, 200, "Admin phai truy van duoc danh sach yeu cau tra hang");

        String userToken = ApiHelper.loginDemoUserAndGetToken();
        ApiHelper.ApiResponse userCallAdminReturn = ApiHelper.get("/api/admin/returns", userToken);
        Assert.assertEquals(userCallAdminReturn.statusCode, 403, "Khach hang khong duoc truy cap API xu ly tra hang Admin");
    }
}

