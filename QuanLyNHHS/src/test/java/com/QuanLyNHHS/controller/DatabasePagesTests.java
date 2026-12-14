package com.QuanLyNHHS.controller;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.QuanLyNHHS.model.LoaiMon;
import com.QuanLyNHHS.model.MonAn;
import com.QuanLyNHHS.model.NhanVien;
import com.QuanLyNHHS.service.MonAnService;
import com.QuanLyNHHS.service.LoaiMonService;
import com.QuanLyNHHS.service.NhanVienService;
import com.QuanLyNHHS.repository.CTHoaDonRepository;
import com.QuanLyNHHS.repository.LoaiMonRepository;
import com.QuanLyNHHS.repository.MonAnRepository;
import com.QuanLyNHHS.repository.NhanVienRepository;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templateresolver.ClassLoaderTemplateResolver;

class DatabasePagesTests {
    @Test
    void emptyTablesRenderEmptyMessagesWithoutSampleData() throws Exception {
        var staff = repository(NhanVienRepository.class, Map.of("findAll", List.of()));
        var dishes = repository(MonAnRepository.class,
                Map.of("findAll", List.of(), "demMonTheoLoai", List.of()));
        var categories = repository(LoaiMonRepository.class, Map.of("findAll", List.of()));
        var details = repository(CTHoaDonRepository.class, Map.of("tongSoLuongDaBanTheoMon", List.of()));
        MockMvc mvc = pages(new NhanVienController(new NhanVienService(staff, null, null)),
                new MonAnController(new MonAnService(dishes, categories, details), new LoaiMonService(categories, dishes)),
                new LoaiMonController(new LoaiMonService(categories, dishes)));

        String staffHtml = render(mvc, "/nhan-vien");
        String dishHtml = render(mvc, "/mon-an");
        String categoryHtml = render(mvc, "/loai-mon");
        assertTrue(staffHtml.contains("Chưa có nhân viên."));
        assertTrue(dishHtml.contains("Chưa có món ăn."));
        assertTrue(categoryHtml.contains("Chưa có loại món."));
        assertFalse(staffHtml.contains("Nguyễn Cao Hoàng"));
        assertFalse(dishHtml.contains("Tôm Hùm Alaska"));
        assertFalse(categoryHtml.contains("Tôm &amp; Cua ghẹ"));
    }

    @Test
    void existingStaffWithNullableColumnsRendersWithoutInventedValues() throws Exception {
        NhanVien employee = new NhanVien(91L, "Nhân viên từ Oracle", null, "0909000001", null, null, null);
        var staff = repository(NhanVienRepository.class, Map.of("findAll", List.of(employee)));
        String html = render(pages(new NhanVienController(new NhanVienService(staff, null, null))), "/nhan-vien");

        assertTrue(html.contains("Nhân viên từ Oracle"));
        assertTrue(html.contains("NV91"));
        assertTrue(html.contains("Chưa cập nhật"));
        assertFalse(html.contains("Chưa có nhân viên."));
        assertFalse(html.contains("hoang.nguyen@nhhs.vn"));
    }

    @Test
    void categoriesDisplayDatabaseCountsIncludingZeroForAnEmptyCategory() throws Exception {
        LoaiMon first = new LoaiMon(21L, "Loại có món", null, "HOAT_DONG");
        LoaiMon second = new LoaiMon(22L, "Loại chưa có món", null, "TAM_DUNG");
        var categories = repository(LoaiMonRepository.class, Map.of("findAll", List.of(first, second)));
        var dishes = repository(MonAnRepository.class,
                Map.of("demMonTheoLoai", List.<Object[]>of(new Object[]{21L, 3L})));
        String html = render(pages(new LoaiMonController(new LoaiMonService(categories, dishes))), "/loai-mon");

        assertTrue(html.contains("3 món"));
        assertTrue(html.contains("0 món"));
        assertTrue(html.contains("Loại chưa có món"));
        assertFalse(html.contains("Chưa có loại món."));
    }

    @Test
    void dishesRenderDatabaseValuesAndFractionalSoldQuantityWithoutSampleImages() throws Exception {
        LoaiMon category = new LoaiMon(21L, "Hải sản từ Oracle", null, "HOAT_DONG");
        MonAn first = new MonAn(81L, category, "Món đã bán", "Kg", new BigDecimal("120000"), "DANG_PHUC_VU");
        MonAn second = new MonAn(82L, category, "Món chưa bán", "Đĩa", new BigDecimal("80000"), "TAM_HET");
        var dishes = repository(MonAnRepository.class, Map.of("findAll", List.of(first, second)));
        var categories = repository(LoaiMonRepository.class, Map.of("findAll", List.of(category)));
        var details = repository(CTHoaDonRepository.class, Map.of("tongSoLuongDaBanTheoMon",
                List.<Object[]>of(new Object[]{81L, new BigDecimal("1.50")})));
        String html = render(pages(new MonAnController(new MonAnService(dishes, categories, details),
                new LoaiMonService(categories, dishes))), "/mon-an");

        assertTrue(html.contains("Món đã bán"));
        assertTrue(html.contains("Món chưa bán"));
        assertTrue(html.contains(">1.50</td>"));
        assertTrue(html.contains(">0</td>"));
        assertFalse(html.contains("images.unsplash.com"));
        assertFalse(html.contains("Chưa có món ăn."));
    }

    private MockMvc pages(Object... controllers) {
        ClassLoaderTemplateResolver resolver = new ClassLoaderTemplateResolver();
        resolver.setPrefix("templates/");
        resolver.setSuffix(".html");
        resolver.setCharacterEncoding("UTF-8");
        resolver.setTemplateMode("HTML");
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.setTemplateResolver(resolver);
        ThymeleafViewResolver views = new ThymeleafViewResolver();
        views.setTemplateEngine(engine);
        views.setCharacterEncoding("UTF-8");
        return MockMvcBuilders.standaloneSetup(controllers).setViewResolvers(views).build();
    }

    private String render(MockMvc mvc, String path) throws Exception {
        var response = mvc.perform(MockMvcRequestBuilders.get(path)).andReturn().getResponse();
        assertTrue(response.getStatus() == 200, "Page must render successfully: " + path);
        return response.getContentAsString();
    }

    private <T> T repository(Class<T> type, Map<String, Object> responses) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type},
                (proxy,  method,  args) -> {
                    if (responses.containsKey(method.getName())) return responses.get(method.getName());
                    throw new UnsupportedOperationException(method.getName());
                }));
    }
}
