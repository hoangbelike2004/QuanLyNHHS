package com.QuanLyNHHS.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "XUAT_KHO_HOA_DON")
public class XuatKhoHoaDon {

    @EmbeddedId
    private XuatKhoHoaDonId id = new XuatKhoHoaDonId();

    @MapsId("maHd")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "MA_HD",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_XKHD_HOA_DON"))
    private HoaDon hoaDon;

    @MapsId("maNl")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "MA_NL",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_XKHD_NGUYEN_LIEU"))
    private NguyenLieu nguyenLieu;

    @Column(name = "SO_LUONG_XUAT", nullable = false, precision = 10, scale = 2)
    private BigDecimal soLuongXuat;

    @Column(name = "THOI_DIEM_XUAT", nullable = false)
    private LocalDateTime thoiDiemXuat;

    public XuatKhoHoaDon() {}

    public XuatKhoHoaDon(HoaDon hoaDon, NguyenLieu nguyenLieu, BigDecimal soLuongXuat, LocalDateTime thoiDiemXuat) {
        this.id = new XuatKhoHoaDonId(hoaDon.getMaHd(), nguyenLieu.getMaNl());
        this.hoaDon = hoaDon;
        this.nguyenLieu = nguyenLieu;
        this.soLuongXuat = soLuongXuat;
        this.thoiDiemXuat = thoiDiemXuat;
    }

    public XuatKhoHoaDonId getId() {
        return id;
    }

    public void setId(XuatKhoHoaDonId id) {
        this.id = id;
    }

    public HoaDon getHoaDon() {
        return hoaDon;
    }

    public void setHoaDon(HoaDon hoaDon) {
        this.hoaDon = hoaDon;
    }

    public NguyenLieu getNguyenLieu() {
        return nguyenLieu;
    }

    public void setNguyenLieu(NguyenLieu nguyenLieu) {
        this.nguyenLieu = nguyenLieu;
    }

    public BigDecimal getSoLuongXuat() {
        return soLuongXuat;
    }

    public void setSoLuongXuat(BigDecimal soLuongXuat) {
        this.soLuongXuat = soLuongXuat;
    }

    public LocalDateTime getThoiDiemXuat() {
        return thoiDiemXuat;
    }

    public void setThoiDiemXuat(LocalDateTime thoiDiemXuat) {
        this.thoiDiemXuat = thoiDiemXuat;
    }
}
