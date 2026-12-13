package com.QuanLyNHHS.model;

import jakarta.persistence.*;

@Entity
@Table(name = "TAI_KHOAN", uniqueConstraints = @UniqueConstraint(
        name = "UK_TAI_KHOAN_TEN_DANG_NHAP", columnNames = "TEN_DANG_NHAP"))
public class TaiKhoan {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seq_tai_khoan")
    @SequenceGenerator(name = "seq_tai_khoan", sequenceName = "SEQ_TAI_KHOAN", allocationSize = 1)
    @Column(name = "MA_TK")
    private Long maTk;

    @Column(name = "HO_TEN", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "TEN_DANG_NHAP", nullable = false, length = 30)
    private String tenDangNhap;

    @Column(name = "MAT_KHAU", nullable = false, length = 100)
    private String matKhau;

    @Column(name = "VAI_TRO", length = 20)
    private String vaiTro = "ADMIN";

    public String getVaiTro() { return vaiTro; }
    public void setVaiTro(String vaiTro) { this.vaiTro = vaiTro; }

    public Long getMaTk() { return maTk; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getTenDangNhap() { return tenDangNhap; }
    public void setTenDangNhap(String tenDangNhap) { this.tenDangNhap = tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
}
