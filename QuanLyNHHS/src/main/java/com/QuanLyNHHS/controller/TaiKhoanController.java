package com.QuanLyNHHS.controller;

import com.QuanLyNHHS.model.NhanVien;
import com.QuanLyNHHS.repository.NhanVienRepository;
import com.QuanLyNHHS.service.TaiKhoanService;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/tai-khoan")
public class TaiKhoanController {
    private final TaiKhoanService taiKhoanService;
    private final NhanVienRepository nhanVienRepository;

    public TaiKhoanController(TaiKhoanService taiKhoanService, NhanVienRepository nhanVienRepository) {
        this.taiKhoanService = taiKhoanService;
        this.nhanVienRepository = nhanVienRepository;
    }

    @GetMapping
    public String danhSach(Model model) {
        var nhanViens = nhanVienRepository.findAll();
        Map<Long, String> tenNhanVienTheoMa = nhanViens.stream()
                .collect(Collectors.toMap(NhanVien::getMaNv, NhanVien::getHoTen, (a, b) -> a));
        model.addAttribute("danhSachTaiKhoan", taiKhoanService.layDanhSach());
        model.addAttribute("danhSachNhanVien", nhanViens);
        model.addAttribute("tenNhanVienTheoMa", tenNhanVienTheoMa);
        return "taikhoan/index";
    }

    @PostMapping
    public String taoTaiKhoan(@RequestParam String hoTen,
            @RequestParam String tenDangNhap,
            @RequestParam String matKhau,
            @RequestParam String vaiTro,
            @RequestParam(required = false) Long maNv,
            RedirectAttributes redirectAttributes) {
        try {
            taiKhoanService.taoTaiKhoan(hoTen, tenDangNhap, matKhau, vaiTro, maNv);
            redirectAttributes.addFlashAttribute("thongBao",
                    "Đã tạo tài khoản " + tenDangNhap.strip().toLowerCase(java.util.Locale.ROOT) + ".");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/tai-khoan";
    }

    @PostMapping("/{maTk}/trang-thai")
    public String capNhatTrangThai(@PathVariable Long maTk,
            @RequestParam String trangThai,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {
        try {
            String currentUser = authentication == null ? null : authentication.getName();
            taiKhoanService.capNhatTrangThai(maTk, trangThai, currentUser);
            redirectAttributes.addFlashAttribute("thongBao", "Đã cập nhật trạng thái tài khoản.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/tai-khoan";
    }
}
