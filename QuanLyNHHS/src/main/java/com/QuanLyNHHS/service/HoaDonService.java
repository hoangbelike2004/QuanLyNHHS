package com.QuanLyNHHS.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.context.SecurityContextHolder;

import com.QuanLyNHHS.model.BanAn;
import com.QuanLyNHHS.model.CTHoaDon;
import com.QuanLyNHHS.model.HoaDon;
import com.QuanLyNHHS.model.MonAn;
import com.QuanLyNHHS.repository.BanAnRepository;
import com.QuanLyNHHS.repository.CTHoaDonRepository;
import com.QuanLyNHHS.repository.HoaDonRepository;
import com.QuanLyNHHS.repository.MonAnRepository;

@Service
public class HoaDonService {

    private static final String CHUA_THANH_TOAN = "Chua thanh toan";
    private static final String DA_THANH_TOAN = "Da thanh toan";

    private static final String BAN_TRONG = "Trống";
    private static final String BAN_DANG_DUNG = "Đang dùng";

    private final HoaDonRepository hoaDonRepository;
    private final CTHoaDonRepository ctHoaDonRepository;
    private final MonAnRepository monAnRepository;
    private final BanAnRepository banAnRepository;

    public HoaDonService(
            HoaDonRepository hoaDonRepository,
            CTHoaDonRepository ctHoaDonRepository,
            MonAnRepository monAnRepository,
            BanAnRepository banAnRepository) {

        this.hoaDonRepository = hoaDonRepository;
        this.ctHoaDonRepository = ctHoaDonRepository;
        this.monAnRepository = monAnRepository;
        this.banAnRepository = banAnRepository;
    }

    public List<HoaDon> layTatCaHoaDon() {
        return hoaDonRepository.findAllSapXepTheoTrangThai();
    }

    public List<HoaDon> timTheoTrangThai(String trangThai) {
        return hoaDonRepository.findByTrangThai(trangThai);
    }

    public HoaDon timTheoMa(Long maHd) {
        return hoaDonRepository.findById(maHd)
                .orElseThrow(()
                        -> new IllegalArgumentException(
                                "Khong tim thay hoa don: " + maHd));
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

        if (hoaDon.getMaBan() == null || hoaDon.getMaNv() == null) {
            throw new IllegalArgumentException(
                    "Ma ban va ma nhan vien khong duoc de trong");
        }

        BanAn banAn = banAnRepository.findById(hoaDon.getMaBan())
                .orElseThrow(()
                        -> new IllegalArgumentException(
                                "Khong tim thay ban: " + hoaDon.getMaBan()));

        if (!BAN_TRONG.equals(banAn.getTrangThai())) {
            throw new IllegalStateException(
                    "Ban khong trong, khong the tao hoa don");
        }

        if (hoaDonRepository.existsByMaBanAndTrangThai(
                hoaDon.getMaBan(), CHUA_THANH_TOAN)) {

            throw new IllegalStateException(
                    "Ban da co hoa don chua thanh toan");
        }

        Map<Long, BigDecimal> danhSachMon
                = kiemTraVaGopDanhSachMon(maMon, soLuong);

        hoaDon.setNgayLap(LocalDate.now());
        hoaDon.setTrangThai(CHUA_THANH_TOAN);
        hoaDon.setTongTien(BigDecimal.ZERO);

        if (hoaDon.getGiamGia() == null) {
            hoaDon.setGiamGia(BigDecimal.ZERO);
        }

        kiemTraGiamGia(hoaDon.getGiamGia());

        HoaDon hoaDonMoi = hoaDonRepository.save(hoaDon);

        luuChiTietHoaDon(hoaDonMoi.getMaHd(), danhSachMon);

        banAn.setTrangThai(BAN_DANG_DUNG);
        banAnRepository.save(banAn);

        return tinhLaiTongTien(hoaDonMoi.getMaHd());
    }

    @Transactional
    public HoaDon capNhatHoaDon(HoaDon hoaDonMoi) {

        HoaDon hoaDon = timTheoMa(hoaDonMoi.getMaHd());

        kiemTraChuaThanhToan(hoaDon);
        kiemTraThongTinHoaDon(hoaDonMoi);

        hoaDon.setMaKh(hoaDonMoi.getMaKh());
        hoaDon.setMaNv(hoaDonMoi.getMaNv());

        if (hoaDonMoi.getGiamGia() != null) {
            kiemTraGiamGia(hoaDonMoi.getGiamGia());
            hoaDon.setGiamGia(hoaDonMoi.getGiamGia());
        }

        hoaDonRepository.save(hoaDon);

        return tinhLaiTongTien(hoaDon.getMaHd());
    }

    @Transactional
    public HoaDon capNhatHoaDon(
            HoaDon hoaDonMoi,
            List<Long> maMon,
            List<BigDecimal> soLuong) {

        HoaDon hoaDon = timTheoMa(hoaDonMoi.getMaHd());

        kiemTraChuaThanhToan(hoaDon);
        kiemTraThongTinHoaDon(hoaDonMoi);

        Map<Long, BigDecimal> danhSachMon
                = kiemTraVaGopDanhSachMon(maMon, soLuong);

        Map<Long, BigDecimal> daXacNhan = new LinkedHashMap<>();
        for (CTHoaDon chiTiet : ctHoaDonRepository.findById_MaHd(hoaDon.getMaHd())) {
            BigDecimal confirmed = chiTiet.getSoLuongDaXacNhan();
            if (confirmed.signum() > 0) {
                daXacNhan.put(chiTiet.getMaMon(), confirmed);
                if (laThuNgan() && danhSachMon.getOrDefault(chiTiet.getMaMon(), BigDecimal.ZERO).compareTo(confirmed) < 0) {
                    throw new IllegalStateException("Khong the giam hoac xoa mon da xac nhan");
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

        hoaDonRepository.save(hoaDon);

        ctHoaDonRepository.deleteById_MaHd(hoaDon.getMaHd());

        luuChiTietHoaDon(hoaDon.getMaHd(), danhSachMon, daXacNhan);

        return tinhLaiTongTien(hoaDon.getMaHd());
    }

    @Transactional
    public void xoaHoaDon(Long maHd) {

        HoaDon hoaDon = timTheoMa(maHd);

        kiemTraChuaThanhToan(hoaDon);

        Long maBan = hoaDon.getMaBan();

        ctHoaDonRepository.deleteById_MaHd(maHd);

        hoaDonRepository.delete(hoaDon);

        capNhatTrangThaiBanNeuKhongConHoaDonChuaThanhToan(maBan);
    }

    @Transactional
    public void xacNhanMon(Long maHd) {
        kiemTraChuaThanhToan(timTheoMa(maHd));
        for (CTHoaDon chiTiet : ctHoaDonRepository.findById_MaHd(maHd)) {
            chiTiet.setSoLuongDaXacNhan(chiTiet.getSoLuong());
            ctHoaDonRepository.save(chiTiet);
        }
    }

    private boolean laThuNgan() {
        return SecurityContextHolder.getContext().getAuthentication().getAuthorities().stream()
                .anyMatch(authority -> "ROLE_THU_NGAN".equals(authority.getAuthority()));
    }

    @Transactional
    public HoaDon tinhLaiTongTien(Long maHd) {

        HoaDon hoaDon = timTheoMa(maHd);

        BigDecimal tongChiTiet
                = ctHoaDonRepository.tinhTongTienTheoHoaDon(maHd);

        if (tongChiTiet == null) {
            tongChiTiet = BigDecimal.ZERO;
        }

        BigDecimal giamGia = hoaDon.getGiamGia() == null
                ? BigDecimal.ZERO
                : hoaDon.getGiamGia();

        BigDecimal tongSauGiam
                = tongChiTiet.subtract(giamGia);

        if (tongSauGiam.compareTo(BigDecimal.ZERO) < 0) {
            tongSauGiam = BigDecimal.ZERO;
        }

        hoaDon.setTongTien(tongSauGiam);

        return hoaDonRepository.save(hoaDon);
    }

    @Transactional
    public HoaDon thanhToan(Long maHd) {

        HoaDon hoaDon = timTheoMa(maHd);

        if (DA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
            throw new IllegalStateException(
                    "Hoa don da duoc thanh toan");
        }

        if (ctHoaDonRepository.countById_MaHd(maHd) == 0) {
            throw new IllegalStateException(
                    "Hoa don chua co mon an");
        }

        Long maBan = hoaDon.getMaBan();

        tinhLaiTongTien(maHd);

        hoaDon.setTrangThai(DA_THANH_TOAN);

        HoaDon hoaDonDaThanhToan = hoaDonRepository.save(hoaDon);

        capNhatTrangThaiBanNeuKhongConHoaDonChuaThanhToan(maBan);

        return hoaDonDaThanhToan;
    }

    public BigDecimal tinhDoanhThu(
            LocalDate tuNgay,
            LocalDate denNgay) {

        kiemTraKhoangNgay(tuNgay, denNgay);

        return hoaDonRepository.tinhDoanhThu(
                DA_THANH_TOAN,
                tuNgay,
                denNgay.plusDays(1));
    }

    private Map<Long, BigDecimal> kiemTraVaGopDanhSachMon(
            List<Long> maMon,
            List<BigDecimal> soLuong) {

        if (maMon == null || soLuong == null
                || maMon.isEmpty()
                || maMon.size() != soLuong.size()) {

            throw new IllegalArgumentException(
                    "Hoa don phai co it nhat mot mon an hop le");
        }

        Map<Long, BigDecimal> danhSachMon
                = new LinkedHashMap<>();

        for (int i = 0; i < maMon.size(); i++) {

            Long idMon = maMon.get(i);
            BigDecimal soLuongMon = soLuong.get(i);

            if (idMon == null || soLuongMon == null
                    || soLuongMon.compareTo(BigDecimal.ZERO) <= 0) {

                throw new IllegalArgumentException(
                        "Ma mon va so luong phai hop le");
            }

            danhSachMon.merge(
                    idMon,
                    soLuongMon,
                    BigDecimal::add);
        }

        return danhSachMon;
    }

    private void luuChiTietHoaDon(
            Long maHd,
            Map<Long, BigDecimal> danhSachMon) {
        luuChiTietHoaDon(maHd, danhSachMon, Map.of());
    }

    private void luuChiTietHoaDon(Long maHd, Map<Long, BigDecimal> danhSachMon,
            Map<Long, BigDecimal> daXacNhan) {

        for (Map.Entry<Long, BigDecimal> entry
                : danhSachMon.entrySet()) {

            Long idMon = entry.getKey();
            BigDecimal soLuongMon = entry.getValue();

            MonAn monAn = monAnRepository.findById(idMon)
                    .orElseThrow(()
                            -> new IllegalArgumentException(
                                    "Khong tim thay mon an co ma: " + idMon));

            if (monAn.getDonGia() == null) {
                throw new IllegalArgumentException(
                        "Mon an chua co don gia: " + idMon);
            }

            BigDecimal donGia = monAn.getDonGia();
            BigDecimal thanhTien = donGia.multiply(soLuongMon);

            CTHoaDon chiTiet = new CTHoaDon();

            chiTiet.setId(
                    new CTHoaDon.CTHoaDonId(maHd, idMon));

            chiTiet.setSoLuong(soLuongMon);
            chiTiet.setSoLuongDaXacNhan(daXacNhan.getOrDefault(idMon, BigDecimal.ZERO));
            chiTiet.setDonGia(donGia);
            chiTiet.setThanhTien(thanhTien);

            ctHoaDonRepository.save(chiTiet);
        }
    }

    private void kiemTraChuaThanhToan(HoaDon hoaDon) {

        if (DA_THANH_TOAN.equals(hoaDon.getTrangThai())) {
            throw new IllegalStateException(
                    "Khong the sua hoac xoa hoa don da thanh toan");
        }
    }

    private void kiemTraThongTinHoaDon(HoaDon hoaDon) {

        if (hoaDon.getMaNv() == null) {
            throw new IllegalArgumentException(
                    "Ma nhan vien khong duoc de trong");
        }
    }

    private void kiemTraGiamGia(BigDecimal giamGia) {

        if (giamGia == null
                || giamGia.compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Giam gia khong duoc am");
        }
    }

    private void kiemTraKhoangNgay(
            LocalDate tuNgay,
            LocalDate denNgay) {

        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException(
                    "Ngay bat dau va ngay ket thuc khong duoc trong");
        }

        if (denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException(
                    "Ngay ket thuc phai sau ngay bat dau");
        }
    }

    private void capNhatTrangThaiBanNeuKhongConHoaDonChuaThanhToan(
            Long maBan) {

        if (maBan == null) {
            return;
        }

        boolean conHoaDonChuaThanhToan
                = hoaDonRepository.existsByMaBanAndTrangThai(
                        maBan, CHUA_THANH_TOAN);

        if (!conHoaDonChuaThanhToan) {

            BanAn banAn = banAnRepository.findById(maBan)
                    .orElseThrow(()
                            -> new IllegalArgumentException(
                                    "Khong tim thay ban: " + maBan));

            banAn.setTrangThai(BAN_TRONG);
            banAnRepository.save(banAn);
        }
    }
}
