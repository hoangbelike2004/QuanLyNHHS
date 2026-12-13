package com.QuanLyNHHS.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.QuanLyNHHS.model.DatBan;
import com.QuanLyNHHS.service.BanAnService;
import com.QuanLyNHHS.service.DatBanService;
import com.QuanLyNHHS.service.KhachHangService;

/**
 * Nhận yêu cầu HTTP của module đặt bàn theo khung giờ, ủy quyền cho DatBanService xử lý giao dịch.
 */
@Controller
@RequestMapping("/dat-ban")
public class DatBanController {

    @Autowired private DatBanService datBanService;
    @Autowired private KhachHangService khachHangService;
    @Autowired private BanAnService banAnService;

    @GetMapping
    public String list(@RequestParam(required = false) String trangThai, Model model) {
        if (trangThai != null && !trangThai.trim().isEmpty()) {
            model.addAttribute("danhSachDatBan", datBanService.findByTrangThai(trangThai));
            model.addAttribute("trangThaiFilter", trangThai);
        } else {
            model.addAttribute("danhSachDatBan", datBanService.findAll());
        }
        model.addAttribute("pageTitle", "Quản lý Đặt bàn");
        return "dat-ban/list";
    }

    @GetMapping("/them")
    public String showAddForm(Model model) {
        DatBan datBan = new DatBan();
        LocalDateTime macDinhBatDau = LocalDate.now().atTime(18, 0);
        datBan.setThoiGianBatDau(macDinhBatDau);
        datBan.setThoiGianKetThuc(macDinhBatDau.plusHours(2));
        model.addAttribute("datBan", datBan);
        model.addAttribute("danhSachKhachHang", khachHangService.findAll());
        model.addAttribute("danhSachBan", banAnService.findAll());
        model.addAttribute("pageTitle", "Đặt bàn mới");
        model.addAttribute("isEdit", false);
        return "dat-ban/form";
    }

    @PostMapping("/them")
    public String processAdd(@RequestParam Long maKh,
                             @RequestParam Long maBan,
                             @RequestParam(required = false) String ngayDat,
                             @RequestParam(required = false) String thoiGianBatDau,
                             @RequestParam(required = false) String thoiGianKetThuc,
                             @RequestParam Integer soNguoi,
                             @RequestParam(required = false) String tienCoc,
                             RedirectAttributes ra) {
        try {
            LocalDateTime batDau = parseBatDau(thoiGianBatDau, ngayDat);
            LocalDateTime ketThuc = parseKetThuc(thoiGianKetThuc, batDau);
            BigDecimal coc = (tienCoc != null && !tienCoc.isBlank()) ? new BigDecimal(tienCoc.trim()) : null;

            DatBan saved = datBanService.taoDatBan(maKh, maBan, batDau, ketThuc, soNguoi, coc);
            String tenBan = saved.getBanAn() != null ? saved.getBanAn().getTenBan() : ("#" + maBan);
            ra.addFlashAttribute("successMessage", "Đặt bàn thành công cho \"" + tenBan + "\"!");
            return "redirect:/dat-ban";
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/dat-ban/them";
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Lỗi khi đặt bàn: " + e.getMessage());
            return "redirect:/dat-ban/them";
        }
    }

    @GetMapping("/sua/{maDat}")
    public String showEditForm(@PathVariable Long maDat, Model model, RedirectAttributes ra) {
        Optional<DatBan> opt = datBanService.findById(maDat);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("errorMessage", "Không tìm thấy đặt bàn!");
            return "redirect:/dat-ban";
        }
        model.addAttribute("datBan", opt.get());
        model.addAttribute("danhSachKhachHang", khachHangService.findAll());
        model.addAttribute("danhSachBan", banAnService.findAll());
        model.addAttribute("pageTitle", "Sửa Đặt bàn");
        model.addAttribute("isEdit", true);
        return "dat-ban/form";
    }

    @PostMapping("/sua/{maDat}")
    public String processEdit(@PathVariable Long maDat,
                              @RequestParam Long maKh,
                              @RequestParam Long maBan,
                              @RequestParam(required = false) String ngayDat,
                              @RequestParam(required = false) String thoiGianBatDau,
                              @RequestParam(required = false) String thoiGianKetThuc,
                              @RequestParam Integer soNguoi,
                              @RequestParam(required = false) String tienCoc,
                              @RequestParam(required = false) String trangThai,
                              RedirectAttributes ra) {
        try {
            LocalDateTime batDau = parseBatDau(thoiGianBatDau, ngayDat);
            LocalDateTime ketThuc = parseKetThuc(thoiGianKetThuc, batDau);
            BigDecimal coc = (tienCoc != null && !tienCoc.isBlank()) ? new BigDecimal(tienCoc.trim()) : null;

            datBanService.capNhatDatBan(maDat, maKh, maBan, batDau, ketThuc, soNguoi, coc, trangThai);
            ra.addFlashAttribute("successMessage", "Cập nhật đặt bàn thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Lỗi khi cập nhật: " + e.getMessage());
        }
        return "redirect:/dat-ban";
    }

    @PostMapping("/xac-nhan/{maDat}")
    public String xacNhan(@PathVariable Long maDat, RedirectAttributes ra) {
        try {
            datBanService.xacNhan(maDat);
            ra.addFlashAttribute("successMessage", "Xác nhận đặt bàn thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/dat-ban";
    }

    @PostMapping("/huy/{maDat}")
    public String huy(@PathVariable Long maDat, RedirectAttributes ra) {
        try {
            datBanService.huyDatBan(maDat);
            ra.addFlashAttribute("successMessage", "Đã hủy đặt bàn thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/dat-ban";
    }

    @PostMapping("/hoan-thanh/{maDat}")
    public String hoanThanh(@PathVariable Long maDat, RedirectAttributes ra) {
        try {
            datBanService.hoanThanh(maDat);
            ra.addFlashAttribute("successMessage", "Đánh dấu hoàn thành thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Lỗi: " + e.getMessage());
        }
        return "redirect:/dat-ban";
    }

    @PostMapping("/xoa/{maDat}")
    public String delete(@PathVariable Long maDat, RedirectAttributes ra) {
        try {
            datBanService.delete(maDat);
            ra.addFlashAttribute("successMessage", "Đã xóa đặt bàn thành công!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMessage", "Không thể xóa đặt bàn: " + e.getMessage());
        }
        return "redirect:/dat-ban";
    }

    private static LocalDateTime parseBatDau(String thoiGianBatDau, String ngayDat) {
        if (thoiGianBatDau != null && !thoiGianBatDau.isBlank()) {
            return LocalDateTime.parse(thoiGianBatDau.trim());
        }
        LocalDate date = (ngayDat != null && !ngayDat.isBlank()) ? LocalDate.parse(ngayDat.trim()) : LocalDate.now();
        return date.atTime(18, 0);
    }

    private static LocalDateTime parseKetThuc(String thoiGianKetThuc, LocalDateTime batDau) {
        if (thoiGianKetThuc != null && !thoiGianKetThuc.isBlank()) {
            return LocalDateTime.parse(thoiGianKetThuc.trim());
        }
        return batDau.plusHours(2);
    }
}
