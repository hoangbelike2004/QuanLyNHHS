package com.QuanLyNHHS.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "MON_AN")
public class MonAn {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_mon_an")
    @SequenceGenerator(name = "seq_mon_an", sequenceName = "SEQ_MON_AN", allocationSize = 1)
    @Column(name = "MA_MON")
    private Long maMon;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(
            name = "MA_LOAI",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_MON_AN_LOAI_MON"))
    private LoaiMon loaiMon;

    @Column(name = "TEN_MON", length = 150, nullable = false)
    private String tenMon;

    @Column(name = "DON_VI", length = 20, nullable = false)
    private String donVi;

    @Column(name = "DON_GIA", precision = 12, scale = 2, nullable = false)
    private BigDecimal donGia;

    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private String trangThai = TrangThai.MON_DANG_PHUC_VU;

    @Column(name = "HINH_ANH", length = 1000)
    private String hinhAnh;

    @Column(name = "MO_TA", length = 1000)
    private String moTa;

    public MonAn() {
    }

    public MonAn(LoaiMon loaiMon, String tenMon, String donVi, BigDecimal donGia, String trangThai) {
        this.loaiMon = loaiMon;
        this.tenMon = tenMon;
        this.donVi = donVi;
        this.donGia = donGia;
        this.trangThai = trangThai;
    }

    public MonAn(Long maMon, LoaiMon loaiMon, String tenMon, String donVi, BigDecimal donGia, String trangThai) {
        this.maMon = maMon;
        this.loaiMon = loaiMon;
        this.tenMon = tenMon;
        this.donVi = donVi;
        this.donGia = donGia;
        this.trangThai = trangThai;
    }

    public Long getMaMon() {
        return maMon;
    }

    public void setMaMon(Long maMon) {
        this.maMon = maMon;
    }

    public LoaiMon getLoaiMon() {
        return loaiMon;
    }

    public void setLoaiMon(LoaiMon loaiMon) {
        this.loaiMon = loaiMon;
    }

    public String getTenMon() {
        return tenMon;
    }

    public void setTenMon(String tenMon) {
        this.tenMon = tenMon;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public BigDecimal getDonGia() {
        return donGia;
    }

    public void setDonGia(BigDecimal donGia) {
        this.donGia = donGia;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public String getTenTrangThai() {
        return TrangThai.nhanMonAn(trangThai);
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    public Long getMaLoai() {
        return loaiMon != null ? loaiMon.getMaLoai() : null;
    }

    public String getTenLoai() {
        return loaiMon != null ? loaiMon.getTenLoai() : null;
    }

    public String getDonViTinh() {
        return donVi;
    }

    public void setDonViTinh(String donViTinh) {
        this.donVi = donViTinh;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

}
