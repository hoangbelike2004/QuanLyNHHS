package com.QuanLyNHHS.controller;

import com.QuanLyNHHS.model.DinhLuongMon;
import com.QuanLyNHHS.model.MonAn;
import com.QuanLyNHHS.repository.MonAnRepository;
import com.QuanLyNHHS.service.DinhLuongMonService;
import com.QuanLyNHHS.service.NguyenLieuService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dinh-luong")
public class DinhLuongController {

    private final DinhLuongMonService dinhLuongMonService;
    private final MonAnRepository monAnRepository;
    private final NguyenLieuService nguyenLieuService;

    public DinhLuongController(
            DinhLuongMonService dinhLuongMonService,
            MonAnRepository monAnRepository,
            NguyenLieuService nguyenLieuService) {
        this.dinhLuongMonService = dinhLuongMonService;
        this.monAnRepository = monAnRepository;
        this.nguyenLieuService = nguyenLieuService;
    }

    @GetMapping
    public String danhSach(Model model) {
        List<MonAn> danhSachMon = monAnRepository.findAll(Sort.by("tenMon", "maMon"));
        Map<Long, List<DinhLuongMon>> dinhLuongTheoMon = dinhLuongMonService.nhomTheoMon();
        model.addAttribute("danhSachMon", danhSachMon);
        model.addAttribute("dinhLuongTheoMon", dinhLuongTheoMon);
        return "dinhluong/list";
    }

    @GetMapping("/{maMon}")
    public String formSua(@PathVariable Long maMon, Model model, RedirectAttributes redirectAttributes) {
        MonAn monAn = monAnRepository.findById(maMon).orElse(null);
        if (monAn == null) {
            redirectAttributes.addFlashAttribute("error", "Không tìm thấy món ăn.");
            return "redirect:/dinh-luong";
        }
        model.addAttribute("monAn", monAn);
        model.addAttribute("danhSachDinhLuong", dinhLuongMonService.layTheoMon(maMon));
        model.addAttribute("danhSachNguyenLieu", nguyenLieuService.findAll());
        return "dinhluong/form";
    }

    @PostMapping("/{maMon}")
    public String luu(
            @PathVariable Long maMon,
            @RequestParam(required = false) List<Long> maNl,
            @RequestParam(required = false) List<BigDecimal> dinhMuc,
            RedirectAttributes redirectAttributes) {
        try {
            dinhLuongMonService.luuDinhLuong(maMon, maNl, dinhMuc);
            redirectAttributes.addFlashAttribute("success", "Đã lưu định lượng nguyên liệu cho món ăn.");
            return "redirect:/dinh-luong";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/dinh-luong/" + maMon;
        }
    }
}
