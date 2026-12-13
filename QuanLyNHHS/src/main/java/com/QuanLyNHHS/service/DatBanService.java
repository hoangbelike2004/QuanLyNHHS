package com.QuanLyNHHS.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.TreeSet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.QuanLyNHHS.model.BanAn;
import com.QuanLyNHHS.model.DatBan;
import com.QuanLyNHHS.model.KhachHang;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.repository.BanAnRepository;
import com.QuanLyNHHS.repository.DatBanRepository;
import com.QuanLyNHHS.repository.HoaDonRepository;
import com.QuanLyNHHS.repository.KhachHangRepository;

/**
 * Xử lý nghiệp vụ đặt bàn theo khung giờ, kiểm tra trùng lịch và đồng bộ trạng thái bàn.
 */
@Service
public class DatBanService {

    @Autowired
    private DatBanRepository datBanRepository;

    @Autowired
    private BanAnRepository banAnRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    public List<DatBan> findAll() { return datBanRepository.findAll(); }

    public Optional<DatBan> findById(Long maDat) { return datBanRepository.findDetailsById(maDat); }

    public DatBan save(DatBan datBan) { return datBanRepository.save(datBan); }

    public boolean existsById(Long maDat) { return datBanRepository.existsById(maDat); }

    public List<DatBan> findByTrangThai(String trangThai) {
        if (trangThai == null || trangThai.trim().isEmpty()) return datBanRepository.findAll();
        return datBanRepository.findByTrangThai(trangThai.trim());
    }

    public List<DatBan> findByKhachHang(Long maKh) {
        return datBanRepository.findByKhachHang_MaKh(maKh);
    }

    public List<DatBan> findByBanAn(Long maBan) {
        return datBanRepository.findByBanAn_MaBan(maBan);
    }

    public List<DatBan> findDatBanCoTheMoHoaDon() {
        return datBanRepository.findByTrangThaiInOrderByThoiGianBatDauAsc(TrangThai.DAT_BAN_DANG_HIEU_LUC)
                .stream()
                .filter(db -> !hoaDonRepository.existsByMaDat(db.getMaDat()))
                .toList();
    }

    @Transactional
    public DatBan taoDatBan(Long maKh, Long maBan, LocalDateTime batDau, LocalDateTime ketThuc,
                            Integer soNguoi, BigDecimal tienCoc) {
        kiemTraDuLieuDatBan(batDau, ketThuc, soNguoi, tienCoc);
        KhachHang kh = khachHangRepository.findById(maKh)
                .orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại."));
        BanAn ban = banAnRepository.findForUpdate(maBan)
                .orElseThrow(() -> new IllegalArgumentException("Bàn ăn không tồn tại."));

        kiemTraTrungLichVaTrangThaiBan(ban, batDau, ketThuc, null);

        DatBan datBan = new DatBan();
        datBan.setKhachHang(kh);
        datBan.setBanAn(ban);
        datBan.setThoiGianBatDau(batDau);
        datBan.setThoiGianKetThuc(ketThuc);
        datBan.setSoNguoi(soNguoi);
        datBan.setTienCoc(tienCoc);
        datBan.setTrangThai(TrangThai.DAT_BAN_CHO_XAC_NHAN);

        DatBan saved = datBanRepository.saveAndFlush(datBan);
        dongBoTrangThaiBan(ban.getMaBan());
        return saved;
    }

    @Transactional
    public DatBan capNhatDatBan(Long maDat, Long maKh, Long maBanMoi, LocalDateTime batDau,
                                LocalDateTime ketThuc, Integer soNguoi, BigDecimal tienCoc, String trangThaiMoi) {
        kiemTraDuLieuDatBan(batDau, ketThuc, soNguoi, tienCoc);
        DatBan datBan = datBanRepository.findForUpdate(maDat)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đặt bàn."));

        Long maBanCu = datBan.getBanAn() != null ? datBan.getBanAn().getMaBan() : null;
        String trangThai = (trangThaiMoi == null || trangThaiMoi.isBlank()) ? datBan.getTrangThai() : trangThaiMoi.trim();
        if (!TrangThai.DAT_BAN_HOP_LE.contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái đặt bàn không hợp lệ.");
        }

        // Khóa các bàn liên quan theo thứ tự mã tăng dần để tránh deadlock.
        TreeSet<Long> banIds = new TreeSet<>();
        if (maBanCu != null) banIds.add(maBanCu);
        if (maBanMoi != null) banIds.add(maBanMoi);
        BanAn banMoi = null;
        for (Long bid : banIds) {
            BanAn locked = banAnRepository.findForUpdate(bid)
                    .orElseThrow(() -> new IllegalArgumentException("Bàn ăn không tồn tại: " + bid));
            if (bid.equals(maBanMoi)) {
                banMoi = locked;
            }
        }
        if (banMoi == null) {
            throw new IllegalArgumentException("Bàn ăn không tồn tại.");
        }

        KhachHang kh = khachHangRepository.findById(maKh)
                .orElseThrow(() -> new IllegalArgumentException("Khách hàng không tồn tại."));

        if (TrangThai.DAT_BAN_DANG_HIEU_LUC.contains(trangThai)) {
            kiemTraTrungLichVaTrangThaiBan(banMoi, batDau, ketThuc, maDat);
        }

        datBan.setKhachHang(kh);
        datBan.setBanAn(banMoi);
        datBan.setThoiGianBatDau(batDau);
        datBan.setThoiGianKetThuc(ketThuc);
        datBan.setSoNguoi(soNguoi);
        datBan.setTienCoc(tienCoc);
        datBan.setTrangThai(trangThai);

        DatBan saved = datBanRepository.saveAndFlush(datBan);
        if (maBanCu != null) dongBoTrangThaiBan(maBanCu);
        if (!banMoi.getMaBan().equals(maBanCu)) dongBoTrangThaiBan(banMoi.getMaBan());
        return saved;
    }

    @Transactional
    public void xacNhan(Long maDat) {
        DatBan db = datBanRepository.findForUpdate(maDat)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đặt bàn."));
        db.setTrangThai(TrangThai.DAT_BAN_DA_XAC_NHAN);
        datBanRepository.saveAndFlush(db);
        if (db.getBanAn() != null) {
            dongBoTrangThaiBan(db.getBanAn().getMaBan());
        }
    }

    @Transactional
    public void huyDatBan(Long maDat) {
        DatBan db = datBanRepository.findForUpdate(maDat)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đặt bàn."));
        db.setTrangThai(TrangThai.DAT_BAN_DA_HUY);
        datBanRepository.saveAndFlush(db);
        if (db.getBanAn() != null) {
            dongBoTrangThaiBan(db.getBanAn().getMaBan());
        }
    }

    @Transactional
    public void hoanThanh(Long maDat) {
        DatBan db = datBanRepository.findForUpdate(maDat)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đặt bàn."));
        db.setTrangThai(TrangThai.DAT_BAN_HOAN_THANH);
        datBanRepository.saveAndFlush(db);
        if (db.getBanAn() != null) {
            dongBoTrangThaiBan(db.getBanAn().getMaBan());
        }
    }

    @Transactional
    public void delete(Long maDat) {
        DatBan db = datBanRepository.findForUpdate(maDat)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy đặt bàn."));
        if (hoaDonRepository.existsByMaDat(maDat)) {
            throw new IllegalArgumentException("Lượt đặt bàn đã gắn với hóa đơn, không thể xóa.");
        }
        Long maBan = db.getBanAn() != null ? db.getBanAn().getMaBan() : null;
        datBanRepository.delete(db);
        datBanRepository.flush();
        if (maBan != null) {
            dongBoTrangThaiBan(maBan);
        }
    }

    /**
     * Đồng bộ trạng thái hiện tại của bàn ăn:
     * - Có hóa đơn chưa thanh toán -> DANG_DUNG
     * - Không có hóa đơn mở nhưng có lượt đặt đang hiệu lực trong hôm nay -> DA_DAT
     * - Ngược lại -> TRONG
     */
    @Transactional
    public void dongBoTrangThaiBan(Long maBan) {
        if (maBan == null) return;
        BanAn ban = banAnRepository.findForUpdate(maBan).orElse(null);
        if (ban == null) return;

        if (hoaDonRepository.existsByMaBanAndTrangThai(maBan, TrangThai.HD_CHUA_THANH_TOAN)) {
            ban.setTrangThai(TrangThai.BAN_DANG_DUNG);
        } else if (datBanRepository.existsActiveOnDate(maBan, TrangThai.DAT_BAN_DANG_HIEU_LUC, LocalDate.now())) {
            ban.setTrangThai(TrangThai.BAN_DA_DAT);
        } else {
            ban.setTrangThai(TrangThai.BAN_TRONG);
        }
        banAnRepository.save(ban);
    }

    private void kiemTraDuLieuDatBan(LocalDateTime batDau, LocalDateTime ketThuc, Integer soNguoi, BigDecimal tienCoc) {
        if (batDau == null || ketThuc == null || !ketThuc.isAfter(batDau)) {
            throw new IllegalArgumentException("Thời gian kết thúc phải sau thời gian bắt đầu.");
        }
        if (soNguoi == null || soNguoi <= 0) {
            throw new IllegalArgumentException("Số người phải lớn hơn 0.");
        }
        if (tienCoc != null && tienCoc.signum() < 0) {
            throw new IllegalArgumentException("Tiền cọc không được âm.");
        }
    }

    private void kiemTraTrungLichVaTrangThaiBan(BanAn ban, LocalDateTime batDau, LocalDateTime ketThuc, Long excludeMaDat) {
        if (datBanRepository.existsOverlapping(
                ban.getMaBan(), TrangThai.DAT_BAN_DANG_HIEU_LUC, batDau, ketThuc, excludeMaDat)) {
            throw new IllegalStateException("Bàn \"" + ban.getTenBan() + "\" đã có lịch đặt trùng khung giờ này.");
        }
        boolean datChoHomNay = batDau.toLocalDate().equals(LocalDate.now());
        if (datChoHomNay
                && !TrangThai.BAN_TRONG.equals(ban.getTrangThai())
                && !datBanRepository.existsActiveOnDate(ban.getMaBan(), TrangThai.DAT_BAN_DANG_HIEU_LUC, LocalDate.now())) {
            throw new IllegalStateException(
                    "Bàn \"" + ban.getTenBan() + "\" hiện đang ở trạng thái \"" + ban.getTenTrangThai() + "\", không thể đặt!");
        }
    }
}
