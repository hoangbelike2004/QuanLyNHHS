package com.QuanLyNHHS.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "HOA_DON")
public class HoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MA_HD")
    private Long maHd;

    @Column(name = "MA_BAN", nullable = false)
    private Long maBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_BAN", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_BAN_AN"))
    private BanAn banAn;

    @Column(name = "MA_NV", nullable = false)
    private Long maNv;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_NV", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_NHAN_VIEN"))
    private NhanVien nhanVien;

    @Column(name = "MA_KH")
    private Long maKh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_KH", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_KHACH_HANG"))
    private KhachHang khachHang;

    @Column(name = "MA_DAT", unique = true)
    private Long maDat;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_DAT", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_DAT_BAN"))
    private DatBan datBan;

    @Column(name = "NGAY_LAP", nullable = false)
    private LocalDate ngayLap = LocalDate.now();

    @Column(name = "GIAM_GIA", precision = 12, scale = 2, nullable = false)
    private BigDecimal giamGia = BigDecimal.ZERO;

    @Column(name = "TIEN_COC_TRU", precision = 12, scale = 2, nullable = false)
    private BigDecimal tienCocTru = BigDecimal.ZERO;

    @Column(name = "TONG_TIEN", precision = 14, scale = 2, nullable = false)
    private BigDecimal tongTien = BigDecimal.ZERO;

    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private String trangThai = TrangThai.HD_CHUA_THANH_TOAN;

    @Column(name = "THOI_DIEM_THANH_TOAN")
    private LocalDateTime thoiDiemThanhToan;

    @Column(name = "PHUONG_THUC_TT", length = 20)
    private String phuongThucTt;

    @Version
    @Column(name = "PHIEN_BAN", nullable = false)
    private Long phienBan;

    public HoaDon() {}

    public Long getMaHd() { return maHd; }
    public void setMaHd(Long maHd) { this.maHd = maHd; }

    public Long getMaBan() { return maBan; }
    public void setMaBan(Long maBan) { this.maBan = maBan; }

    public Long getMaNv() { return maNv; }
    public void setMaNv(Long maNv) { this.maNv = maNv; }

    public Long getMaKh() { return maKh; }
    public void setMaKh(Long maKh) { this.maKh = maKh; }

    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }

    public BigDecimal getGiamGia() { return giamGia; }
    public void setGiamGia(BigDecimal giamGia) { this.giamGia = giamGia; }

    public BigDecimal getTongTien() { return tongTien; }
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getTenTrangThai() { return TrangThai.nhanHoaDon(trangThai); }

    public Long getMaDat() { return maDat; }
    public void setMaDat(Long maDat) { this.maDat = maDat; }

    public BigDecimal getTienCocTru() { return tienCocTru == null ? BigDecimal.ZERO : tienCocTru; }
    public void setTienCocTru(BigDecimal tienCocTru) {
        this.tienCocTru = tienCocTru == null ? BigDecimal.ZERO : tienCocTru;
    }

    public BigDecimal getConPhaiThu() {
        BigDecimal total = tongTien == null ? BigDecimal.ZERO : tongTien;
        BigDecimal deposit = getTienCocTru();
        BigDecimal remaining = total.subtract(deposit);
        return remaining.signum() < 0 ? BigDecimal.ZERO : remaining;
    }

    public LocalDateTime getThoiDiemThanhToan() { return thoiDiemThanhToan; }
    public void setThoiDiemThanhToan(LocalDateTime thoiDiemThanhToan) { this.thoiDiemThanhToan = thoiDiemThanhToan; }

    public String getPhuongThucTt() { return phuongThucTt; }
    public void setPhuongThucTt(String phuongThucTt) { this.phuongThucTt = phuongThucTt; }
    public String getTenPhuongThucTt() { return TrangThai.nhanPhuongThucTt(phuongThucTt); }

    public Long getPhienBan() { return phienBan; }
    public void setPhienBan(Long phienBan) { this.phienBan = phienBan; }
}
