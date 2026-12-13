package com.QuanLyNHHS.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import com.QuanLyNHHS.dto.*;
import com.QuanLyNHHS.model.*;
import com.QuanLyNHHS.repository.*;
import com.QuanLyNHHS.service.*;
import com.QuanLyNHHS.support.MenuTestApplication;
import jakarta.validation.ConstraintViolationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.FilterChainProxy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(classes = MenuTestApplication.class)
@ActiveProfiles("test")
class MenuCrudIntegrationTests {
    @Autowired WebApplicationContext context;
    @Autowired FilterChainProxy security;
    @Autowired LoaiMonService categories;
    @Autowired MonAnService dishes;
    @Autowired NhanVienService staff;
    @Autowired LoaiMonRepository categoryRepository;
    @Autowired MonAnRepository dishRepository;
    @Autowired NhanVienRepository staffRepository;
    @Autowired HoaDonRepository invoices;
    @Autowired CTHoaDonRepository details;
    @Autowired BanAnRepository tables;
    @Autowired PhieuNhapRepository receipts;
    @Autowired NhaCungCapRepository suppliers;
    @Autowired TaiKhoanRepository accounts;
    @Autowired DinhLuongMonRepository recipes;
    @Autowired XuatKhoHoaDonRepository stockExports;
    @Autowired PasswordEncoder passwordEncoder;
    MockMvc mvc;
    MockHttpSession session;
    CsrfToken csrf;

    @BeforeEach
    void setup() throws Exception {
        stockExports.deleteAll();
        recipes.deleteAll();
        details.deleteAll();
        invoices.deleteAll();
        tables.deleteAll();
        receipts.deleteAll();
        dishRepository.deleteAll();
        categoryRepository.deleteAll();
        accounts.deleteAll();
        staffRepository.deleteAll();
        suppliers.deleteAll();
        mvc = MockMvcBuilders.webAppContextSetup(context).addFilters(security).build();
        session = new MockHttpSession();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                "admin", "", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(authentication));
        var result = mvc.perform(get("/loai-mon/them").session(session)).andReturn();
        assertEquals(200, result.getResponse().getStatus());
        csrf = (CsrfToken) result.getRequest().getAttribute(CsrfToken.class.getName());
        assertNotNull(csrf);
    }

    @Test
    void fourRolesHaveSeparateAccessAndOldEmployeeRoleHasNoDirectAccess() throws Exception {
        MockHttpSession employee = roleSession("ROLE_NHAN_VIEN");
        MockHttpSession cashier = roleSession("ROLE_THU_NGAN");
        MockHttpSession warehouse = roleSession("ROLE_QUAN_LY_KHO");
        MockHttpSession accountant = roleSession("ROLE_KE_TOAN");
        assertEquals(403, mvc.perform(get("/").session(employee)).andReturn().getResponse().getStatus());
        assertEquals(404, mvc.perform(get("/hoa-don/them").session(cashier)).andReturn().getResponse().getStatus());
        assertEquals(403, mvc.perform(get("/nhan-vien").session(cashier)).andReturn().getResponse().getStatus());
        assertEquals(403, mvc.perform(get("/bao-cao").session(cashier)).andReturn().getResponse().getStatus());
        assertEquals(404, mvc.perform(get("/phieu-nhap/them").session(warehouse)).andReturn().getResponse().getStatus());
        assertEquals(403, mvc.perform(get("/hoa-don").session(warehouse)).andReturn().getResponse().getStatus());
        assertEquals(404, mvc.perform(get("/bao-cao").session(accountant)).andReturn().getResponse().getStatus());
        assertEquals(404, mvc.perform(get("/phieu-nhap").session(accountant)).andReturn().getResponse().getStatus());
        assertEquals(403, mvc.perform(get("/phieu-nhap/them").session(accountant)).andReturn().getResponse().getStatus());
        assertEquals(403, mvc.perform(get("/tai-khoan").session(accountant)).andReturn().getResponse().getStatus());
    }

    private MockHttpSession roleSession(String role) {
        MockHttpSession roleSession = new MockHttpSession();
        var authentication = UsernamePasswordAuthenticationToken.authenticated(
                "test", "", List.of(new SimpleGrantedAuthority(role)));
        roleSession.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                new SecurityContextImpl(authentication));
        return roleSession;
    }

    @Test
    void adminCreatesAccountWithHashedPasswordAndValidRole() throws Exception {
        var created = mvc.perform(post("/tai-khoan").session(session)
                .param(csrf.getParameterName(), csrf.getToken())
                .param("hoTen", "  Thu ngân thử  ")
                .param("tenDangNhap", "  TEST_CASHIER  ")
                .param("matKhau", "StrongPass@2026")
                .param("vaiTro", "THU_NGAN")).andReturn();
        assertEquals(302, created.getResponse().getStatus());
        TaiKhoan account = accounts.findByTenDangNhap("test_cashier").orElseThrow();
        assertEquals("Thu ngân thử", account.getHoTen());
        assertEquals("THU_NGAN", account.getVaiTro());
        assertTrue(passwordEncoder.matches("StrongPass@2026", account.getMatKhau()));
        assertNotEquals("StrongPass@2026", account.getMatKhau());

        mvc.perform(post("/tai-khoan").session(session)
                .param(csrf.getParameterName(), csrf.getToken())
                .param("hoTen", "Duplicate")
                .param("tenDangNhap", "test_cashier")
                .param("matKhau", "StrongPass@2026")
                .param("vaiTro", "ADMIN")).andReturn();
        assertEquals(1, accounts.count());

        for (String role : List.of("QUAN_LY_KHO", "KE_TOAN")) {
            mvc.perform(post("/tai-khoan").session(session)
                    .param(csrf.getParameterName(), csrf.getToken())
                    .param("hoTen", role)
                    .param("tenDangNhap", role.toLowerCase())
                    .param("matKhau", "StrongPass@2026")
                    .param("vaiTro", role)).andReturn();
            assertEquals(role, accounts.findByTenDangNhap(role.toLowerCase()).orElseThrow().getVaiTro());
        }
        mvc.perform(post("/tai-khoan").session(session)
                .param(csrf.getParameterName(), csrf.getToken())
                .param("hoTen", "Old role")
                .param("tenDangNhap", "old_role")
                .param("matKhau", "StrongPass@2026")
                .param("vaiTro", "NHAN_VIEN")).andReturn();
        assertTrue(accounts.findByTenDangNhap("old_role").isEmpty());
    }

    @Test
    void categoryCreateEditDeleteAndEscapingWorkThroughHttp() throws Exception {
        var result = submit("/loai-mon/them", "tenLoai", "  <b>Hải sản</b>  ", "moTa", "Mô tả", "trangThai", "HOAT_DONG");
        assertEquals(302, result.getResponse().getStatus());
        LoaiMon entity = categoryRepository.findAll().getFirst();
        assertEquals("<b>Hải sản</b>", entity.getTenLoai());
        String html = page("/loai-mon/sua/" + entity.getMaLoai());
        assertTrue(html.contains("&lt;b&gt;Hải sản&lt;/b&gt;"));
        assertTrue(html.contains("name=\"_csrf\""));
        assertFalse(html.contains("chưa hỗ trợ lưu"));
        assertEquals(302, submit("/loai-mon/sua/" + entity.getMaLoai(), "tenLoai", "Cá", "trangThai", "TAM_DUNG").getResponse().getStatus());
        assertEquals("Cá", categories.getById(entity.getMaLoai()).getTenLoai());
        assertEquals(302, submit("/loai-mon/xoa/" + entity.getMaLoai()).getResponse().getStatus());
        assertFalse(categoryRepository.existsById(entity.getMaLoai()));
    }

    @Test
    void dishCreateEditDeleteAndFormPrefillWork() throws Exception {
        var category = category();
        assertEquals(302, submit("/mon-an/them", "maLoai", category.getMaLoai().toString(),
                "tenMon", "Tôm hấp", "donVi", "Kg", "donGia", "125000.50", "trangThai", "DANG_PHUC_VU",
                "hinhAnh", "https://example.com/tom.jpg", "moTa", "Hấp sả").getResponse().getStatus());
        var dish = dishRepository.findAll().getFirst();
        assertEquals(new BigDecimal("125000.50"), dish.getDonGia());
        String html = page("/mon-an/sua/" + dish.getMaMon());
        assertTrue(html.contains("Tôm hấp"));
        assertTrue(html.contains("125000.50"));
        assertTrue(html.contains("selected=\"selected\""));
        var otherCategory = category();
        assertEquals(302, submit("/mon-an/sua/" + dish.getMaMon(), "maLoai", otherCategory.getMaLoai().toString(),
                "tenMon", "Tôm nướng", "donVi", "Đĩa", "donGia", "99000", "trangThai", "TAM_HET",
                "maMon", "999999").getResponse().getStatus());
        var saved = dishes.getById(dish.getMaMon());
        assertEquals("Tôm nướng", saved.getTenMon());
        assertEquals(otherCategory.getMaLoai(), saved.getMaLoai());
        assertFalse(dishRepository.existsById(999999L));
        assertEquals(302, submit("/mon-an/xoa/" + dish.getMaMon()).getResponse().getStatus());
        assertEquals(0, dishRepository.count());
    }

    @Test
    void employeeCrudPreservesAllFieldsAndUsesRealId() throws Exception {
        assertEquals(302, submit("/nhan-vien/them", "hoTen", "Nguyễn An", "gioiTinh", "Nam", "sdt", "0901234567",
                "email", "an@example.com", "chucVu", "Đầu bếp", "caLamViec", "Ca sáng", "luong", "9000000.25",
                "ngayVaoLam", "2026-01-02", "trangThai", "DANG_LAM_VIEC").getResponse().getStatus());
        var employee = staffRepository.findAll().getFirst();
        String html = page("/nhan-vien/sua/" + employee.getMaNv());
        assertTrue(html.contains("2026-01-02"));
        assertTrue(html.contains("an@example.com"));
        assertEquals(302, submit("/nhan-vien/sua/" + employee.getMaNv(), "hoTen", "Nguyễn Bình", "gioiTinh", "Nữ",
                "sdt", "0907654321", "email", "binh@example.com", "chucVu", "Quản lý nhà hàng", "caLamViec", "Ca tối",
                "luong", "10000000", "ngayVaoLam", "2026-02-03", "trangThai", "DA_NGHI_VIEC").getResponse().getStatus());
        var updated = staff.getById(employee.getMaNv());
        assertEquals("Nguyễn Bình", updated.getHoTen());
        assertEquals("Nữ", updated.getGioiTinh());
        assertEquals(LocalDate.of(2026, 2, 3), updated.getNgayVaoLam());
        assertEquals("DA_NGHI_VIEC", updated.getTrangThai());
        assertEquals(302, submit("/nhan-vien/xoa/" + employee.getMaNv()).getResponse().getStatus());
        assertEquals(0, staffRepository.count());
    }

    @Test
    void invalidCategoryKeepsInputAndDoesNotSave() throws Exception {
        var result = submit("/loai-mon/them", "tenLoai", " ", "trangThai", "sai", "moTa", "Giữ lại nội dung");
        assertEquals(200, result.getResponse().getStatus());
        assertTrue(result.getResponse().getContentAsString().contains("Nhập tên loại món."));
        assertTrue(result.getResponse().getContentAsString().contains("Giữ lại nội dung"));
        assertEquals(0, categoryRepository.count());
    }

    @Test
    void invalidDishPricePrecisionAndImageSchemeDoNotSave() throws Exception {
        var category = category();
        for (String price : List.of("-1", "0.001", "10000000000", "khong-phai-so")) {
            var result = submit("/mon-an/them", "maLoai", category.getMaLoai().toString(), "tenMon", "Tôm",
                    "donVi", "Kg", "donGia", price, "trangThai", "DANG_PHUC_VU");
            assertEquals(200, result.getResponse().getStatus());
            assertTrue(result.getResponse().getContentAsString().contains("aria-invalid=\"true\""));
        }
        assertEquals(200, submit("/mon-an/them", "maLoai", category.getMaLoai().toString(), "tenMon", "Tôm",
                "donVi", "Kg", "donGia", "100", "trangThai", "DANG_PHUC_VU", "hinhAnh", "javascript:alert(1)").getResponse().getStatus());
        assertEquals(0, dishRepository.count());
    }

    @Test
    void deletedOrForgedCategoryIsReportedWithoutSavingDish() throws Exception {
        var result = submit("/mon-an/them", "maLoai", "999999", "tenMon", "Tôm", "donVi", "Kg",
                "donGia", "100", "trangThai", "DANG_PHUC_VU");
        assertEquals(200, result.getResponse().getStatus());
        assertTrue(result.getResponse().getContentAsString().contains("không tồn tại"));
        assertEquals(0, dishRepository.count());
    }

    @Test
    void invalidEmployeeUpdateLeavesDatabaseUnchanged() throws Exception {
        var employee = employee();
        var result = submit("/nhan-vien/sua/" + employee.getMaNv(), "hoTen", "Tên mới", "email", "email-sai",
                "chucVu", "Thu ngân", "luong", "-10", "ngayVaoLam", "2026-02-31", "trangThai", "DANG_LAM_VIEC");
        assertEquals(200, result.getResponse().getStatus());
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains("Email không hợp lệ."));
        assertTrue(html.contains("Lương không được âm."));
        assertTrue(html.contains("Ngày vào làm không hợp lệ."));
        assertEquals("Nhân viên", staff.getById(employee.getMaNv()).getHoTen());
    }

    @Test
    void cannotDeleteCategoryWithDishes() throws Exception {
        var dish = dish();
        var result = submit("/loai-mon/xoa/" + dish.getMaLoai());
        assertEquals(302, result.getResponse().getStatus());
        assertTrue(result.getFlashMap().get("errorMessage").toString().contains("đang có món"));
        assertTrue(categoryRepository.existsById(dish.getMaLoai()));
    }

    @Test
    void cannotDeleteDishReferencedByAnyInvoice() throws Exception {
        var dish = dish();
        var employee = employee();
        BanAn table = tables.saveAndFlush(new BanAn(null, "Bàn T1", 4, "Tầng 1", "TRONG"));
        HoaDon invoice = new HoaDon();
        invoice.setMaBan(table.getMaBan());
        invoice.setMaNv(employee.getMaNv());
        invoice.setTrangThai("CHUA_THANH_TOAN");
        invoices.saveAndFlush(invoice);
        CTHoaDon detail = new CTHoaDon();
        detail.setId(new CTHoaDon.CTHoaDonId(invoice.getMaHd(), dish.getMaMon()));
        detail.setSoLuong(BigDecimal.ONE);
        detail.setDonGia(dish.getDonGia());
        detail.setThanhTien(dish.getDonGia());
        details.saveAndFlush(detail);
        var result = submit("/mon-an/xoa/" + dish.getMaMon());
        assertTrue(result.getFlashMap().containsKey("errorMessage"));
        assertTrue(dishRepository.existsById(dish.getMaMon()));
        assertEquals(1, details.count());
    }

    @Test
    void cannotDeleteEmployeeWithInvoiceOrReceipt() throws Exception {
        var employee = employee();
        BanAn table = tables.saveAndFlush(new BanAn(null, "Bàn T2", 4, "Tầng 1", "TRONG"));
        HoaDon invoice = new HoaDon();
        invoice.setMaBan(table.getMaBan());
        invoice.setMaNv(employee.getMaNv());
        invoices.saveAndFlush(invoice);
        assertTrue(submit("/nhan-vien/xoa/" + employee.getMaNv()).getFlashMap().containsKey("errorMessage"));
        invoices.deleteAll();
        var supplier = new NhaCungCap();
        supplier.setTenNcc("Nhà cung cấp");
        suppliers.saveAndFlush(supplier);
        var receipt = new PhieuNhap();
        receipt.setNhaCungCap(supplier);
        receipt.setMaNv(employee.getMaNv());
        receipt.setNgayNhap(LocalDate.of(2026, 1, 1));
        receipts.saveAndFlush(receipt);
        assertTrue(submit("/nhan-vien/xoa/" + employee.getMaNv()).getFlashMap().containsKey("errorMessage"));
        assertTrue(staffRepository.existsById(employee.getMaNv()));
    }

    @Test
    void missingRecordsReturn404AndUpdatesDoNotInsert() throws Exception {
        for (String path : List.of("/mon-an", "/loai-mon", "/nhan-vien")) {
            assertEquals(404, mvc.perform(get(path + "/sua/999999").session(session)).andReturn().getResponse().getStatus());
            assertTrue(submit(path + "/xoa/999999").getFlashMap().containsKey("errorMessage"));
        }
        assertEquals(200, submit("/loai-mon/sua/999999", "tenLoai", "Không được thêm mới", "trangThai", "HOAT_DONG").getResponse().getStatus());
        assertEquals(0, categoryRepository.count());
    }

    @Test
    void serviceValidatesCallsFromOutsideController() {
        MonAnForm form = new MonAnForm();
        form.setTenMon(" ");
        assertThrows(ConstraintViolationException.class, () -> dishes.save(null, form));
        assertEquals(0, dishRepository.count());
    }

    @Test
    void loginAndCsrfRemainRequiredAndGetCannotDelete() throws Exception {
        assertEquals(302, mvc.perform(get("/mon-an")).andReturn().getResponse().getStatus());
        assertEquals(403, mvc.perform(post("/loai-mon/them").session(session)
                .param("tenLoai", "Không có CSRF").param("trangThai", "HOAT_DONG")).andReturn().getResponse().getStatus());
        var category = category();
        assertEquals(405, mvc.perform(get("/loai-mon/xoa/" + category.getMaLoai()).session(session)).andReturn().getResponse().getStatus());
        assertTrue(categoryRepository.existsById(category.getMaLoai()));
    }

    @Test
    void loginPageDirectsUsersToAdministratorWithoutRegistration() throws Exception {
        var result = mvc.perform(get("/login").param("registered", "true")).andReturn();
        assertEquals(200, result.getResponse().getStatus());
        String html = result.getResponse().getContentAsString();
        assertTrue(html.contains("tài khoản do quản trị viên cấp"));
        assertTrue(html.contains("liên hệ quản trị viên"));
        assertFalse(html.contains("/register"));
        assertFalse(html.contains("Đăng ký"));
        assertTrue(html.contains("name=\"_csrf\""));
        assertEquals("/", mvc.perform(get("/login").session(session)).andReturn().getResponse().getRedirectedUrl());
    }

    @Test
    void registrationIsUnavailableForAnonymousAndAuthenticatedUsers() throws Exception {
        var loginPage = mvc.perform(get("/login")).andReturn();
        var anonymousSession = (MockHttpSession) loginPage.getRequest().getSession();
        var token = (CsrfToken) loginPage.getRequest().getAttribute(CsrfToken.class.getName());
        var anonymousGet = mvc.perform(get("/register").session(anonymousSession)).andReturn();
        assertEquals(302, anonymousGet.getResponse().getStatus());
        assertTrue(anonymousGet.getResponse().getRedirectedUrl().endsWith("/login"));
        var anonymousPost = mvc.perform(post("/register").session(anonymousSession)
                .param(token.getParameterName(), token.getToken()).param("hoTen", "Người dùng")
                .param("tenDangNhap", "nguoidung").param("matKhau", "matkhau123")
                .param("xacNhanMatKhau", "matkhau123")).andReturn();
        assertEquals(302, anonymousPost.getResponse().getStatus());
        assertTrue(anonymousPost.getResponse().getRedirectedUrl().endsWith("/login"));
        assertEquals(404, mvc.perform(get("/register").session(session)).andReturn().getResponse().getStatus());
        assertEquals(404, submit("/register", "hoTen", "Người dùng", "tenDangNhap", "nguoidung",
                "matKhau", "matkhau123", "xacNhanMatKhau", "matkhau123").getResponse().getStatus());
        assertEquals(0, accounts.count());
    }

    @Test
    void provisionedAccountCanLoginWithBcryptAndSession() throws Exception {
        var account = new TaiKhoan();
        account.setHoTen("Người dùng");
        account.setTenDangNhap("nguoidung");
        account.setMatKhau(passwordEncoder.encode("matkhau123"));
        accounts.saveAndFlush(account);

        var loginPage = mvc.perform(get("/login")).andReturn();
        var anonymousSession = (MockHttpSession) loginPage.getRequest().getSession();
        var token = (CsrfToken) loginPage.getRequest().getAttribute(CsrfToken.class.getName());
        var failedLogin = mvc.perform(post("/login").session(anonymousSession)
                .param(token.getParameterName(), token.getToken()).param("tenDangNhap", "nguoidung")
                .param("matKhau", "saimatkhau")).andReturn();
        assertEquals("/login?error", failedLogin.getResponse().getRedirectedUrl());
        assertNull(anonymousSession.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));

        var login = mvc.perform(post("/login").session(anonymousSession)
                .param(token.getParameterName(), token.getToken()).param("tenDangNhap", " NguoiDung ")
                .param("matKhau", "matkhau123")).andReturn();
        assertEquals(302, login.getResponse().getStatus());
        assertEquals("/", login.getResponse().getRedirectedUrl());
        assertNotNull(anonymousSession.getAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY));
        assertEquals(200, mvc.perform(get("/nhan-vien").session(anonymousSession)).andReturn().getResponse().getStatus());
    }

    @Test
    void accountLinksToEmployeePreventsEmployeeDeleteAndBlocksLoginWhenLocked() throws Exception {
        var emp = employee();
        var created = submit("/tai-khoan", "hoTen", "Nhân viên liên kết", "tenDangNhap", "nv_link",
                "matKhau", "StrongPass@2026", "vaiTro", "THU_NGAN", "maNv", emp.getMaNv().toString());
        assertEquals(302, created.getResponse().getStatus());
        TaiKhoan acc = accounts.findByTenDangNhap("nv_link").orElseThrow();
        assertEquals(emp.getMaNv(), acc.getMaNv());
        assertEquals("HOAT_DONG", acc.getTrangThai());

        assertTrue(submit("/nhan-vien/xoa/" + emp.getMaNv()).getFlashMap().containsKey("errorMessage"));
        assertTrue(staffRepository.existsById(emp.getMaNv()));

        assertEquals(302, submit("/tai-khoan/" + acc.getMaTk() + "/trang-thai", "trangThai", "KHOA").getResponse().getStatus());
        assertEquals("KHOA", accounts.findById(acc.getMaTk()).orElseThrow().getTrangThai());

        var loginPage = mvc.perform(get("/login")).andReturn();
        var anonSession = (MockHttpSession) loginPage.getRequest().getSession();
        var token = (CsrfToken) loginPage.getRequest().getAttribute(CsrfToken.class.getName());
        var lockedLogin = mvc.perform(post("/login").session(anonSession)
                .param(token.getParameterName(), token.getToken())
                .param("tenDangNhap", "nv_link")
                .param("matKhau", "StrongPass@2026")).andReturn();
        assertEquals("/login?error", lockedLogin.getResponse().getRedirectedUrl());
    }

    private LoaiMon category() {
        LoaiMonForm form = new LoaiMonForm();
        form.setTenLoai("Hải sản");
        return categories.save(null, form);
    }
    private MonAn dish() {
        MonAnForm form = new MonAnForm();
        form.setMaLoai(category().getMaLoai());
        form.setTenMon("Tôm hấp");
        form.setDonVi("Kg");
        form.setDonGia(new BigDecimal("100000"));
        return dishes.save(null, form);
    }
    private NhanVien employee() {
        NhanVienForm form = new NhanVienForm();
        form.setHoTen("Nhân viên");
        form.setChucVu("Thu ngân");
        return staff.save(null, form);
    }
    private String page(String path) throws Exception {
        var result = mvc.perform(get(path).session(session)).andReturn();
        assertEquals(200, result.getResponse().getStatus());
        return result.getResponse().getContentAsString();
    }
    private MvcResult submit(String path, String... fields) throws Exception {
        MockHttpServletRequestBuilder request = post(path).session(session)
                .param(csrf.getParameterName(), csrf.getToken());
        for (int index = 0; index < fields.length; index += 2) request.param(fields[index], fields[index + 1]);
        return mvc.perform(request).andReturn();
    }
}
