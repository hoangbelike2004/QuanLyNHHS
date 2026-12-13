package com.QuanLyNHHS.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.QuanLyNHHS.model.BanAn;
import com.QuanLyNHHS.model.CTHoaDon;
import com.QuanLyNHHS.model.DatBan;
import com.QuanLyNHHS.model.HoaDon;
import com.QuanLyNHHS.model.MonAn;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.repository.BanAnRepository;
import com.QuanLyNHHS.repository.CTHoaDonRepository;
import com.QuanLyNHHS.repository.DatBanRepository;
import com.QuanLyNHHS.repository.HoaDonRepository;
import com.QuanLyNHHS.repository.KhachHangRepository;
import com.QuanLyNHHS.repository.MonAnRepository;
import com.QuanLyNHHS.repository.NhanVienRepository;

/**
 * Xử lý nghiệp vụ hóa đơn: liên kết đặt bàn & trừ cọc, giữ giá dòng cũ,
 * khóa bi quan + lạc quan (@Version) và ghi nhận thời điểm/phương thức thanh toán.
 */
@Service
public class HoaDonService {

    private final HoaDonRepository hoaDonRepository;
    private final CTHoaDonRepository ctHoaDonRepository;
    private final MonAnRepository monAnRepository;
    private final BanAnRepository banAnRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhachHangRepository khachHangRepository;
    private final DatBanRepository datBanRepository;
    private final EntityManager entityManager;

    public HoaDonService(
            HoaDonRepository hoaDonRepository,
            CTHoaDonRepository ctHoaDonRepository,
            MonAnRepository monAnRepository,
            BanAnRepository banAnRepository,
            NhanVienRepository nhanVienRepository,
            KhachHangRepository khachHangRepository,
            DatBanRepository datBanRepository,
            EntityManager entityManager) {
        this.hoaDonRepository = hoaDonRepository;
        this.ctHoaDonRepository = ctHoaDonRepository;
        this.monAnRepository = monAnRepository;
        this.banAnRepository = banAnRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.khachHangRepository = khachHangRepository;
        this.datBanRepository = datBanRepository;
        this.entityManager = entityManager;
    }

    public List<HoaDon> layTatCaHoaDon() {
        return hoaDonRepository.findAllSapXepTheoTrangThai();
    }

    public List<HoaDon> timTheoTrangThai(String trangThai) {
        return hoaDonRepository.findByTrangThai(trangThai);
    }

    public HoaDon timTheoMa(Long maHd) {
        return hoaDonRepository.findById(maHd)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn: " + maHd));
    }

    public List<CTHoaDon> layChiTietHoaDon(Long maHd) {
        timTheoMa(maHd);
        return ctHoaDonRepository.findById_MaHd(maHd);
    }

    @Transactional
    public HoaDon taoHoaDon(
            HoaDon hoaDon,
            List<Long> maMon,
            List<BigDecimal> soLuong) {

        DatBan datBan = null;
        if (hoaDon.getMaDat() != null) {
            datBan = datBanRepository.findForUpdate(hoaDon.getMaDat())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy lượt đặt bàn: " + hoaDon.getMaDat()));
            if (!TrangThai.DAT_BAN_DANG_HIEU_LUC.contains(datBan.getTrangThai())) {
                throw new IllegalStateException("Lượt đặt bàn không còn hiệu lực để lập hóa đơn.");
            }
            if (hoaDonRepository.existsByMaDat(datBan.getMaDat())) {
                throw new IllegalStateException("Lượt đặt bàn này đã được gắn với hóa đơn khác.");
            }
            Long maBanDat = datBan.getBanAn().getMaBan();
            if (hoaDon.getMaBan() == null) {
                hoaDon.setMaBan(maBanDat);
            } else if (!hoaDon.getMaBan().equals(maBanDat)) {
                throw new IllegalArgumentException("Bàn lập hóa đơn phải khớp với bàn đã đặt.");
            }
            if (hoaDon.getMaKh() == null && datBan.getKhachHang() != null) {
                hoaDon.setMaKh(datBan.getKhachHang().getMaKh());
            }
            if (hoaDon.getTienCocTru() == null || hoaDon.getTienCocTru().signum() == 0) {
                hoaDon.setTienCocTru(datBan.getTienCoc() == null ? BigDecimal.ZERO : datBan.getTienCoc());
            }
        }

        if (hoaDon.getMaBan() == null || hoaDon.getMaNv() == null) {
            throw new IllegalArgumentException("Mã bàn và mã nhân viên không được để trống.");
        }
        if (!nhanVienRepository.existsById(hoaDon.getMaNv())) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên: " + hoaDon.getMaNv());
        }
        if (hoaDon.getMaKh() != null && !khachHangRepository.existsById(hoaDon.getMaKh())) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng: " + hoaDon.getMaKh());
        }

        // Khóa bàn để ngăn hai phiên cùng mở hóa đơn đồng thời trên một bàn.
        BanAn banAn = banAnRepository.findForUpdate(hoaDon.getMaBan())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy bàn: " + hoaDon.getMaBan()));

        boolean banHopLe = datBan != null
                ? (TrangThai.BAN_TRONG.equals(banAn.getTrangThai()) || TrangThai.BAN_DA_DAT.equals(banAn.getTrangThai()))
                : TrangThai.BAN_TRONG.equals(banAn.getTrangThai());
        if (!banHopLe) {
            throw new IllegalStateException("Bàn không ở trạng thái phù hợp để tạo hóa đơn.");
        }

        if (hoaDonRepository.existsByMaBanAndTrangThai(hoaDon.getMaBan(), TrangThai.HD_CHUA_THANH_TOAN)) {
            throw new IllegalStateException("Bàn đã có hóa đơn chưa thanh toán.");
        }

        Map<Long, BigDecimal> danhSachMon = kiemTraVaGopDanhSachMon(maMon, soLuong);

        hoaDon.setNgayLap(LocalDate.now());
        hoaDon.setTrangThai(TrangThai.HD_CHUA_THANH_TOAN);
        hoaDon.setTongTien(BigDecimal.ZERO);
        if (hoaDon.getGiamGia() == null) {
            hoaDon.setGiamGia(BigDecimal.ZERO);
        }
        kiemTraGiamGia(hoaDon.getGiamGia());
        if (hoaDon.getTienCocTru().signum() < 0) {
            throw new IllegalArgumentException("Tiền cọc trừ không được âm.");
        }

        HoaDon hoaDonMoi = hoaDonRepository.saveAndFlush(hoaDon);
        luuChiTietHoaDon(hoaDonMoi.getMaHd(), danhSachMon, Map.of(), Map.of());

        if (datBan != null) {
            datBan.setTrangThai(TrangThai.DAT_BAN_HOAN_THANH);
            datBanRepository.save(datBan);
        }

        banAn.setTrangThai(TrangThai.BAN_DANG_DUNG);
        banAnRepository.save(banAn);

        return tinhLaiTongTienNoiBo(hoaDonMoi);
    }

    @Transactional
    public HoaDon capNhatHoaDon(HoaDon hoaDonMoi) {
        HoaDon hoaDon = lockHoaDon(hoaDonMoi.getMaHd());
        kiemTraChuaThanhToan(hoaDon);
        kiemTraPhienBan(hoaDon, hoaDonMoi.getPhienBan());
        kiemTraThongTinHoaDon(hoaDonMoi);

        hoaDon.setMaKh(hoaDonMoi.getMaKh());
        hoaDon.setMaNv(hoaDonMoi.getMaNv());
        if (hoaDonMoi.getGiamGia() != null) {
            kiemTraGiamGia(hoaDonMoi.getGiamGia());
            hoaDon.setGiamGia(hoaDonMoi.getGiamGia());
        }

        hoaDonRepository.saveAndFlush(hoaDon);
        return tinhLaiTongTienNoiBo(hoaDon);
    }

    @Transactional
    public HoaDon capNhatHoaDon(
            HoaDon hoaDonMoi,
            List<Long> maMon,
            List<BigDecimal> soLuong) {

        HoaDon hoaDon = lockHoaDon(hoaDonMoi.getMaHd());
        kiemTraChuaThanhToan(hoaDon);
        kiemTraPhienBan(hoaDon, hoaDonMoi.getPhienBan());
        entityManager.lock(hoaDon, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        kiemTraThongTinHoaDon(hoaDonMoi);

        Map<Long, BigDecimal> danhSachMon = kiemTraVaGopDanhSachMon(maMon, soLuong);

        Map<Long, BigDecimal> daXacNhan = new LinkedHashMap<>();
        Map<Long, BigDecimal> donGiaCu = new LinkedHashMap<>();
        for (CTHoaDon chiTiet : ctHoaDonRepository.findById_MaHd(hoaDon.getMaHd())) {
            donGiaCu.put(chiTiet.getMaMon(), chiTiet.getDonGia());
            BigDecimal confirmed = chiTiet.getSoLuongDaXacNhan();
            if (confirmed.signum() > 0) {
                daXacNhan.put(chiTiet.getMaMon(), confirmed);
                if (laThuNgan() && danhSachMon.getOrDefault(chiTiet.getMaMon(), BigDecimal.ZERO).compareTo(confirmed) < 0) {
                    throw new IllegalStateException("Không thể giảm hoặc xóa món đã xác nhận.");
                }
            }
        }

        hoaDon.setMaKh(hoaDonMoi.getMaKh());
        hoaDon.setMaNv(hoaDonMoi.getMaNv());
        if (hoaDonMoi.getGiamGia() != null) {
            kiemTraGiamGia(hoaDonMoi.getGiamGia());
            hoaDon.setGiamGia(hoaDonMoi.getGiamGia());
        } else {
            hoaDon.setGiamGia(BigDecimal.ZERO);
        }

        hoaDonRepository.saveAndFlush(hoaDon);

        ctHoaDonRepository.deleteById_MaHd(hoaDon.getMaHd());
        ctHoaDonRepository.flush();

        // Giữ nguyên đơn giá của các món đã có trên hóa đơn mở; chỉ lấy giá hiện tại cho món mới thêm.
        luuChiTietHoaDon(hoaDon.getMaHd(), danhSachMon, daXacNhan, donGiaCu);

        return tinhLaiTongTienNoiBo(hoaDon);
    }

    @Transactional
    public void xoaHoaDon(Long maHd) {
        HoaDon hoaDon = lockHoaDon(maHd);
        kiemTraChuaThanhToan(hoaDon);

        Long maBan = hoaDon.getMaBan();
        Long maDat = hoaDon.getMaDat();

        ctHoaDonRepository.deleteById_MaHd(maHd);
        ctHoaDonRepository.flush();
        hoaDonRepository.delete(hoaDon);
        hoaDonRepository.flush();

        if (maDat != null) {
            datBanRepository.findForUpdate(maDat).ifPresent(db -> {
                if (TrangThai.DAT_BAN_HOAN_THANH.equals(db.getTrangThai())) {
                    db.setTrangThai(TrangThai.DAT_BAN_DA_XAC_NHAN);
                    datBanRepository.save(db);
                }
            });
        }

        dongBoTrangThaiBan(maBan);
    }

    @Transactional
    public void xacNhanMon(Long maHd) {
        HoaDon hoaDon = lockHoaDon(maHd);
        kiemTraChuaThanhToan(hoaDon);
        entityManager.lock(hoaDon, LockModeType.PESSIMISTIC_FORCE_INCREMENT);
        for (CTHoaDon chiTiet : ctHoaDonRepository.findById_MaHd(maHd)) {
            chiTiet.setSoLuongDaXacNhan(chiTiet.getSoLuong());
            ctHoaDonRepository.save(chiTiet);
        }
    }

    @Transactional
    public HoaDon tinhLaiTongTien(Long maHd) {
        HoaDon hoaDon = lockHoaDon(maHd);
        return tinhLaiTongTienNoiBo(hoaDon);
    }

    @Transactional
    public HoaDon thanhToan(Long maHd) {
        return thanhToan(maHd, TrangThai.TT_TIEN_MAT, null);
    }

    @Transactional
    public HoaDon thanhToan(Long maHd, String phuongThucTt, Long expectedPhienBan) {
        HoaDon hoaDon = lockHoaDon(maHd);
        kiemTraPhienBan(hoaDon, expectedPhienBan);

        if (TrangThai.HD_DA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
            throw new IllegalStateException("Hóa đơn đã được thanh toán.");
        }
        if (ctHoaDonRepository.countById_MaHd(maHd) == 0) {
            throw new IllegalStateException("Hóa đơn chưa có món ăn.");
        }

        String pttt = (phuongThucTt == null || phuongThucTt.isBlank()) ? TrangThai.TT_TIEN_MAT : phuongThucTt.trim();
        if (!TrangThai.PHUONG_THUC_TT_HOP_LE.contains(pttt)) {
            throw new IllegalArgumentException("Phương thức thanh toán không hợp lệ.");
        }

        Long maBan = hoaDon.getMaBan();
        tinhLaiTongTienNoiBo(hoaDon);
        hoaDon.setTrangThai(TrangThai.HD_DA_THANH_TOAN);
        hoaDon.setThoiDiemThanhToan(LocalDateTime.now());
        hoaDon.setPhuongThucTt(pttt);

        HoaDon hoaDonDaThanhToan = hoaDonRepository.saveAndFlush(hoaDon);
        dongBoTrangThaiBan(maBan);
        return hoaDonDaThanhToan;
    }

    public BigDecimal tinhDoanhThu(LocalDate tuNgay, LocalDate denNgay) {
        kiemTraKhoangNgay(tuNgay, denNgay);
        LocalDate ngaySau = denNgay.plusDays(1);
        return hoaDonRepository.tinhDoanhThu(
                TrangThai.HD_DA_THANH_TOAN,
                tuNgay,
                ngaySau,
                tuNgay.atStartOfDay(),
                ngaySau.atStartOfDay());
    }

    private HoaDon lockHoaDon(Long maHd) {
        return hoaDonRepository.findForUpdate(maHd)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy hóa đơn: " + maHd));
    }

    private HoaDon tinhLaiTongTienNoiBo(HoaDon hoaDon) {
        BigDecimal tongChiTiet = ctHoaDonRepository.tinhTongTienTheoHoaDon(hoaDon.getMaHd());
        if (tongChiTiet == null) tongChiTiet = BigDecimal.ZERO;
        BigDecimal giamGia = hoaDon.getGiamGia() == null ? BigDecimal.ZERO : hoaDon.getGiamGia();
        BigDecimal tongSauGiam = tongChiTiet.subtract(giamGia);
        if (tongSauGiam.compareTo(BigDecimal.ZERO) < 0) {
            tongSauGiam = BigDecimal.ZERO;
        }
        hoaDon.setTongTien(tongSauGiam);
        return hoaDonRepository.saveAndFlush(hoaDon);
    }

    private boolean laThuNgan() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_THU_NGAN".equals(authority.getAuthority()));
    }

    private Map<Long, BigDecimal> kiemTraVaGopDanhSachMon(List<Long> maMon, List<BigDecimal> soLuong) {
        if (maMon == null || soLuong == null || maMon.isEmpty() || maMon.size() != soLuong.size()) {
            throw new IllegalArgumentException("Hóa đơn phải có ít nhất một món ăn hợp lệ.");
        }
        Map<Long, BigDecimal> danhSachMon = new LinkedHashMap<>();
        for (int i = 0; i < maMon.size(); i++) {
            Long idMon = maMon.get(i);
            BigDecimal soLuongMon = soLuong.get(i);
            if (idMon == null || soLuongMon == null || soLuongMon.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Mã món và số lượng phải hợp lệ.");
            }
            danhSachMon.merge(idMon, soLuongMon, BigDecimal::add);
        }
        return danhSachMon;
    }

    private void luuChiTietHoaDon(Long maHd, Map<Long, BigDecimal> danhSachMon,
                                  Map<Long, BigDecimal> daXacNhan,
                                  Map<Long, BigDecimal> donGiaCu) {
        for (Map.Entry<Long, BigDecimal> entry : danhSachMon.entrySet()) {
            Long idMon = entry.getKey();
            BigDecimal soLuongMon = entry.getValue();

            MonAn monAn = monAnRepository.findById(idMon)
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy món ăn có mã: " + idMon));

            BigDecimal donGia = donGiaCu.get(idMon);
            if (donGia == null) {
                if (monAn.getDonGia() == null) {
                    throw new IllegalArgumentException("Món ăn chưa có đơn giá: " + idMon);
                }
                donGia = monAn.getDonGia();
            }
            BigDecimal thanhTien = donGia.multiply(soLuongMon);
            BigDecimal confirmed = daXacNhan.getOrDefault(idMon, BigDecimal.ZERO);
            if (confirmed.compareTo(soLuongMon) > 0) {
                confirmed = soLuongMon;
            }

            CTHoaDon chiTiet = new CTHoaDon();
            chiTiet.setId(new CTHoaDon.CTHoaDonId(maHd, idMon));
            chiTiet.setSoLuong(soLuongMon);
            chiTiet.setSoLuongDaXacNhan(confirmed);
            chiTiet.setDonGia(donGia);
            chiTiet.setThanhTien(thanhTien);
            ctHoaDonRepository.save(chiTiet);
        }
        ctHoaDonRepository.flush();
    }

    private void kiemTraChuaThanhToan(HoaDon hoaDon) {
        if (TrangThai.HD_DA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
            throw new IllegalStateException("Không thể sửa hoặc xóa hóa đơn đã thanh toán.");
        }
    }

    private void kiemTraPhienBan(HoaDon hoaDon, Long expectedPhienBan) {
        if (expectedPhienBan != null && !expectedPhienBan.equals(hoaDon.getPhienBan())) {
            throw new IllegalStateException("Hóa đơn đã thay đổi ở phiên khác. Vui lòng tải lại trang.");
        }
    }

    private void kiemTraThongTinHoaDon(HoaDon hoaDon) {
        if (hoaDon.getMaNv() == null) {
            throw new IllegalArgumentException("Mã nhân viên không được để trống.");
        }
        if (!nhanVienRepository.existsById(hoaDon.getMaNv())) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên: " + hoaDon.getMaNv());
        }
        if (hoaDon.getMaKh() != null && !khachHangRepository.existsById(hoaDon.getMaKh())) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng: " + hoaDon.getMaKh());
        }
    }

    private void kiemTraGiamGia(BigDecimal giamGia) {
        if (giamGia == null || giamGia.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giảm giá không được âm.");
        }
    }

    private void kiemTraKhoangNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không được trống.");
        }
        if (denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
        }
    }

    private void dongBoTrangThaiBan(Long maBan) {
        if (maBan == null) return;
        BanAn banAn = banAnRepository.findForUpdate(maBan).orElse(null);
        if (banAn == null) return;

        if (hoaDonRepository.existsByMaBanAndTrangThai(maBan, TrangThai.HD_CHUA_THANH_TOAN)) {
            banAn.setTrangThai(TrangThai.BAN_DANG_DUNG);
        } else if (datBanRepository.existsActiveOnDate(maBan, TrangThai.DAT_BAN_DANG_HIEU_LUC, LocalDate.now())) {
            banAn.setTrangThai(TrangThai.BAN_DA_DAT);
        } else {
            banAn.setTrangThai(TrangThai.BAN_TRONG);
        }
        banAnRepository.save(banAn);
    }
}
