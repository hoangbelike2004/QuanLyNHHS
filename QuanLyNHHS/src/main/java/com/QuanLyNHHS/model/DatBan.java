package com.QuanLyNHHS.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "DAT_BAN")
public class DatBan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MA_DAT")
    private Long maDat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MA_KH", referencedColumnName = "MA_KH", nullable = false,
            foreignKey = @ForeignKey(name = "FK_DAT_BAN_KHACH_HANG"))
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MA_BAN", referencedColumnName = "MA_BAN", nullable = false,
            foreignKey = @ForeignKey(name = "FK_DAT_BAN_BAN_AN"))
    private BanAn banAn;

    @Column(name = "NGAY_DAT", nullable = false)
    private LocalDate ngayDat;

    @Column(name = "THOI_GIAN_BAT_DAU", nullable = false)
    private LocalDateTime thoiGianBatDau;

    @Column(name = "THOI_GIAN_KET_THUC", nullable = false)
    private LocalDateTime thoiGianKetThuc;

    @Column(name = "SO_NGUOI", nullable = false)
    private Integer soNguoi;

    @Column(name = "TIEN_COC", precision = 12, scale = 2)
    private BigDecimal tienCoc;

    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private String trangThai = TrangThai.DAT_BAN_CHO_XAC_NHAN;

    public DatBan() {}

    public DatBan(Long maDat, KhachHang khachHang, BanAn banAn,
                  LocalDate ngayDat, Integer soNguoi, BigDecimal tienCoc, String trangThai) {
        this.maDat = maDat;
        this.khachHang = khachHang;
        this.banAn = banAn;
        this.ngayDat = ngayDat;
        if (ngayDat != null) {
            this.thoiGianBatDau = ngayDat.atTime(18, 0);
            this.thoiGianKetThuc = ngayDat.atTime(20, 0);
        }
        this.soNguoi = soNguoi;
        this.tienCoc = tienCoc;
        this.trangThai = trangThai;
    }

    public Long getMaDat() { return maDat; }
    public void setMaDat(Long maDat) { this.maDat = maDat; }

    public KhachHang getKhachHang() { return khachHang; }
    public void setKhachHang(KhachHang khachHang) { this.khachHang = khachHang; }

    public BanAn getBanAn() { return banAn; }
    public void setBanAn(BanAn banAn) { this.banAn = banAn; }

    public LocalDate getNgayDat() { return ngayDat; }
    public void setNgayDat(LocalDate ngayDat) { this.ngayDat = ngayDat; }

    public LocalDateTime getThoiGianBatDau() { return thoiGianBatDau; }
    public void setThoiGianBatDau(LocalDateTime thoiGianBatDau) {
        this.thoiGianBatDau = thoiGianBatDau;
        if (thoiGianBatDau != null) {
            this.ngayDat = thoiGianBatDau.toLocalDate();
        }
    }

    public LocalDateTime getThoiGianKetThuc() { return thoiGianKetThuc; }
    public void setThoiGianKetThuc(LocalDateTime thoiGianKetThuc) { this.thoiGianKetThuc = thoiGianKetThuc; }

    public Integer getSoNguoi() { return soNguoi; }
    public void setSoNguoi(Integer soNguoi) { this.soNguoi = soNguoi; }

    public BigDecimal getTienCoc() { return tienCoc; }
    public void setTienCoc(BigDecimal tienCoc) { this.tienCoc = tienCoc; }

    public String getTrangThai() { return trangThai; }
    public String getTenTrangThai() { return TrangThai.nhanDatBan(trangThai); }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    @Override
    public String toString() {
        return "DatBan{maDat=" + maDat +
                ", khachHang=" + (khachHang != null ? khachHang.getMaKh() : "null") +
                ", banAn=" + (banAn != null ? banAn.getMaBan() : "null") +
                ", ngayDat=" + ngayDat +
                ", soNguoi=" + soNguoi +
                ", tienCoc=" + tienCoc +
                ", trangThai='" + trangThai + "'}";
    }
}
