package com.QuanLyNHHS.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "LOAI_MON")
public class LoaiMon {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_loai_mon")
    @SequenceGenerator(name = "seq_loai_mon", sequenceName = "SEQ_LOAI_MON", allocationSize = 1)
    @Column(name = "MA_LOAI")
    private Long maLoai;

    @Column(name = "TEN_LOAI", length = 100, nullable = false)
    private String tenLoai;

    @Column(name = "MO_TA", length = 255)
    private String moTa;

    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private String trangThai = TrangThai.LOAI_MON_HOAT_DONG;

    public LoaiMon() {
    }

    public LoaiMon(Long maLoai, String tenLoai, String moTa, String trangThai) {
        this.maLoai = maLoai;
        this.tenLoai = tenLoai;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    public LoaiMon(String tenLoai, String moTa, String trangThai) {
        this.tenLoai = tenLoai;
        this.moTa = moTa;
        this.trangThai = trangThai;
    }

    public Long getMaLoai() {
        return maLoai;
    }

    public void setMaLoai(Long maLoai) {
        this.maLoai = maLoai;
    }

    public String getTenLoai() {
        return tenLoai;
    }

    public void setTenLoai(String tenLoai) {
        this.tenLoai = tenLoai;
    }

    public String getMoTa() {
        return moTa;
    }

    public void setMoTa(String moTa) {
        this.moTa = moTa;
    }

    public String getTrangThai() {
        return trangThai;
    }

    public String getTenTrangThai() {
        return TrangThai.nhanLoaiMon(trangThai);
    }

    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

}
