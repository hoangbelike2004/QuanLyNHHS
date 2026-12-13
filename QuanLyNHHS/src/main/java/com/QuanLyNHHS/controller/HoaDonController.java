package com.QuanLyNHHS.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.QuanLyNHHS.model.DatBan;
import com.QuanLyNHHS.model.HoaDon;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.repository.BanAnRepository;
import com.QuanLyNHHS.repository.MonAnRepository;
import com.QuanLyNHHS.repository.NhanVienRepository;
import com.QuanLyNHHS.service.DatBanService;
import com.QuanLyNHHS.service.HoaDonService;
import com.QuanLyNHHS.service.TaiKhoanService;

@Controller
@RequestMapping("/hoa-don")
public class HoaDonController {

    private final HoaDonService hoaDonService;
    private final DatBanService datBanService;
    private final MonAnRepository monAnRepository;
    private final BanAnRepository banAnRepository;
    private final NhanVienRepository nhanVienRepository;

    public HoaDonController(
            HoaDonService hoaDonService,
            DatBanService datBanService,
            MonAnRepository monAnRepository,
            BanAnRepository banAnRepository,
            NhanVienRepository nhanVienRepository) {
        this.hoaDonService = hoaDonService;
        this.datBanService = datBanService;
        this.monAnRepository = monAnRepository;
        this.banAnRepository = banAnRepository;
        this.nhanVienRepository = nhanVienRepository;
    }

    @GetMapping
    public String danhSach(@RequestParam(required = false) String trangThai, Model model) {
        if (trangThai == null || trangThai.isBlank()) {
            model.addAttribute("danhSachHoaDon", hoaDonService.layTatCaHoaDon());
        } else {
            model.addAttribute("danhSachHoaDon", hoaDonService.timTheoTrangThai(trangThai));
        }
        model.addAttribute("trangThai", trangThai);
        return "hoadon/danhsach";
    }

    @GetMapping("/chi-tiet/{maHd}")
    public String chiTiet(@PathVariable Long maHd, Model model) {
        HoaDon hoaDon = hoaDonService.timTheoMa(maHd);
        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("danhSachChiTiet", hoaDonService.layChiTietHoaDon(maHd));
        if (TrangThai.HD_DA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
            model.addAttribute("danhSachXuatKho", hoaDonService.layLichSuXuatKho(maHd));
        } else {
            model.addAttribute("duKienXuatKho", hoaDonService.duKienXuatKho(maHd));
        }
        return "hoadon/chi-tiet";
    }

    @GetMapping("/them")
    public String hienThiFormThem(
            @RequestParam(required = false) Long maDat,
            Authentication authentication,
            Model model) {

        HoaDon hoaDon = new HoaDon();
        if (authentication != null && authentication.getPrincipal() instanceof TaiKhoanService.NguoiDung user
                && user.getMaNv() != null) {
            hoaDon.setMaNv(user.getMaNv());
        }
        if (maDat != null) {
            datBanService.findById(maDat).ifPresent(db -> {
                if (TrangThai.DAT_BAN_DANG_HIEU_LUC.contains(db.getTrangThai())) {
                    hoaDon.setMaDat(db.getMaDat());
                    if (db.getBanAn() != null) hoaDon.setMaBan(db.getBanAn().getMaBan());
                    if (db.getKhachHang() != null) hoaDon.setMaKh(db.getKhachHang().getMaKh());
                    if (db.getTienCoc() != null) hoaDon.setTienCocTru(db.getTienCoc());
                }
            });
        }

        model.addAttribute("hoaDon", hoaDon);
        model.addAttribute("danhSachMonAn", monAnRepository.findAll(Sort.by("tenMon").ascending()));
        model.addAttribute("danhSachBan", banAnRepository.findByTrangThaiIn(List.of(TrangThai.BAN_TRONG, TrangThai.BAN_DA_DAT)));
        model.addAttribute("danhSachDatBan", datBanService.findDatBanCoTheMoHoaDon());
        model.addAttribute("danhSachNhanVien", nhanVienRepository.findAll());
        return "hoadon/form";
    }

    @PostMapping("/them")
    public String taoHoaDon(
            @ModelAttribute("hoaDon") HoaDon hoaDon,
            @RequestParam(required = false) List<Long> maMon,
            @RequestParam(required = false) List<BigDecimal> soLuong,
            RedirectAttributes redirectAttributes) {
        try {
            HoaDon hoaDonMoi = hoaDonService.taoHoaDon(hoaDon, maMon, soLuong);
            redirectAttributes.addFlashAttribute("thongBao", "Tạo hóa đơn thành công: #" + hoaDonMoi.getMaHd());
            return "redirect:/hoa-don/chi-tiet/" + hoaDonMoi.getMaHd();
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
            return hoaDon.getMaDat() != null
                    ? "redirect:/hoa-don/them?maDat=" + hoaDon.getMaDat()
                    : "redirect:/hoa-don/them";
        }
    }

    @GetMapping("/sua/{maHd}")
    public String hienThiFormSua(@PathVariable Long maHd, Model model, RedirectAttributes redirectAttributes) {
        try {
            HoaDon hoaDon = hoaDonService.timTheoMa(maHd);
            if (TrangThai.HD_DA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
                redirectAttributes.addFlashAttribute("loi", "Không thể sửa hóa đơn đã thanh toán.");
                return "redirect:/hoa-don";
            }
            model.addAttribute("hoaDon", hoaDon);
            model.addAttribute("danhSachMonAn", monAnRepository.findAll(Sort.by("tenMon").ascending()));
            model.addAttribute("danhSachChiTiet", hoaDonService.layChiTietHoaDon(maHd));
            return "hoadon/form-sua";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
            return "redirect:/hoa-don";
        }
    }

    @PostMapping("/sua/{maHd}")
    public String capNhatHoaDon(
            @PathVariable Long maHd,
            @ModelAttribute("hoaDon") HoaDon hoaDon,
            @RequestParam(required = false) List<Long> maMon,
            @RequestParam(required = false) List<BigDecimal> soLuong,
            RedirectAttributes redirectAttributes) {
        try {
            hoaDon.setMaHd(maHd);
            hoaDonService.capNhatHoaDon(hoaDon, maMon, soLuong);
            redirectAttributes.addFlashAttribute("thongBao", "Cập nhật hóa đơn thành công.");
            return "redirect:/hoa-don/chi-tiet/" + maHd;
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
            return "redirect:/hoa-don/sua/" + maHd;
        }
    }

    @PostMapping("/xoa/{maHd}")
    public String xoaHoaDon(@PathVariable Long maHd, RedirectAttributes redirectAttributes) {
        try {
            hoaDonService.xoaHoaDon(maHd);
            redirectAttributes.addFlashAttribute("thongBao", "Xóa hóa đơn thành công.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/hoa-don";
    }

    @PostMapping("/thanh-toan/{maHd}")
    public String thanhToan(
            @PathVariable Long maHd,
            @RequestParam(required = false) String phuongThucTt,
            @RequestParam(required = false) Long phienBan,
            RedirectAttributes redirectAttributes) {
        try {
            hoaDonService.thanhToan(maHd, phuongThucTt, phienBan);
            boolean daXuatKho = !hoaDonService.layLichSuXuatKho(maHd).isEmpty();
            redirectAttributes.addFlashAttribute(
                    "thongBao",
                    daXuatKho ? "Thanh toán và tự động trừ kho thành công." : "Thanh toán thành công.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/hoa-don/chi-tiet/" + maHd;
    }

    @PostMapping("/xac-nhan-mon/{maHd}")
    public String xacNhanMon(@PathVariable Long maHd, RedirectAttributes redirectAttributes) {
        try {
            hoaDonService.xacNhanMon(maHd);
            redirectAttributes.addFlashAttribute("thongBao", "Đã xác nhận món ăn.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("loi", e.getMessage());
        }
        return "redirect:/hoa-don/chi-tiet/" + maHd;
    }
}
