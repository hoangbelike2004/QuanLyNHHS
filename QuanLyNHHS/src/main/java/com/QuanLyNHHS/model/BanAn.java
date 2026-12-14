package com.QuanLyNHHS.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "BAN_AN", uniqueConstraints = @UniqueConstraint(
        name = "UK_BAN_AN_TEN_KHU_VUC", columnNames = {"TEN_BAN", "KHU_VUC"}))
public class BanAn {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MA_BAN")
    private Long maBan;

    @Column(name = "TEN_BAN", length = 50, nullable = false)
    private String tenBan;

    @Column(name = "SO_CHO", nullable = false)
    private Integer soCho;

    @Column(name = "KHU_VUC", length = 50)
    private String khuVuc;

    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private String trangThai = TrangThai.BAN_TRONG;

    @OneToMany(mappedBy = "banAn", fetch = FetchType.LAZY)
    private List<DatBan> danhSachDatBan;

    public BanAn() {}

    public BanAn(Long maBan, String tenBan, Integer soCho, String khuVuc, String trangThai) {
        this.maBan = maBan;
        this.tenBan = tenBan;
        this.soCho = soCho;
        this.khuVuc = khuVuc;
        this.trangThai = trangThai;
    }

    public Long getMaBan() { return maBan; }
    public void setMaBan(Long maBan) { this.maBan = maBan; }

    public String getTenBan() { return tenBan; }
    public void setTenBan(String tenBan) { this.tenBan = tenBan; }

    public Integer getSoCho() { return soCho; }
    public void setSoCho(Integer soCho) { this.soCho = soCho; }

    public String getKhuVuc() { return khuVuc; }
    public void setKhuVuc(String khuVuc) { this.khuVuc = khuVuc; }

    public String getTrangThai() { return trangThai; }
    public String getTenTrangThai() { return TrangThai.nhanBanAn(trangThai); }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public List<DatBan> getDanhSachDatBan() { return danhSachDatBan; }
    public void setDanhSachDatBan(List<DatBan> danhSachDatBan) { this.danhSachDatBan = danhSachDatBan; }

    @Override
    public String toString() {
        return "BanAn{maBan=" + maBan + ", tenBan='" + tenBan + "', soCho=" + soCho + ", khuVuc='" + khuVuc + "', trangThai='" + trangThai + "'}";
    }
}
