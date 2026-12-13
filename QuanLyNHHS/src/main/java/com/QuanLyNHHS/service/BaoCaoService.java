package com.QuanLyNHHS.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.QuanLyNHHS.model.NguyenLieu;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.repository.CTHoaDonRepository;
import com.QuanLyNHHS.repository.CTPhieuNhapRepository;
import com.QuanLyNHHS.repository.HoaDonRepository;
import com.QuanLyNHHS.repository.NguyenLieuRepository;
import com.QuanLyNHHS.repository.XuatKhoHoaDonRepository;

@Service
public class BaoCaoService {

    public record DongNhapXuatTon(
            Long maNl,
            String tenNl,
            String donVi,
            BigDecimal tongNhap,
            BigDecimal tongXuat,
            BigDecimal tonHienTai,
            String trangThai) {}

    private static final String DA_THANH_TOAN = TrangThai.HD_DA_THANH_TOAN;

    private final HoaDonRepository hoaDonRepository;
    private final CTHoaDonRepository ctHoaDonRepository;
    private final NguyenLieuRepository nguyenLieuRepository;
    private final CTPhieuNhapRepository ctPhieuNhapRepository;
    private final XuatKhoHoaDonRepository xuatKhoHoaDonRepository;

    public BaoCaoService(
            HoaDonRepository hoaDonRepository,
            CTHoaDonRepository ctHoaDonRepository) {
        this(hoaDonRepository, ctHoaDonRepository, null, null, null);
    }

    @Autowired
    public BaoCaoService(
            HoaDonRepository hoaDonRepository,
            CTHoaDonRepository ctHoaDonRepository,
            NguyenLieuRepository nguyenLieuRepository,
            CTPhieuNhapRepository ctPhieuNhapRepository,
            XuatKhoHoaDonRepository xuatKhoHoaDonRepository) {
        this.hoaDonRepository = hoaDonRepository;
        this.ctHoaDonRepository = ctHoaDonRepository;
        this.nguyenLieuRepository = nguyenLieuRepository;
        this.ctPhieuNhapRepository = ctPhieuNhapRepository;
        this.xuatKhoHoaDonRepository = xuatKhoHoaDonRepository;
    }

    public BigDecimal doanhThuTheoNgay(LocalDate tuNgay, LocalDate denNgay) {
        kiemTraNgay(tuNgay, denNgay);
        LocalDate ngaySau = denNgay.plusDays(1);
        BigDecimal doanhThu = hoaDonRepository.tinhDoanhThu(
                DA_THANH_TOAN,
                tuNgay,
                ngaySau,
                tuNgay.atStartOfDay(),
                ngaySau.atStartOfDay());
        return doanhThu == null ? BigDecimal.ZERO : doanhThu;
    }

    public BigDecimal doanhThuHomNay() {
        LocalDate homNay = LocalDate.now();
        return doanhThuTheoNgay(homNay, homNay);
    }

    public BigDecimal doanhThuThangNay() {
        LocalDate homNay = LocalDate.now();
        return doanhThuTheoNgay(homNay.withDayOfMonth(1), homNay);
    }

    public long soHoaDonDaThanhToan() {
        return hoaDonRepository.countByTrangThai(DA_THANH_TOAN);
    }

    public List<Object[]> thongKeMonBanChay() {
        return ctHoaDonRepository.thongKeMonBanChay(DA_THANH_TOAN);
    }

    public List<Object[]> thongKeTongTienTheoHoaDon() {
        return ctHoaDonRepository.thongKeTongTienTheoHoaDon(DA_THANH_TOAN);
    }

    public List<DongNhapXuatTon> thongKeNhapXuatTon(LocalDate tuNgay, LocalDate denNgay) {
        kiemTraNgay(tuNgay, denNgay);
        if (nguyenLieuRepository == null || ctPhieuNhapRepository == null || xuatKhoHoaDonRepository == null) {
            return List.of();
        }
        Map<Long, BigDecimal> nhapMap = new LinkedHashMap<>();
        for (Object[] row : ctPhieuNhapRepository.tongNhapTheoKhoangNgay(tuNgay, denNgay)) {
            nhapMap.put((Long) row[0], (BigDecimal) row[1]);
        }
        Map<Long, BigDecimal> xuatMap = new LinkedHashMap<>();
        for (Object[] row : xuatKhoHoaDonRepository.tongXuatTheoKhoangThoiGian(
                tuNgay.atStartOfDay(), denNgay.plusDays(1).atStartOfDay())) {
            xuatMap.put((Long) row[0], (BigDecimal) row[1]);
        }

        List<DongNhapXuatTon> ketQua = new ArrayList<>();
        for (NguyenLieu nl : nguyenLieuRepository.findAll(Sort.by("tenNl", "maNl"))) {
            ketQua.add(new DongNhapXuatTon(
                    nl.getMaNl(),
                    nl.getTenNl(),
                    nl.getDonVi(),
                    nhapMap.getOrDefault(nl.getMaNl(), BigDecimal.ZERO),
                    xuatMap.getOrDefault(nl.getMaNl(), BigDecimal.ZERO),
                    nl.getSoLuongTon() == null ? BigDecimal.ZERO : nl.getSoLuongTon(),
                    nl.getTrangThai()));
        }
        return ketQua;
    }

    private void kiemTraNgay(LocalDate tuNgay, LocalDate denNgay) {
        if (tuNgay == null || denNgay == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày bắt đầu và ngày kết thúc.");
        }
        if (denNgay.isBefore(tuNgay)) {
            throw new IllegalArgumentException("Ngày kết thúc không được trước ngày bắt đầu.");
        }
    }
}
